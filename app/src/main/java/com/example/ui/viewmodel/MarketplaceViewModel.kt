package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.MarketplaceDatabase
import com.example.data.model.*
import com.example.data.repository.MarketplaceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class MarketplaceViewModel(
    application: Application,
    private val repository: MarketplaceRepository
) : AndroidViewModel(application) {

    // --- FREE CLOUD DATABASE INTEGRATION SYSTEM ---
    private val prefs = application.getSharedPreferences("cloud_db_prefs", android.content.Context.MODE_PRIVATE)

    private val _cloudDbUrl = MutableStateFlow(prefs.getString("cloud_db_url", "") ?: "")
    val cloudDbUrl = _cloudDbUrl.asStateFlow()

    private val _cloudAuthToken = MutableStateFlow(prefs.getString("cloud_auth_token", "") ?: "")
    val cloudAuthToken = _cloudAuthToken.asStateFlow()

    private val _isCloudSyncing = MutableStateFlow(false)
    val isCloudSyncing = _isCloudSyncing.asStateFlow()

    private val _cloudSyncMessage = MutableStateFlow<String?>(null)
    val cloudSyncMessage = _cloudSyncMessage.asStateFlow()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    fun updateCloudConfig(url: String, token: String) {
        _cloudDbUrl.value = url.trim()
        _cloudAuthToken.value = token.trim()
        prefs.edit()
            .putString("cloud_db_url", url.trim())
            .putString("cloud_auth_token", token.trim())
            .apply()
        _cloudSyncMessage.value = "Cloud settings saved successfully."
    }

    fun clearSyncMessage() {
        _cloudSyncMessage.value = null
    }

    fun pushToCloud() {
        val url = _cloudDbUrl.value
        if (url.isBlank()) {
            _cloudSyncMessage.value = "Error: Live DB URL is blank."
            return
        }

        _isCloudSyncing.value = true
        _cloudSyncMessage.value = "Consolidating dataset to payload..."

        viewModelScope.launch {
            try {
                // Fetch the complete snapshot of all tables synchronously from Flow
                val currentUsers = repository.getAllUsers().first()
                val currentServices = repository.allServices.first()
                val currentSlots = repository.allSlots.first()
                val currentBookings = repository.allBookings.first()
                val currentTransactions = repository.allTransactions.first()
                val currentReviews = repository.allReviews.first()

                val container = CloudSyncContainer(
                    users = currentUsers,
                    services = currentServices,
                    slots = currentSlots,
                    bookings = currentBookings,
                    transactions = currentTransactions,
                    reviews = currentReviews
                )

                val adapter = moshi.adapter(CloudSyncContainer::class.java)
                val jsonPayload = withContext(Dispatchers.Default) {
                    adapter.toJson(container)
                }

                _cloudSyncMessage.value = "Connecting to live REST server..."

                // Build request
                val cleanUrl = formatFirebaseUrl(url)
                val requestBody = jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaType())
                
                val builder = Request.Builder()
                    .url(cleanUrl)
                    .put(requestBody)

                val token = _cloudAuthToken.value
                if (token.isNotBlank()) {
                    builder.header("Authorization", "Bearer $token")
                }

                val request = builder.build()

                withContext(Dispatchers.IO) {
                    okHttpClient.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            _cloudSyncMessage.value = "Successfully pushed all tables to Live Database!"
                        } else {
                            val errBody = response.body?.string() ?: ""
                            _cloudSyncMessage.value = "Sync Failed: Server responded with status ${response.code}. $errBody"
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _cloudSyncMessage.value = "Sync Failed Error: ${e.localizedMessage ?: e.message}"
            } finally {
                _isCloudSyncing.value = false
            }
        }
    }

    fun pullFromCloud() {
        val url = _cloudDbUrl.value
        if (url.isBlank()) {
            _cloudSyncMessage.value = "Error: Live DB URL is blank."
            return
        }

        _isCloudSyncing.value = true
        _cloudSyncMessage.value = "Connecting to remote stream..."

        viewModelScope.launch {
            try {
                val cleanUrl = formatFirebaseUrl(url)
                val builder = Request.Builder()
                    .url(cleanUrl)
                    .get()

                val token = _cloudAuthToken.value
                if (token.isNotBlank()) {
                    builder.header("Authorization", "Bearer $token")
                }

                val request = builder.build()

                val container = withContext(Dispatchers.IO) {
                    okHttpClient.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            val json = response.body?.string() ?: ""
                            if (json.isBlank() || json == "null") {
                                throw Exception("Cloud database is empty or node doesn't exist.")
                            }
                            val adapter = moshi.adapter(CloudSyncContainer::class.java)
                            adapter.fromJson(json)
                        } else {
                            throw Exception("Server returns code ${response.code}")
                        }
                    }
                }

                if (container != null) {
                    _cloudSyncMessage.value = "Clearing local SQLite cache..."
                    repository.clearAllData()

                    _cloudSyncMessage.value = "Populating SQLite with cloud data..."
                    repository.insertAllData(
                        users = container.users,
                        services = container.services,
                        slots = container.slots,
                        bookings = container.bookings,
                        transactions = container.transactions,
                        reviews = container.reviews
                    )
                    _cloudSyncMessage.value = "Successfully pulled offline store from Live Cloud Database!"
                } else {
                    _cloudSyncMessage.value = "Pull Failed: Retrieved payload is empty or invalid."
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _cloudSyncMessage.value = "Pull Failed: ${e.localizedMessage ?: e.message}"
            } finally {
                _isCloudSyncing.value = false
            }
        }
    }

    private fun formatFirebaseUrl(inputUrl: String): String {
        var url = inputUrl.trim()
        // If it's a Firebase URL and doesn't end with .json, append it
        if (url.contains("firebaseio.com") && !url.endsWith(".json") && !url.contains(".json?")) {
            if (url.contains("?")) {
                val parts = url.split("?")
                url = parts[0] + ".json?" + parts[1]
            } else {
                url += ".json"
            }
        }
        return url
    }

    // --- SECURE FIREBASE AUTHENTICATION SYSTEM ---
    private val _useFirebaseAuthMode = MutableStateFlow(prefs.getBoolean("use_firebase_auth_mode", false))
    val useFirebaseAuthMode = _useFirebaseAuthMode.asStateFlow()

    private val _firebaseApiKey = MutableStateFlow(prefs.getString("firebase_web_api_key", "AIzaSyD-sampleApiKeyForTesting") ?: "AIzaSyD-sampleApiKeyForTesting")
    val firebaseApiKey = _firebaseApiKey.asStateFlow()

    private val _firebaseAuthError = MutableStateFlow<String?>(null)
    val firebaseAuthError = _firebaseAuthError.asStateFlow()

    private val _isFirebaseLoading = MutableStateFlow(false)
    val isFirebaseLoading = _isFirebaseLoading.asStateFlow()

    fun setUseFirebaseAuthMode(enabled: Boolean) {
        _useFirebaseAuthMode.value = enabled
        prefs.edit().putBoolean("use_firebase_auth_mode", enabled).apply()
        _firebaseAuthError.value = null
        if (!enabled) {
            // Revert back to Sandbox/Seeded accounts
            viewModelScope.launch {
                val users = repository.getAllUsers().first()
                _currentUser.value = users.firstOrNull { it.role == "CUSTOMER" } ?: users.firstOrNull()
            }
        } else {
            // Restore persistent Firebase user if any
            val savedUid = prefs.getString("logged_in_firebase_uid", "") ?: ""
            viewModelScope.launch {
                val users = repository.getAllUsers().first()
                if (savedUid.isNotBlank()) {
                    _currentUser.value = users.find { it.firebaseUid == savedUid }
                } else {
                    _currentUser.value = null
                }
            }
        }
    }

    fun updateFirebaseApiKey(key: String) {
        _firebaseApiKey.value = key.trim()
        prefs.edit().putString("firebase_web_api_key", key.trim()).apply()
        _firebaseAuthError.value = "Firebase Web API Key saved!"
    }

    fun firebaseSignOut() {
        prefs.edit().remove("logged_in_firebase_uid").apply()
        _currentUser.value = null
        _showLandingPage.value = true
        _firebaseAuthError.value = "Successfully Signed Out!"
    }

    fun firebaseSignUp(emailInput: String, passwordInput: String, fullName: String, role: String) {
        val email = emailInput.trim()
        val password = passwordInput.trim()
        if (email.isBlank() || password.isBlank() || fullName.trim().isBlank()) {
            _firebaseAuthError.value = "Error: Email, password, and full name are required."
            return
        }
        val apiKey = _firebaseApiKey.value.trim()
        if (apiKey.isBlank() || apiKey.startsWith("AIzaSyD-sample")) {
            _firebaseAuthError.value = "Error: Please update your authentic Firebase Web API Key in settings first."
            return
        }

        _isFirebaseLoading.value = true
        _firebaseAuthError.value = null

        val url = "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=$apiKey"
        val payload = """
            {
               "email": "$email",
               "password": "$password",
               "returnSecureToken": true
            }
        """.trimIndent()

        viewModelScope.launch {
            try {
                val requestBody = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build()

                val result = withContext(Dispatchers.IO) {
                    okHttpClient.newCall(request).execute().use { response ->
                        Pair(response.isSuccessful, response.body?.string() ?: "")
                    }
                }

                if (result.first) {
                    val json = result.second
                    @Suppress("UNCHECKED_CAST")
                    val map = moshi.adapter(Map::class.java).fromJson(json) as? Map<String, Any>
                    val localId = map?.get("localId") as? String ?: ""
                    val returnedEmail = map?.get("email") as? String ?: email

                    if (localId.isNotBlank()) {
                        // Create user profile locally
                        val user = User(
                            name = fullName.trim(),
                            email = returnedEmail,
                            role = role,
                            avatarColorHex = if (role == "PROVIDER") "#FF8F00" else "#E65100",
                            balance = if (role == "CUSTOMER") 750.0 else 0.0,
                            firebaseUid = localId
                        )
                        repository.insertUser(user)
                        
                        // Force a refresh of all user flows
                        val usersList = repository.getAllUsers().first()
                        val savedUser = usersList.find { it.firebaseUid == localId } ?: user
                        
                        prefs.edit().putString("logged_in_firebase_uid", localId).apply()
                        _currentUser.value = savedUser
                        _showLandingPage.value = false
                        _firebaseAuthError.value = null
                    } else {
                        _firebaseAuthError.value = "Auth succeeded, but User ID extraction failed."
                    }
                } else {
                    _firebaseAuthError.value = parseFirebaseError(result.second)
                }
            } catch (e: Exception) {
                _firebaseAuthError.value = "Connection Error: ${e.message ?: e.localizedMessage}"
            } finally {
                _isFirebaseLoading.value = false
            }
        }
    }

    fun firebaseSignIn(emailInput: String, passwordInput: String) {
        val email = emailInput.trim()
        val password = passwordInput.trim()
        if (email.isBlank() || password.isBlank()) {
            _firebaseAuthError.value = "Error: Email and password are required."
            return
        }
        val apiKey = _firebaseApiKey.value.trim()
        if (apiKey.isBlank() || apiKey.startsWith("AIzaSyD-sample")) {
            _firebaseAuthError.value = "Error: Please update your authentic Firebase Web API Key in settings first."
            return
        }

        _isFirebaseLoading.value = true
        _firebaseAuthError.value = null

        val url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=$apiKey"
        val payload = """
            {
               "email": "$email",
               "password": "$password",
               "returnSecureToken": true
            }
        """.trimIndent()

        viewModelScope.launch {
            try {
                val requestBody = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build()

                val result = withContext(Dispatchers.IO) {
                    okHttpClient.newCall(request).execute().use { response ->
                        Pair(response.isSuccessful, response.body?.string() ?: "")
                    }
                }

                if (result.first) {
                    val json = result.second
                    @Suppress("UNCHECKED_CAST")
                    val map = moshi.adapter(Map::class.java).fromJson(json) as? Map<String, Any>
                    val localId = map?.get("localId") as? String ?: ""
                    val returnedEmail = map?.get("email") as? String ?: email

                    if (localId.isNotBlank()) {
                        // Load or provision the user locally
                        val allUsersNow = repository.getAllUsers().first()
                        var existingUser = allUsersNow.find { it.firebaseUid == localId || it.email.lowercase() == returnedEmail.lowercase() }

                        if (existingUser != null) {
                            if (existingUser.firebaseUid == null) {
                                existingUser = existingUser.copy(firebaseUid = localId)
                                repository.updateUser(existingUser)
                            }
                            _currentUser.value = existingUser
                        } else {
                            // Automatically provision a default profile
                            val displayName = returnedEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
                            val newUser = User(
                                name = displayName,
                                email = returnedEmail,
                                role = "CUSTOMER",
                                avatarColorHex = "#E65100",
                                balance = 500.0,
                                firebaseUid = localId
                            )
                            repository.insertUser(newUser)
                            
                            val updatedUsersNow = repository.getAllUsers().first()
                            _currentUser.value = updatedUsersNow.find { it.firebaseUid == localId } ?: newUser
                        }

                        prefs.edit().putString("logged_in_firebase_uid", localId).apply()
                        _showLandingPage.value = false
                        _firebaseAuthError.value = null
                    } else {
                        _firebaseAuthError.value = "Login succeeded, but User ID extraction failed."
                    }
                } else {
                    _firebaseAuthError.value = parseFirebaseError(result.second)
                }
            } catch (e: Exception) {
                _firebaseAuthError.value = "Connection Error: ${e.message ?: e.localizedMessage}"
            } finally {
                _isFirebaseLoading.value = false
            }
        }
    }

    private fun parseFirebaseError(rawJson: String): String {
        return try {
            @Suppress("UNCHECKED_CAST")
            val map = moshi.adapter(Map::class.java).fromJson(rawJson) as? Map<String, Any>
            val errorMap = map?.get("error") as? Map<String, Any>
            val rawMsg = errorMap?.get("message") as? String ?: "Unknown Authentication Error"

            when {
                rawMsg.contains("EMAIL_EXISTS") -> "This email address is already in use by another account."
                rawMsg.contains("EMAIL_NOT_FOUND") || rawMsg.contains("INVALID_LOGIN_CREDENTIALS") -> "Incorrect email or password details."
                rawMsg.contains("INVALID_PASSWORD") -> "Incorrect password. Please verify and try again."
                rawMsg.contains("WEAK_PASSWORD") -> "Password security error: must be at least 6 characters long."
                rawMsg.contains("INVALID_EMAIL") -> "Please input a valid email layout."
                rawMsg.contains("TOO_MANY_ATTEMPTS_TRY_LATER") -> "Temporarily locked out. Too many failed attempts. Try later."
                else -> rawMsg.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
            }
        } catch (e: Exception) {
            "An error occurred during authentication."
        }
    }

    // Persona & Authentication State
    private val _allUsers = MutableStateFlow<List<User>>(emptyList())
    val allUsers: StateFlow<List<User>> = _allUsers.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _showLandingPage = MutableStateFlow(true)
    val showLandingPage: StateFlow<Boolean> = _showLandingPage.asStateFlow()

    fun setShowLandingPage(show: Boolean) {
        _showLandingPage.value = show
    }

    // --- FIREBASE FIRESTORE SYNC & STATE SYSTEM ---
    private val _firebaseProjectId = MutableStateFlow(prefs.getString("firebase_project_id", "") ?: "")
    val firebaseProjectId: StateFlow<String> = _firebaseProjectId.asStateFlow()

    private val _isFirestoreSyncing = MutableStateFlow(false)
    val isFirestoreSyncing: StateFlow<Boolean> = _isFirestoreSyncing.asStateFlow()

    private val _firestoreStatusMessage = MutableStateFlow<String?>(null)
    val firestoreStatusMessage: StateFlow<String?> = _firestoreStatusMessage.asStateFlow()

    private val _serviceCategories = MutableStateFlow<List<String>>(
        listOf("Havan", "Lagan Vidhi", "Sanskar", "Festival")
    )
    val serviceCategories: StateFlow<List<String>> = _serviceCategories.asStateFlow()

    fun updateFirebaseProjectId(id: String) {
        val clean = id.trim()
        _firebaseProjectId.value = clean
        prefs.edit().putString("firebase_project_id", clean).apply()
        _firestoreStatusMessage.value = "Firestore Project ID bound: '$clean'"
        logSecurityEvent("FIRESTORE CONFIG: Super Admin bound Firestore REST project schema to ID: '$clean'.")
    }

    fun clearFirestoreStatusMessage() {
        _firestoreStatusMessage.value = null
    }

    fun addCategory(categoryName: String) {
        val trimmed = categoryName.trim()
        if (trimmed.isNotBlank() && !_serviceCategories.value.contains(trimmed)) {
            _serviceCategories.update { it + trimmed }
            logSecurityEvent("Vedic Catalog Added: New Holy Category '$trimmed' added by Master Admin.")
            saveCategoryToFirestore(trimmed)
        }
    }

    fun deleteCategory(categoryName: String) {
        if (_serviceCategories.value.contains(categoryName)) {
            _serviceCategories.update { it - categoryName }
            logSecurityEvent("Vedic Catalog Pruned: Holy Category '$categoryName' deprecated by Master Admin.")
            deleteCategoryFromFirestore(categoryName)
        }
    }

    private fun saveCategoryToFirestore(name: String) {
        val projId = _firebaseProjectId.value.trim()
        if (projId.isBlank()) {
            logSecurityEvent("FIRESTORE SIMULATION: Dynamic Puja Category '$name' integrated with sandboxed local replica.")
            return
        }
        viewModelScope.launch {
            try {
                val jsonPayload = """
                    {
                      "fields": {
                        "name": { "stringValue": "$name" }
                      }
                    }
                """.trimIndent()
                val requestBody = jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaType())
                val url = "https://firestore.googleapis.com/v1/projects/$projId/databases/(default)/documents/categories/cat_$name"
                val request = Request.Builder()
                    .url(url)
                    .patch(requestBody)
                    .build()

                val success = withContext(Dispatchers.IO) {
                    try {
                        okHttpClient.newCall(request).execute().use { response -> response.isSuccessful }
                    } catch (e: Exception) { false }
                }

                if (success) {
                    logSecurityEvent("FIRESTORE REPLICATION RESOLVED: Dynamic category '$name' successfully seeded to Fire-Database.")
                } else {
                    logSecurityEvent("FIRESTORE REST WARNING: Remote save of '$name' failed. Running local-only mode.")
                }
            } catch (e: Exception) {
                logSecurityEvent("FIRESTORE ERROR: Exception saving category '$name': ${e.message}")
            }
        }
    }

    private fun deleteCategoryFromFirestore(name: String) {
        val projId = _firebaseProjectId.value.trim()
        if (projId.isBlank()) {
            logSecurityEvent("FIRESTORE SIMULATION: Deprecated category '$name' flagged within sandboxed local replica.")
            return
        }
        viewModelScope.launch {
            try {
                val url = "https://firestore.googleapis.com/v1/projects/$projId/databases/(default)/documents/categories/cat_$name"
                val request = Request.Builder()
                    .url(url)
                    .delete()
                    .build()

                val success = withContext(Dispatchers.IO) {
                    try {
                        okHttpClient.newCall(request).execute().use { response -> response.isSuccessful }
                    } catch (e: Exception) { false }
                }

                if (success) {
                    logSecurityEvent("FIRESTORE REPLICATION RESOLVED: Dynamic category '$name' pruned from remote Fire-Database.")
                } else {
                    logSecurityEvent("FIRESTORE REST WARNING: Remote delete of '$name' failed. Checked local.")
                }
            } catch (e: Exception) {
                logSecurityEvent("FIRESTORE ERROR: Exception deleting category '$name': ${e.message}")
            }
        }
    }

    fun pushCategoriesToFirestore() {
        val projId = _firebaseProjectId.value.trim()
        val list = _serviceCategories.value
        if (projId.isBlank()) {
            _isFirestoreSyncing.value = true
            _firestoreStatusMessage.value = "Initiating Simulated Firestore Categories Push..."
            viewModelScope.launch {
                kotlinx.coroutines.delay(1000)
                logSecurityEvent("FIRESTORE SANDBOX SUCCESS: Replicated dynamic categories schema to Firestore collection 'categories' under project simulation.")
                _firestoreStatusMessage.value = "Simulated Firestore Sync: Synchronized ${list.size} active categories."
                _isFirestoreSyncing.value = false
            }
            return
        }

        _isFirestoreSyncing.value = true
        _firestoreStatusMessage.value = "Pushing category schema to Cloud Firestore..."
        viewModelScope.launch {
            try {
                var successCount = 0
                for (catName in list) {
                    val jsonPayload = """
                        {
                          "fields": {
                            "name": { "stringValue": "$catName" }
                          }
                        }
                    """.trimIndent()
                    val requestBody = jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaType())
                    val url = "https://firestore.googleapis.com/v1/projects/$projId/databases/(default)/documents/categories/cat_$catName"
                    val request = Request.Builder()
                        .url(url)
                        .patch(requestBody)
                        .build()

                    val success = withContext(Dispatchers.IO) {
                        try {
                            okHttpClient.newCall(request).execute().use { response -> response.isSuccessful }
                        } catch (e: Exception) { false }
                    }
                    if (success) successCount++
                }
                logSecurityEvent("FIRESTORE TRANSACTION: Seeded $successCount/${list.size} category records to Firestore collection 'categories'.")
                _firestoreStatusMessage.value = "Successfully pushed $successCount categories to Firestore!"
            } catch (e: Exception) {
                _firestoreStatusMessage.value = "Push aborted: ${e.message}"
                logSecurityEvent("FIRESTORE SYNC ERROR: Category schema sync exception: ${e.message}")
            } finally {
                _isFirestoreSyncing.value = false
            }
        }
    }

    fun syncUsersToFirestore() {
        val projId = _firebaseProjectId.value.trim()
        if (projId.isBlank()) {
            _isFirestoreSyncing.value = true
            _firestoreStatusMessage.value = "Initiating Simulated Firestore User Sync..."
            viewModelScope.launch {
                kotlinx.coroutines.delay(1000)
                logSecurityEvent("FIRESTORE SANDBOX SUCCESS: Replicated ${_allUsers.value.size} user registrations to Firestore collection 'users' under project simulation.")
                _firestoreStatusMessage.value = "Simulated Firestore Sync: Pushed ${_allUsers.value.size} registrations."
                _isFirestoreSyncing.value = false
            }
            return
        }

        _isFirestoreSyncing.value = true
        _firestoreStatusMessage.value = "Pushing registrations to Cloud Firestore..."
        viewModelScope.launch {
            try {
                val list = _allUsers.value
                var successCount = 0
                for (u in list) {
                    val payload = """
                        {
                          "fields": {
                            "id": { "integerValue": "${u.id}" },
                            "name": { "stringValue": "${u.name}" },
                            "email": { "stringValue": "${u.email}" },
                            "role": { "stringValue": "${u.role}" },
                            "balance": { "doubleValue": ${u.balance} },
                            "earnings": { "doubleValue": ${u.earnings} },
                            "isApproved": { "booleanValue": ${u.isApproved} }
                          }
                        }
                    """.trimIndent()
                    val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
                    val url = "https://firestore.googleapis.com/v1/projects/$projId/databases/(default)/documents/users/user_${u.id}"
                    val request = Request.Builder().url(url).patch(body).build()

                    val success = withContext(Dispatchers.IO) {
                        try {
                            okHttpClient.newCall(request).execute().use { it.isSuccessful }
                        } catch (e: Exception) { false }
                    }
                    if (success) successCount++
                }
                logSecurityEvent("FIRESTORE TRANSACTION: Pushed $successCount/${list.size} user profiles to Firestore collection 'users'.")
                _firestoreStatusMessage.value = "Successfully pushed $successCount users to Firestore!"
            } catch (e: Exception) {
                _firestoreStatusMessage.value = "Sync aborted: ${e.message}"
                logSecurityEvent("FIRESTORE SYNC ERROR: User sync exception: ${e.message}")
            } finally {
                _isFirestoreSyncing.value = false
            }
        }
    }

    fun syncTransactionsToFirestore() {
        val projId = _firebaseProjectId.value.trim()
        if (projId.isBlank()) {
            _isFirestoreSyncing.value = true
            _firestoreStatusMessage.value = "Initiating Simulated Firestore Transaction Logs Sync..."
            viewModelScope.launch {
                kotlinx.coroutines.delay(1000)
                logSecurityEvent("FIRESTORE SANDBOX SUCCESS: Replicated ${transactions.value.size} ledger records to Firestore collection 'transactions' under project simulation.")
                _firestoreStatusMessage.value = "Simulated Firestore Sync: Pushed ${transactions.value.size} transaction records."
                _isFirestoreSyncing.value = false
            }
            return
        }

        _isFirestoreSyncing.value = true
        _firestoreStatusMessage.value = "Pushing system-wide transactions to Cloud Firestore..."
        viewModelScope.launch {
            try {
                val list = transactions.value
                var successCount = 0
                for (tx in list) {
                    val payload = """
                        {
                          "fields": {
                            "id": { "integerValue": "${tx.id}" },
                            "amount": { "doubleValue": ${tx.amount} },
                            "serviceName": { "stringValue": "${tx.serviceName}" },
                            "paymentId": { "stringValue": "${tx.paymentId}" },
                            "paymentMethod": { "stringValue": "${tx.paymentMethod}" },
                            "cardLast4": { "stringValue": "${tx.cardLast4}" },
                            "timestamp": { "integerValue": "${tx.timestamp}" },
                            "status": { "stringValue": "${tx.status}" }
                          }
                        }
                    """.trimIndent()
                    val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
                    val url = "https://firestore.googleapis.com/v1/projects/$projId/databases/(default)/documents/transactions/txn_${tx.id}"
                    val request = Request.Builder().url(url).patch(body).build()

                    val success = withContext(Dispatchers.IO) {
                        try {
                            okHttpClient.newCall(request).execute().use { it.isSuccessful }
                        } catch (e: Exception) { false }
                    }
                    if (success) successCount++
                }
                logSecurityEvent("FIRESTORE TRANSACTION: Synchronized $successCount/${list.size} transaction logs to Firestore collection 'transactions'.")
                _firestoreStatusMessage.value = "Successfully pushed $successCount transactions to Firestore!"
            } catch (e: Exception) {
                _firestoreStatusMessage.value = "Sync aborted: ${e.message}"
                logSecurityEvent("FIRESTORE SYNC ERROR: Transaction logs sync exception: ${e.message}")
            } finally {
                _isFirestoreSyncing.value = false
            }
        }
    }

    fun pullCategoriesFromFirestore() {
        val projId = _firebaseProjectId.value.trim()
        if (projId.isBlank()) {
            _isFirestoreSyncing.value = true
            _firestoreStatusMessage.value = "Initiating Simulated Firestore Categories Pull..."
            viewModelScope.launch {
                kotlinx.coroutines.delay(1000)
                _serviceCategories.value = listOf("Havan", "Lagan Vidhi", "Sanskar", "Festival", "Astrology Chanting", "Panchang Reading")
                logSecurityEvent("FIRESTORE SANDBOX SUCCESS: Replicated dynamic categories from Firestore collection 'categories' under project simulation.")
                _firestoreStatusMessage.value = "Simulated Firestore Sync: Synchronized 6 dynamic categories."
                _isFirestoreSyncing.value = false
            }
            return
        }

        _isFirestoreSyncing.value = true
        _firestoreStatusMessage.value = "Pulling active category schema from Firestore..."
        viewModelScope.launch {
            try {
                val url = "https://firestore.googleapis.com/v1/projects/$projId/databases/(default)/documents/categories"
                val request = Request.Builder().url(url).get().build()

                val result = withContext(Dispatchers.IO) {
                    try {
                        okHttpClient.newCall(request).execute().use { response ->
                            if (response.isSuccessful) response.body?.string() ?: "" else ""
                        }
                    } catch (e: Exception) { "" }
                }

                if (result.isNotBlank()) {
                    val nameRegex = """/categories/cat_([^"/]+)""".toRegex()
                    val parsed = nameRegex.findAll(result).map { it.groupValues[1] }.toList()
                    if (parsed.isNotEmpty()) {
                        _serviceCategories.value = parsed
                        logSecurityEvent("FIRESTORE PULL: Successfully retrieved categories: ${parsed.joinToString(", ")}")
                        _firestoreStatusMessage.value = "Successfully loaded ${parsed.size} categories from Firestore."
                    } else {
                        _firestoreStatusMessage.value = "Remote database query processed successfully, but collection is empty."
                    }
                } else {
                    _firestoreStatusMessage.value = "No categories set on Firestore yet."
                }
            } catch (e: Exception) {
                _firestoreStatusMessage.value = "Pull failed: ${e.message}"
            } finally {
                _isFirestoreSyncing.value = false
            }
        }
    }

    fun saveReviewToFirestore(rev: Review) {
        val projId = _firebaseProjectId.value.trim()
        if (projId.isBlank()) {
            logSecurityEvent("FIRESTORE SIMULATION: Devotee review (ID: ${rev.id}) on service ID: ${rev.serviceId} saved to sandbox.")
            return
        }
        viewModelScope.launch {
            try {
                val payload = """
                    {
                      "fields": {
                        "id": { "integerValue": "${rev.id}" },
                        "bookingId": { "integerValue": "${rev.bookingId}" },
                        "serviceId": { "integerValue": "${rev.serviceId}" },
                        "customerId": { "integerValue": "${rev.customerId}" },
                        "customerName": { "stringValue": "${rev.customerName}" },
                        "providerId": { "integerValue": "${rev.providerId}" },
                        "rating": { "integerValue": "${rev.rating}" },
                        "comment": { "stringValue": "${rev.comment}" },
                        "timestamp": { "integerValue": "${rev.timestamp}" }
                      }
                    }
                """.trimIndent()
                val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
                val url = "https://firestore.googleapis.com/v1/projects/$projId/databases/(default)/documents/reviews/rev_${rev.id}"
                val request = Request.Builder().url(url).patch(body).build()

                val success = withContext(Dispatchers.IO) {
                    try {
                        okHttpClient.newCall(request).execute().use { it.isSuccessful }
                    } catch (e: Exception) { false }
                }
                if (success) {
                    logSecurityEvent("FIRESTORE REPLICATION RESOLVED: Feedback review '${rev.id}' successfully replicated to Cloud Firestore '/reviews'.")
                } else {
                    logSecurityEvent("FIRESTORE REST WARNING: Failed to upload feedback '${rev.id}' to Cloud Firestore.")
                }
            } catch (e: Exception) {
                logSecurityEvent("FIRESTORE ERROR: Exception saving review: ${e.message}")
            }
        }
    }

    fun syncReviewsToFirestore() {
        val projId = _firebaseProjectId.value.trim()
        if (projId.isBlank()) {
            _isFirestoreSyncing.value = true
            _firestoreStatusMessage.value = "Initiating Simulated Firestore Reviews Sync..."
            viewModelScope.launch {
                kotlinx.coroutines.delay(1000)
                val list = repository.allReviews.first()
                logSecurityEvent("FIRESTORE SANDBOX SUCCESS: Replicated ${list.size} user feedback comments to Firestore collection 'reviews' under project simulation.")
                _firestoreStatusMessage.value = "Simulated Firestore Sync: Pushed ${list.size} client reviews."
                _isFirestoreSyncing.value = false
            }
            return
        }

        _isFirestoreSyncing.value = true
        _firestoreStatusMessage.value = "Pushing customer reviews to Cloud Firestore..."
        viewModelScope.launch {
            try {
                val list = repository.allReviews.first()
                var successCount = 0
                for (rev in list) {
                    val payload = """
                        {
                          "fields": {
                            "id": { "integerValue": "${rev.id}" },
                            "bookingId": { "integerValue": "${rev.bookingId}" },
                            "serviceId": { "integerValue": "${rev.serviceId}" },
                            "customerId": { "integerValue": "${rev.customerId}" },
                            "customerName": { "stringValue": "${rev.customerName}" },
                            "providerId": { "integerValue": "${rev.providerId}" },
                            "rating": { "integerValue": "${rev.rating}" },
                            "comment": { "stringValue": "${rev.comment}" },
                            "timestamp": { "integerValue": "${rev.timestamp}" }
                          }
                        }
                    """.trimIndent()
                    val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
                    val url = "https://firestore.googleapis.com/v1/projects/$projId/databases/(default)/documents/reviews/rev_${rev.id}"
                    val request = Request.Builder().url(url).patch(body).build()

                    val success = withContext(Dispatchers.IO) {
                        try {
                            okHttpClient.newCall(request).execute().use { it.isSuccessful }
                        } catch (e: Exception) { false }
                    }
                    if (success) successCount++
                }
                logSecurityEvent("FIRESTORE TRANSACTION: Synchronized $successCount/${list.size} feedback reviews to Firestore collection 'reviews'.")
                _firestoreStatusMessage.value = "Successfully pushed $successCount reviews to Firestore!"
            } catch (e: Exception) {
                _firestoreStatusMessage.value = "Sync aborted: ${e.message}"
                logSecurityEvent("FIRESTORE SYNC ERROR: Customer feedback list sync exception: ${e.message}")
            } finally {
                _isFirestoreSyncing.value = false
            }
        }
    }

    // Ecosystem Multi-App Portal States
    private val _activeEcosystemApp = MutableStateFlow<String>("hub") // "hub", "customer", "provider", "admin"
    val activeEcosystemApp: StateFlow<String> = _activeEcosystemApp.asStateFlow()

    private val _securityAuditLogs = MutableStateFlow<List<String>>(
        listOf(
            "[INIT] Security microkernel loaded cleanly.",
            "[INIT] Access control policies bound to GOR_ADA_REALM.",
            "[INFO] Secure Sandboxed Personas spawned dynamically."
        )
    )
    val securityAuditLogs: StateFlow<List<String>> = _securityAuditLogs.asStateFlow()

    fun logSecurityEvent(message: String) {
        val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val timestamp = formatter.format(Date())
        val decorated = "[$timestamp] $message"
        _securityAuditLogs.update { current ->
            listOf(decorated) + current.take(99) // keep last 100 entries
        }
    }

    fun setEcosystemApp(app: String) {
        _activeEcosystemApp.value = app
    }

    fun requestAppAccess(targetApp: String): Boolean {
        val user = _currentUser.value
        val userRole = user?.role ?: "GUEST"
        val userName = user?.name ?: "Anonymous Guest"

        val isAuthorized = when (targetApp) {
            "customer" -> true // Anyone can browse Customer App
            "provider" -> userRole == "PROVIDER" || userRole == "ADMIN"
            "admin" -> userRole == "ADMIN"
            else -> false
        }

        if (isAuthorized) {
            logSecurityEvent("Access GRANTED: User '$userName' ($userRole) opened App '$targetApp'.")
            _activeEcosystemApp.value = targetApp
        } else {
            logSecurityEvent("Access BLOCKED: User '$userName' ($userRole) attempted to launch App '$targetApp' - RESTRICTED.")
        }
        return isAuthorized
    }

    fun promoteCurrentUserTo(newRole: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(role = newRole)
            repository.updateUser(updated)
            _currentUser.value = updated
            logSecurityEvent("Role ESCALATED: User '${user.name}' escalated via Dev Portal clearance override to '$newRole'.")
        }
    }

    fun updateUserByAdmin(user: User) {
        viewModelScope.launch {
            repository.updateUser(user)
            logSecurityEvent("ADMIN CONTROL ACTION: Subscriber status updated for user ID: ${user.id} (${user.name}).")
        }
    }

    // Service & Categories State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>("All")
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    val services: StateFlow<List<Service>> = repository.allServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredServices: StateFlow<List<Service>> = combine(
        services, _searchQuery, _selectedCategory
    ) { list, query, category ->
        list.filter { svc ->
            val matchesQuery = svc.name.contains(query, ignoreCase = true) ||
                    svc.description.contains(query, ignoreCase = true) ||
                    svc.providerName.contains(query, ignoreCase = true)
            val matchesCategory = category == "All" || category == null || svc.category.lowercase() == category.lowercase()
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Availability Calendar State
    private val _selectedBookingDate = MutableStateFlow<String>("")
    val selectedBookingDate: StateFlow<String> = _selectedBookingDate.asStateFlow()

    private val _availableSlots = MutableStateFlow<List<AvailabilitySlot>>(emptyList())
    val availableSlots: StateFlow<List<AvailabilitySlot>> = _availableSlots.asStateFlow()

    private val _selectedSlot = MutableStateFlow<AvailabilitySlot?>(null)
    val selectedSlot: StateFlow<AvailabilitySlot?> = _selectedSlot.asStateFlow()

    // Bookings State
    val allBookings: StateFlow<List<Booking>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentRoleBookings: StateFlow<List<Booking>> = combine(
        allBookings, _currentUser
    ) { bookings, user ->
        if (user == null) emptyList()
        else {
            when (user.role) {
                "CUSTOMER" -> bookings.filter { it.customerId == user.id }
                "PROVIDER" -> bookings.filter { it.providerId == user.id }
                "ADMIN" -> bookings
                else -> emptyList()
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Transactions State (For Super Admin & Provider tracking)
    val transactions: StateFlow<List<MarketplaceTransaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reviews State
    val allReviews: StateFlow<List<Review>> = repository.allReviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Notifications State
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val notifications: StateFlow<List<UserNotification>> = _currentUser
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(emptyList())
            } else {
                repository.getNotificationsForUser(user.id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markAllNotificationsRead() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.markAllNotificationsRead(user.id)
        }
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch {
            repository.deleteNotification(id)
        }
    }

    // Payment Processing UI State
    sealed interface PaymentState {
        object Idle : PaymentState
        object Processing : PaymentState
        data class Success(val transactionId: String, val amount: Double) : PaymentState
        data class Error(val message: String) : PaymentState
    }

    private val _paymentState = MutableStateFlow<PaymentState>(PaymentState.Idle)
    val paymentState: StateFlow<PaymentState> = _paymentState.asStateFlow()

    init {
        // Collect users real-time
        viewModelScope.launch {
            repository.getAllUsers().collect { users ->
                _allUsers.value = users
                if (_useFirebaseAuthMode.value) {
                    val savedUid = prefs.getString("logged_in_firebase_uid", "") ?: ""
                    if (savedUid.isNotBlank()) {
                        _currentUser.value = users.find { it.firebaseUid == savedUid }
                    } else {
                        _currentUser.value = null
                    }
                } else {
                    if (_currentUser.value == null && users.isNotEmpty()) {
                        // Set default user to the Customer initially
                        _currentUser.value = users.firstOrNull { it.role == "CUSTOMER" } ?: users.firstOrNull()
                    } else if (_currentUser.value != null) {
                        // Refresh current user data if edited in background
                        _currentUser.value = users.find { it.id == _currentUser.value!!.id }
                    }
                }
            }
        }

        // Initialize Booking Date to today
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        _selectedBookingDate.value = sdf.format(Date())
    }

    // Persona Actions
    fun switchUser(userId: Long) {
        viewModelScope.launch {
            val user = repository.getUserById(userId)
            if (user != null) {
                _currentUser.value = user
                _selectedSlot.value = null
                logSecurityEvent("SANDBOX persona switched to: '${user.name}' (${user.role}).")
            }
        }
    }

    fun modifyCurrentUserBalance(amount: Double) {
        val user = _currentUser.value ?: return
        if (user.role != "CUSTOMER") {
            logSecurityEvent("BLOCKED ACTION: Non-Customer user '${user.name}' (${user.role}) attempted to modify wallet balance directly.")
            return
        }
        viewModelScope.launch {
            val updated = user.copy(balance = user.balance + amount)
            repository.updateUser(updated)
            _currentUser.value = updated
            logSecurityEvent("Customer '${user.name}' deposited virtual funds: +$${String.format("%.2f", amount)}. New Balance: $${String.format("%.2f", updated.balance)}.")
        }
    }

    // Category / Filters
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String?) {
        _selectedCategory.value = category
    }

    // Booking flows
    fun setSelectedBookingDate(date: String, providerId: Long) {
        _selectedBookingDate.value = date
        _selectedSlot.value = null
        loadAvailableSlots(providerId, date)
    }

    fun selectSlot(slot: AvailabilitySlot) {
        _selectedSlot.value = slot
    }

    fun loadAvailableSlots(providerId: Long, date: String) {
        viewModelScope.launch {
            val slots = repository.getAvailableSlotsForDate(providerId, date)
            _availableSlots.value = slots
        }
    }

    // Execute Payment & Create Booking containing Secure Credit Card processing mock
    fun processSecurePaymentAndBook(
        service: Service,
        slot: AvailabilitySlot,
        cardNumber: String,
        cardExpiry: String,
        cardCvc: String
    ) {
        val customer = _currentUser.value ?: return
        if (customer.role != "CUSTOMER") {
            logSecurityEvent("BLOCKED OPERATION: Non-customer user '${customer.name}' attempted to invoke client billing.")
            return
        }

        if (cardNumber.length < 16 || cardExpiry.isEmpty() || cardCvc.length < 3) {
            _paymentState.value = PaymentState.Error("Invalid card details entered. Please check fields.")
            logSecurityEvent("Billing FAILED: Devotee '${customer.name}' entered invalid card parameters.")
            return
        }

        // Validate customer sufficient balance
        if (customer.balance < service.price) {
            _paymentState.value = PaymentState.Error("Insufficient wallet balance for payment routing.")
            logSecurityEvent("Billing DECLINED: Devotee '${customer.name}' had insufficient balance ($${customer.balance}) for $${service.price} Puja.")
            return
        }

        _paymentState.value = PaymentState.Processing
        logSecurityEvent("Billing INITIALIZED: Gateway processing card **** **** **** ${cardNumber.takeLast(4)} for $${service.price} service.")

        viewModelScope.launch {
            try {
                // Simulate network latency for payment gateway encryption & credit resolution
                kotlinx.coroutines.delay(1800)

                // 1. Log Transaction with unique pay ID
                val txnId = "PAY-MKT-" + UUID.randomUUID().toString().substring(0, 8).uppercase()
                
                // 2. Insert Booking
                val booking = Booking(
                    serviceId = service.id,
                    serviceName = service.name,
                    category = service.category,
                    customerId = customer.id,
                    customerName = customer.name,
                    providerId = service.providerId,
                    providerName = service.providerName,
                    bookingDate = slot.dateString,
                    bookingTime = slot.timeString,
                    totalPrice = service.price,
                    status = "ACCEPTED", // Immediately auto-accepted on successful payment routing
                    paymentStatus = "PAID",
                    paymentId = txnId
                )
                val bookingId = repository.insertBooking(booking)

                // 3. Mark the availability slot as booked
                repository.updateSlotBooking(
                    providerId = service.providerId,
                    dateString = slot.dateString,
                    timeString = slot.timeString,
                    isBooked = true
                )

                // 4. Record financial transaction trail
                val transaction = MarketplaceTransaction(
                    bookingId = bookingId,
                    serviceName = service.name,
                    amount = service.price,
                    paymentId = txnId,
                    cardLast4 = cardNumber.takeLast(4),
                    status = "SUCCESS"
                )
                repository.insertTransaction(transaction)

                // 5. Update Customer Balance
                val updatedCustomer = customer.copy(balance = customer.balance - service.price)
                repository.updateUser(updatedCustomer)
                _currentUser.value = updatedCustomer

                // 6. Credit Provider Earnings immediately
                val provider = repository.getUserById(service.providerId)
                if (provider != null) {
                    val updatedProvider = provider.copy(earnings = provider.earnings + service.price)
                    repository.updateUser(updatedProvider)
                }

                // 7. Add Customer Notification
                repository.insertNotification(
                    UserNotification(
                        userId = customer.id,
                        bookingId = bookingId,
                        title = "Booking Confirmed! 🙏",
                        message = "Your request for '${service.name}' by Pandit ${service.providerName} is confirmed for ${slot.dateString} at ${slot.timeString}. Blessings await!"
                    )
                )

                _paymentState.value = PaymentState.Success(txnId, service.price)
                logSecurityEvent("Billing RESOLVED: Payment successful ($txnId). Devotee '${customer.name}' successfully scheduled Havan/Puja with Pandit '${service.providerName}'.")
                
                // Reload available slots
                loadAvailableSlots(service.providerId, slot.dateString)
                _selectedSlot.value = null

            } catch (e: Exception) {
                _paymentState.value = PaymentState.Error("SecurePayment Gateway failed: ${e.message}")
                logSecurityEvent("Billing ERROR: Gateway resolution aborted: ${e.message}")
            }
        }
    }

    fun resetPaymentState() {
        _paymentState.value = PaymentState.Idle
    }

    // Provider / Admin Booking Actions
    fun updatebookingStatusByRole(booking: Booking, newStatus: String) {
        val user = _currentUser.value ?: return
        val userRole = user.role
        
        // Dynamic access restriction logic based on role
        val isAuthorized = when {
            userRole == "ADMIN" -> true
            userRole == "PROVIDER" && booking.providerId == user.id -> true
            userRole == "CUSTOMER" && booking.customerId == user.id && newStatus == "CANCELLED" -> true
            else -> false
        }
        
        if (!isAuthorized) {
            logSecurityEvent("BLOCKED ACTION: User '${user.name}' ($userRole) attempted unauthorized status modify to '$newStatus' on Booking ID #${booking.id}.")
            return
        }

        viewModelScope.launch {
            val updated = booking.copy(status = newStatus)
            repository.updateBooking(updated)
            logSecurityEvent("Booking STATUS ALTERED: User '${user.name}' ($userRole) updated Booking ID #${booking.id} status to '$newStatus'.")

            val notification = when (newStatus) {
                "ACCEPTED" -> UserNotification(
                    userId = booking.customerId,
                    bookingId = booking.id,
                    title = "Booking Confirmed! 🙏",
                    message = "Pandit ${booking.providerName} has accepted and confirmed your request for '${booking.serviceName}' on ${booking.bookingDate} at ${booking.bookingTime}."
                )
                "COMPLETED" -> UserNotification(
                    userId = booking.customerId,
                    bookingId = booking.id,
                    title = "Service Completed! ✨",
                    message = "Your holy ritual '${booking.serviceName}' by Pandit ${booking.providerName} has been marked as fully completed. May blessings reside with you! Feel free to leave a blessed review feedback."
                )
                "CANCELLED" -> UserNotification(
                    userId = booking.customerId,
                    bookingId = booking.id,
                    title = "Booking Cancelled 🕯️",
                    message = "The booking for '${booking.serviceName}' on ${booking.bookingDate} has been cancelled."
                )
                else -> null
            }
            if (notification != null) {
                repository.insertNotification(notification)
            }

            // If booking was cancelled and was paid, refund the customer!
            if (newStatus == "CANCELLED" && booking.paymentStatus == "PAID") {
                val customer = repository.getUserById(booking.customerId)
                if (customer != null) {
                    repository.updateUser(customer.copy(balance = customer.balance + booking.totalPrice))
                    if (customer.id == user.id) {
                        _currentUser.value = customer // Update active session balance if customer cancelled
                    }
                    logSecurityEvent("Financial REFUND: $${booking.totalPrice} returned to Devotee '${customer.name}' wallet.")
                }
                val provider = repository.getUserById(booking.providerId)
                if (provider != null) {
                    repository.updateUser(provider.copy(earnings = (provider.earnings - booking.totalPrice).coerceAtLeast(0.0)))
                    logSecurityEvent("Financial RECOVERY: $${booking.totalPrice} debited from Pandit '${provider.name}' earnings.")
                }
                
                // Restore availability slot
                repository.updateSlotBooking(
                    providerId = booking.providerId,
                    dateString = booking.bookingDate,
                    timeString = booking.bookingTime,
                    isBooked = false
                )
            }
        }
    }

    // Provider Custom Capabilities
    fun providerAddService(
        name: String,
        category: String,
        description: String,
        price: Double,
        durationMinutes: Int,
        iconName: String
    ) {
        val provider = _currentUser.value ?: return
        if (provider.role != "PROVIDER") {
            logSecurityEvent("BLOCKED ACTION: User '${provider.name}' (${provider.role}) attempted to create Service '$name' without PROVIDER credentials.")
            return
        }

        viewModelScope.launch {
            val newService = Service(
                providerId = provider.id,
                providerName = provider.name,
                name = name,
                category = category,
                description = description,
                price = price,
                durationMinutes = durationMinutes,
                rating = 5.0,
                reviewCount = 0,
                iconName = iconName
            )
            repository.insertService(newService)
            logSecurityEvent("MANTRA CATALOG UPDATED: Pandit '${provider.name}' added new Puja service '$name' ($category) for $${price}.")
        }
    }

    fun providerAddCustomTimeSlot(dateStr: String, timeStr: String) {
        val provider = _currentUser.value ?: return
        if (provider.role != "PROVIDER") {
            logSecurityEvent("BLOCKED ACTION: User '${provider.name}' (${provider.role}) attempted to schedule slot without PROVIDER credentials.")
            return
        }

        viewModelScope.launch {
            val newSlot = AvailabilitySlot(
                providerId = provider.id,
                providerName = provider.name,
                dateString = dateStr,
                timeString = timeStr,
                isBooked = false
            )
            repository.insertSlot(newSlot)
            logSecurityEvent("CALENDAR SLOTS ADDED: Pandit '${provider.name}' scheduled new auspicious availability on $dateStr at $timeStr.")
            // Reload if provider is previewing booking
            loadAvailableSlots(provider.id, _selectedBookingDate.value)
        }
    }

    // Admin Custom Actions
    fun toggleProviderStatus(provider: User) {
        val admin = _currentUser.value ?: return
        if (admin.role != "ADMIN") {
            logSecurityEvent("BLOCKED ACTION: User '${admin.name}' (${admin.role}) attempted to modify provider approval without ADMIN credentials.")
            return
        }
        viewModelScope.launch {
            val toggled = provider.copy(isApproved = !provider.isApproved)
            repository.updateUser(toggled)
            logSecurityEvent("ADMIN CLEARANCE ACTION: Shastri Admin '${admin.name}' toggled active verification status of Pandit '${provider.name}' to: ${toggled.isApproved}.")
        }
    }

    fun deleteServiceByAdmin(service: Service) {
        val admin = _currentUser.value ?: return
        if (admin.role != "ADMIN") {
            logSecurityEvent("BLOCKED ACTION: User '${admin.name}' (${admin.role}) attempted to delete Service '${service.name}' without ADMIN credentials.")
            return
        }
        viewModelScope.launch {
            repository.deleteService(service)
            logSecurityEvent("ADMIN MODERATION ACTION: Shastri Admin '${admin.name}' forcefully deleted service '${service.name}' from global registry.")
        }
    }

    fun updateProviderProfile(biography: String, portfolio: String, serviceArea: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(
                biography = biography,
                portfolio = portfolio,
                serviceArea = serviceArea
            )
            repository.updateUser(updated)
            _currentUser.value = updated
        }
    }

    fun getSlotsForProvider(providerId: Long): Flow<List<AvailabilitySlot>> {
        return repository.getSlotsForProvider(providerId)
    }

    // Submit Review with rating (1-5) and comment
    fun submitReview(bookingId: Long, serviceId: Long, providerId: Long, rating: Int, comment: String) {
        val currentUser = _currentUser.value ?: return
        viewModelScope.launch {
            val review = Review(
                bookingId = bookingId,
                serviceId = serviceId,
                customerId = currentUser.id,
                customerName = currentUser.name,
                providerId = providerId,
                rating = rating,
                comment = comment
            )
            val generatedId = repository.insertReview(review)
            val insertedReview = review.copy(id = generatedId)
            saveReviewToFirestore(insertedReview)

            // Recalculate average rating of the specific Service
            val serviceReviews = repository.getReviewsForService(serviceId).first()
            val totalRating = serviceReviews.sumOf { it.rating }
            val count = serviceReviews.size
            val avgRating = if (count > 0) totalRating.toDouble() / count else rating.toDouble()

            val service = repository.getServiceById(serviceId)
            if (service != null) {
                repository.updateService(
                    service.copy(
                        rating = Math.round(avgRating * 10).toDouble() / 10.0,
                        reviewCount = count
                    )
                )
            }

            // Recalculate average rating for the overall Provider Profile
            val providerReviews = repository.getReviewsForProvider(providerId).first()
            val totalProdRating = providerReviews.sumOf { it.rating }
            val prodCount = providerReviews.size
            val avgProdRating = if (prodCount > 0) totalProdRating.toDouble() / prodCount else rating.toDouble()

            val provider = repository.getUserById(providerId)
            if (provider != null) {
                repository.updateUser(provider.copy(rating = Math.round(avgProdRating * 10).toDouble() / 10.0))
            }
        }
    }
}

class MarketplaceViewModelFactory(
    private val application: Application,
    private val repository: MarketplaceRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MarketplaceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MarketplaceViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
