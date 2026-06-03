package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Service
import com.example.data.model.MarketplaceTransaction
import com.example.data.model.User
import com.example.ui.viewmodel.MarketplaceViewModel
import com.example.ui.theme.parseHexColor

@Composable
fun AdminScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val users by viewModel.allUsers.collectAsState()
    val services by viewModel.services.collectAsState()
    val bookings by viewModel.allBookings.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    var activeSubTab by remember { mutableStateOf("dashboard") } // "dashboard", "moderation", "providers"

    // Analytical parameters computing
    val totalRevenue = remember(transactions) {
        transactions.sumOf { it.amount }
    }
    val providers = remember(users) {
        users.filter { it.role == "PROVIDER" }
    }
    val customers = remember(users) {
        users.filter { it.role == "CUSTOMER" }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Quick high-level platform stats
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    "CONSOLIDATED MARKETPLACE LEDGER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Platform Volume", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$${String.format("%.2f", totalRevenue)}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF4CAF50))
                    }
                    Column {
                        Text("Gross Bookings", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${bookings.size} total", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Subscribers", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${customers.size} buyers", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Sub Navigation controls (Horizontally scrollable to fit all administrative perspectives seamlessly)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val tabs = listOf(
                "dashboard" to "Ledger Overview",
                "registrations" to "User Regs (All)",
                "categories" to "Puja Categories",
                "transactions" to "Transactions",
                "moderation" to "Services Mod",
                "providers" to "Provider Audit",
                "firestore" to "Firestore Console",
                "logs" to "Security Logs"
            )
            tabs.forEach { (key, label) ->
                val isSelected = activeSubTab == key
                Button(
                    onClick = { activeSubTab = key },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("admin_tab_$key")
                ) {
                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // SCROLLABLE SUBSECTION PANEL
        when (activeSubTab) {
            "dashboard" -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Vedic Platform Statistics Overview",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    val firestoreProjectId by viewModel.firebaseProjectId.collectAsState()
                    val isSyncing by viewModel.isFirestoreSyncing.collectAsState()
                    val statusMsg by viewModel.firestoreStatusMessage.collectAsState()

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CloudQueue, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("FIREBASE FIRESTORE DATA COUPLING", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onTertiaryContainer)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (firestoreProjectId.isBlank()) "Operating in Mocked Sandbox Mode. Real HTTP Firestore requests will simulate changes locally. Bind a Project ID in 'Firestore Console' to connect to live databases."
                                       else "Connected via REST: '${firestoreProjectId}'. Click 'Firestore Console' to sync database schemas instantly.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                            )
                            statusMsg?.let { msg ->
                                Spacer(modifier = Modifier.height(8.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(msg, fontSize = 10.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                        Icon(Icons.Default.Close, contentDescription = "dismiss", modifier = Modifier.size(12.dp).clickable { viewModel.clearFirestoreStatusMessage() })
                                    }
                                }
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Operational Quick Tasks", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            Button(
                                onClick = { viewModel.syncUsersToFirestore() },
                                modifier = Modifier.fillMaxWidth().testTag("sync_users_home_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outlineVariant),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.SyncAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sync Devotee Registrations to Firestore", fontSize = 11.sp)
                            }
                            
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            Button(
                                onClick = { viewModel.syncTransactionsToFirestore() },
                                modifier = Modifier.fillMaxWidth().testTag("sync_txns_home_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outlineVariant),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sync Transactions Logs to Firestore", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            "registrations" -> {
                var searchPattern by remember { mutableStateOf("") }
                var roleSelection by remember { mutableStateOf("ALL") }
                val allUsersList by viewModel.allUsers.collectAsState()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = "Vedic Subscriber Registrations Journal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )

                    // Filters & Search Box
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchPattern,
                            onValueChange = { searchPattern = it },
                            placeholder = { Text("Filter by Name ...", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("reg_search_field"),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp),
                            shape = RoundedCornerShape(8.dp)
                        )

                        // Simple toggler of Roles
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("ALL", "CUSTOMER", "PROVIDER", "ADMIN").forEach { r ->
                                val active = roleSelection == r
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier.clickable { roleSelection = r }
                                ) {
                                    Text(
                                        text = r.take(4),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    val filteredRegs = remember(allUsersList, searchPattern, roleSelection) {
                        allUsersList.filter { u ->
                            val matchesSearch = u.name.contains(searchPattern, ignoreCase = true) || u.email.contains(searchPattern, ignoreCase = true)
                            val matchesRole = roleSelection == "ALL" || u.role.uppercase() == roleSelection
                            matchesSearch && matchesRole
                        }
                    }

                    if (filteredRegs.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No users matched filters.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        ) {
                            items(filteredRegs, key = { it.id }) { u ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(18.dp)).background(parseHexColor(u.avatarColorHex)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(u.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(u.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(u.email, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("Role: ${u.role} ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                if (u.role == "CUSTOMER") {
                                                    Text("• Wallet: $${String.format("%.2f", u.balance)}", fontSize = 10.sp, color = Color(0xFF2E7D32))
                                                } else if (u.role == "PROVIDER") {
                                                    Text("• Earnings: $${String.format("%.2f", u.earnings)}", fontSize = 10.sp, color = Color(0xFFEF6C00))
                                                }
                                            }
                                        }

                                        // Admin interventions
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (u.role == "CUSTOMER") {
                                                IconButton(
                                                    onClick = {
                                                        // Grant token balance
                                                        val updatedU = u.copy(balance = u.balance + 100.0)
                                                        viewModel.updateUserByAdmin(updatedU)
                                                    }
                                                ) {
                                                    Icon(Icons.Default.AddCard, contentDescription = "Add Funds", tint = Color(0xFF2E7D32), modifier = Modifier.size(20.dp))
                                                }
                                            }
                                            
                                            // Toggle Roles Cycle
                                            IconButton(
                                                onClick = {
                                                    val nextRole = when (u.role) {
                                                        "CUSTOMER" -> "PROVIDER"
                                                        "PROVIDER" -> "ADMIN"
                                                        else -> "CUSTOMER"
                                                    }
                                                    val updated = u.copy(role = nextRole)
                                                    viewModel.updateUserByAdmin(updated)
                                                }
                                            ) {
                                                Icon(Icons.Default.ManageAccounts, contentDescription = "Change Role", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "categories" -> {
                val currentCategories by viewModel.serviceCategories.collectAsState()
                var newCatInput by remember { mutableStateOf("") }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = "Vedic Ritual Category Management Panel",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )

                    // Add Category Composer
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newCatInput,
                                onValueChange = { newCatInput = it },
                                placeholder = { Text("Sacred Category Name (e.g. Bhajan)...", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("category_composer_input"),
                                shape = RoundedCornerShape(8.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (newCatInput.isNotBlank()) {
                                        viewModel.addCategory(newCatInput)
                                        newCatInput = ""
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("add_category_submit")
                            ) {
                                Text("Add", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Active Dynamic Categories", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        TextButton(
                            onClick = { viewModel.pullCategoriesFromFirestore() }
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Re-fetch Firestore Schema", fontSize = 10.sp)
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        items(currentCategories) { cat ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = when(cat) {
                                                "Havan" -> Icons.Default.LocalFireDepartment
                                                "Lagan Vidhi" -> Icons.Default.Favorite
                                                "Sanskar" -> Icons.Default.SelfImprovement
                                                "Festival" -> Icons.Default.WbSunny
                                                else -> Icons.Default.AutoAwesome
                                            },
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(cat, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    
                                    IconButton(
                                        onClick = { viewModel.deleteCategory(cat) }
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "transactions" -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Platform Financial Ledger Logs",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        Button(
                            onClick = { viewModel.syncTransactionsToFirestore() },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rep Firestore", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (transactions.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No billing operations recorded on platform yet.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            items(transactions, key = { it.id }) { txn ->
                                AdminTransactionCard(txn = txn)
                            }
                        }
                    }
                }
            }

            "firestore" -> {
                val projId by viewModel.firebaseProjectId.collectAsState()
                val isSyncing by viewModel.isFirestoreSyncing.collectAsState()
                val statusMessage by viewModel.firestoreStatusMessage.collectAsState()
                var editProjId by remember { mutableStateOf(projId) }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Google Firebase Firestore Control Board",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    OutlinedTextField(
                        value = editProjId,
                        onValueChange = { editProjId = it },
                        label = { Text("Google Firebase Project ID (e.g. my-dharma-market)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("firestore_project_id_field"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.updateFirebaseProjectId(editProjId) },
                            modifier = Modifier.weight(1f).testTag("save_firestore_project_id_btn"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Bind Project", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                editProjId = ""
                                viewModel.updateFirebaseProjectId("")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Reset Sandbox", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Live Cloud Synchronization Targets", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // User sync row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Collection '/users'", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("Pushes all devotees & priests", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(
                                    onClick = { viewModel.syncUsersToFirestore() },
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.testTag("sync_users_col_btn")
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Replicate Collection", fontSize = 9.sp)
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 10.dp))

                            // Categories sync row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Collection '/categories'", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("Synchronizes dynamic ritual categories", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    OutlinedButton(
                                        onClick = { viewModel.pullCategoriesFromFirestore() },
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text("Pull", fontSize = 9.sp)
                                    }
                                    Button(
                                        onClick = { viewModel.pushCategoriesToFirestore() },
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier.testTag("sync_categories_col_btn")
                                    ) {
                                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text("Push", fontSize = 9.sp)
                                    }
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 10.dp))

                            // Transactions sync row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Collection '/transactions'", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("Replicates ledger stream", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(
                                    onClick = { viewModel.syncTransactionsToFirestore() },
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.testTag("sync_transactions_col_btn")
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Replicate Ledger", fontSize = 9.sp)
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 10.dp))

                            // Reviews sync row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Collection '/reviews'", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("Replicates devotee feedback & ratings", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(
                                    onClick = { viewModel.syncReviewsToFirestore() },
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.testTag("sync_reviews_col_btn")
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Replicate Reviews", fontSize = 9.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    if (isSyncing) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Dispatching REST HTTP threads to Google Cloud...", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            "moderation" -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = "Moderate Active Service Listings",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    if (services.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No published listings in system.", fontSize = 14.sp)
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            items(services, key = { it.id }) { service ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(service.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("Pandit Ji: ${service.providerName} • Price: $${service.price}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("Category: ${service.category}", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                        }

                                        OutlinedButton(
                                            onClick = { viewModel.deleteServiceByAdmin(service) },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Ban Listing", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "providers" -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = "Verify Provider Credentials & Toggle Locks",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    if (providers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No providers registered.", fontSize = 14.sp)
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            items(providers, key = { it.id }) { provider ->
                                AdminProviderCard(
                                    provider = provider,
                                    onToggleApproval = { viewModel.toggleProviderStatus(provider) }
                                )
                            }
                        }
                    }
                }
            }

            "logs" -> {
                val securityLogs by viewModel.securityAuditLogs.collectAsState()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = "Live Firewall Policy & Security Events Feed",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    if (securityLogs.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No biometric or rule clearance events recorded.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            items(securityLogs) { log ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (log.contains("BLOCKED")) Color(0xFFFFEBEE)
                                                         else if (log.contains("GRANTED") || log.contains("RESOLVED")) Color(0xFFE8F5E9)
                                                         else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (log.contains("BLOCKED")) Color(0xFFEF9A9A)
                                        else if (log.contains("GRANTED") || log.contains("RESOLVED")) Color(0xFFA5D6A7)
                                        else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (log.contains("BLOCKED")) Icons.Default.Lock
                                                          else if (log.contains("GRANTED") || log.contains("RESOLVED")) Icons.Default.VerifiedUser
                                                          else Icons.Default.Info,
                                            contentDescription = null,
                                            tint = if (log.contains("BLOCKED")) Color(0xFFC62828)
                                                   else if (log.contains("GRANTED") || log.contains("RESOLVED")) Color(0xFF2E7D32)
                                                   else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = log,
                                            fontSize = 11.sp,
                                            color = if (log.contains("BLOCKED")) Color(0xFFB71C1C)
                                                   else if (log.contains("GRANTED") || log.contains("RESOLVED")) Color(0xFF1B5E20)
                                                   else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Medium,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTransactionCard(txn: MarketplaceTransaction) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = txn.paymentId,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "$${String.format("%.2f", txn.amount)}",
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF4CAF50),
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Service: ${txn.serviceName}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Method: ${txn.paymentMethod} (•••• ${txn.cardLast4})",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )

                Text(
                    text = "Status: ${txn.status}",
                    fontSize = 11.sp,
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AdminProviderCard(
    provider: User,
    onToggleApproval: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar profile bubble
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(parseHexColor(provider.avatarColorHex)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    provider.name.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(provider.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Escaped earnings: $${String.format("%.2f", provider.earnings)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(12.dp))
                    Text(" ${provider.rating} Rating", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Green approval or yellow suspend toggler
            Button(
                onClick = onToggleApproval,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (provider.isApproved) MaterialTheme.colorScheme.errorContainer
                    else Color(0xFF4CAF50),
                    contentColor = if (provider.isApproved) MaterialTheme.colorScheme.onErrorContainer
                    else Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (provider.isApproved) "Suspend" else "Approve",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
