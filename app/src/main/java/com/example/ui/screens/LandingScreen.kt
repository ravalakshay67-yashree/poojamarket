package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.User
import com.example.ui.theme.parseHexColor
import com.example.ui.viewmodel.MarketplaceViewModel

@Composable
fun LandingScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val allUsers by viewModel.allUsers.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val useFirebaseAuthMode by viewModel.useFirebaseAuthMode.collectAsState()
    val firebaseApiKey by viewModel.firebaseApiKey.collectAsState()
    val firebaseAuthError by viewModel.firebaseAuthError.collectAsState()
    val isFirebaseLoading by viewModel.isFirebaseLoading.collectAsState()

    var firebaseEmail by remember { mutableStateOf("") }
    var firebasePassword by remember { mutableStateOf("") }
    var firebaseName by remember { mutableStateOf("") }
    var firebaseRole by remember { mutableStateOf("CUSTOMER") } // "CUSTOMER" or "PROVIDER"
    var isSignUpMode by remember { mutableStateOf(false) }
    var showApiKeyManager by remember { mutableStateOf(false) }
    var apiKeyInput by remember { mutableStateOf(firebaseApiKey) }

    val scrollState = rememberScrollState()

    // Breathing pulse for sacred aura
    val infiniteTransition = rememberInfiniteTransition(label = "AuraPulse")
    val scaleVal by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ScalePulse"
    )

    val alphaVal by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "AlphaPulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF3E0), // Sandalwood cream
                        Color(0xFFFAF6F0), // Ivory Sandalwood
                        Color(0xFFFFE0B2)  // Soft light orange sunset
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Decorative Sacred Sun Mandala in Top-Right
        Box(
            modifier = Modifier
                .offset(x = 100.dp, y = (-50).dp)
                .size(240.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFB74D).copy(alpha = 0.25f),
                            Color(0xFFFFE0B2).copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Sacred Sound Icon & Logo Brand
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .scale(scaleVal)
                    .shadow(16.dp, shape = CircleShape, ambientColor = Color(0xFFE65100), spotColor = Color(0xFFE65100))
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF9100), // Vibrant Saffron
                                Color(0xFFE65100)  // Deep Saffron
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Diya glow effect behind the icon
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(alphaVal)
                        .background(Color(0xFFFFD54F))
                )
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = "Holy Diya Flame",
                    tint = Color.White,
                    modifier = Modifier.size(46.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // App Brand Name & Vedic Tagline
            Text(
                text = "Gor Ada",
                fontWeight = FontWeight.Black,
                fontSize = 32.sp,
                color = Color(0xFFE65100), // Deep sacred Saffron
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Vedic Wisdom • Sanctified Ceremonies • Blessed Homes",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color(0xFFD84315), // Deep Brick Red
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Mission Statement Text Board
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                border = BorderStroke(1.dp, Color(0xFFF5EFE6)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Bridging Devotion & Tradition",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF4E342E) // Deep sandalwood wood tone
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Book authentic, highly-scholarly Pandit Jis for पवित्र Havans, Auspicious Lagan Vidhis, standard Kathas, and astrological Vastu Shanti Pujas conducted with pristine Vedic rituals.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF5D4037),
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Highlight Categories (Visual Cards Row)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Devotional Offerings Available:",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = Color(0xFF3E2723),
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )
            }

            val highlights = listOf(
                OfferingHighlight("Havans", "Consciousness-expanding fires.", Icons.Default.LocalFireDepartment, Color(0xFFFF5722)),
                OfferingHighlight("Lagan Vidhi", "Vedic wedding sacraments.", Icons.Default.Favorite, Color(0xFFE91E63)),
                OfferingHighlight("Sanskar", "Spiritual milestones & Pujas.", Icons.Default.SelfImprovement, Color(0xFF009688)),
                OfferingHighlight("Festivals", "Auspicious planetary remedy.", Icons.Default.WbSunny, Color(0xFFD84315))
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                items(highlights) { high ->
                    Card(
                        modifier = Modifier
                            .width(135.dp)
                            .height(115.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFF3E0)),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(high.color.copy(alpha = 0.12f), shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = high.icon,
                                    contentDescription = high.title,
                                    tint = high.color,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = high.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF3E2723)
                                )
                                Text(
                                    text = high.desc,
                                    fontSize = 9.sp,
                                    color = Color.Gray,
                                    lineHeight = 11.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // MODERN MODE SELECTOR SEGMENT (Sandbox vs Secure Firebase)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF7EFE5)),
                border = BorderStroke(1.dp, Color(0xFFE9C46A).copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Sandbox Option
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.setUseFirebaseAuthMode(false) },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (!useFirebaseAuthMode) Color.White else Color.Transparent
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (!useFirebaseAuthMode) 2.dp else 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Sandbox Option Indicator",
                                tint = if (!useFirebaseAuthMode) Color(0xFFE65100) else Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Sandbox Switcher",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (!useFirebaseAuthMode) Color(0xFFE65100) else Color.Gray
                            )
                        }
                    }

                    // Secure Firebase Option
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.setUseFirebaseAuthMode(true) },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (useFirebaseAuthMode) Color.White else Color.Transparent
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (useFirebaseAuthMode) 2.dp else 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Secure Firebase Auth Link Indicator",
                                tint = if (useFirebaseAuthMode) Color(0xFFE65100) else Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Secure Firebase Auth",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (useFirebaseAuthMode) Color(0xFFE65100) else Color.Gray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!useFirebaseAuthMode) {
                // SANDBOX MODE: LOCAL PERSONA SWITCHER SWITCH LIST
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = "Choose Devotional Selector Role:",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Color(0xFF3E2723),
                        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                    )
                }

                Text(
                    text = "Select your simulator persona to explore different sides of our authentic Vedic marketplace",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, bottom = 12.dp)
                )

                allUsers.forEach { user ->
                    val isSelected = currentUser?.id == user.id
                    val border = if (isSelected) {
                        BorderStroke(2.dp, Color(0xFFE65100))
                    } else {
                        BorderStroke(1.dp, Color(0xFFE3D5CA))
                    }
                    val background = if (isSelected) {
                        Color(0xFFFFFAF0)
                    } else {
                        Color.White
                    }

                    val roleLabel = when (user.role) {
                        "CUSTOMER" -> "Yajamana / Devotee (Book pujas & manage wallet)"
                        "PROVIDER" -> "Pandit Ji / Acharya (Offer services & manage slots)"
                        "ADMIN" -> "Dharma Board (Approve pandits & view statistics)"
                        else -> user.role
                    }

                    val roleBrief = when (user.role) {
                        "CUSTOMER" -> "Simulate a devotee finding Pandits, scheduling Havans, making wallet payments, and viewing bookings."
                        "PROVIDER" -> "Simulate a sanctified Pandit adding holy puja categories, listing Sanskrit slokas, and editing daily time slots."
                        "ADMIN" -> "Simulate the temple managing committee approving new Pandit applications and reviewing complete system revenue."
                        else -> ""
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { viewModel.switchUser(user.id) }
                            .testTag("landing_persona_${user.id}"),
                        shape = RoundedCornerShape(12.dp),
                        border = border,
                        colors = CardDefaults.cardColors(containerColor = background),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(parseHexColor(user.avatarColorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.name.take(1).uppercase(),
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = user.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF3E2723)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = parseHexColor(user.avatarColorHex).copy(alpha = 0.15f),
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = user.role,
                                            fontSize = 9.sp,
                                            color = parseHexColor(user.avatarColorHex),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = roleLabel,
                                    fontSize = 11.sp,
                                    color = Color(0xFFD84315),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                Text(
                                    text = roleBrief,
                                    fontSize = 10.sp,
                                    color = Color.DarkGray,
                                    lineHeight = 13.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // PRODUCTION SECURE MODE: FIREBASE SECURE SESSION INTERFACE
                Text(
                    text = "🔒 Secured by Google Firebase Auth Services",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                if (currentUser != null && currentUser?.firebaseUid != null) {
                    // Logged In Status Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, Color(0xFF2E7D32)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active Authenticated Session Confirm Image",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Authenticated with Firebase Security",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFF1B5E20)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Logged in as ${currentUser?.name} (${currentUser?.role})",
                                fontSize = 12.sp,
                                color = Color(0xFF33691E)
                            )
                            Text(
                                text = "Email: ${currentUser?.email}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.firebaseSignOut() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ExitToApp, contentDescription = "Exit App Click Indicator", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sign Out Securely", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    // Firebase API Configuration Collapsible Block
                    val hasUnconfiguredKey = firebaseApiKey.isBlank() || firebaseApiKey.startsWith("AIzaSyD-sample")

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (hasUnconfiguredKey) 3.dp else 1.dp),
                        border = BorderStroke(1.dp, if (hasUnconfiguredKey) Color(0xFFC62828) else Color(0xFFB0BEC5)),
                        colors = CardDefaults.cardColors(
                            containerColor = if (hasUnconfiguredKey) Color(0xFFFFEBEE) else Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showApiKeyManager = !showApiKeyManager },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Setting Configuration Action Options Symbol",
                                        tint = if (hasUnconfiguredKey) Color(0xFFC62828) else Color(0xFF0D47A1),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Firebase Project Setup Configuration",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (hasUnconfiguredKey) Color(0xFFD32F2F) else Color(0xFF333333)
                                    )
                                }
                                Icon(
                                    imageVector = if (showApiKeyManager) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            if (showApiKeyManager || hasUnconfiguredKey) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "To allow Pandit Jis and Devotees to register secure authentication accounts on your own platform:\n" +
                                           "1. Visit console.firebase.google.com and open your desired Project Settings.\n" +
                                           "2. Under 'General Settings', copy the 'Web API Key'.\n" +
                                           "3. Paste and Save it here in the field below so the SDK REST Endpoint is authenticated successfully.",
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                    color = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = apiKeyInput,
                                    onValueChange = { apiKeyInput = it },
                                    label = { Text("Web API Key", fontSize = 11.sp) },
                                    placeholder = { Text("AIzaSyD...") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("firebase_api_key_field"),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 11.sp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { 
                                        viewModel.updateFirebaseApiKey(apiKeyInput)
                                        showApiKeyManager = false
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D47A1)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                ) {
                                    Text("Save Firebase Configuration API Key", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // TAB REGISTER OR LOG IN FORM SHEET
                    Card(
                        border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Secondary Sub Tab
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { isSignUpMode = false },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (!isSignUpMode) Color(0xFFE65100) else Color(0xFFECEFF1),
                                        contentColor = if (!isSignUpMode) Color.White else Color.DarkGray
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                ) {
                                    Text("Log In", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { isSignUpMode = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSignUpMode) Color(0xFFE65100) else Color(0xFFECEFF1),
                                        contentColor = if (isSignUpMode) Color.White else Color.DarkGray
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                ) {
                                    Text("Sign Up", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Enter Custom fields
                            if (isSignUpMode) {
                                OutlinedTextField(
                                    value = firebaseName,
                                    onValueChange = { firebaseName = it },
                                    label = { Text("Display / Full Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("firebase_signup_name_field"),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            OutlinedTextField(
                                value = firebaseEmail,
                                onValueChange = { firebaseEmail = it },
                                label = { Text("Email Address") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("firebase_email_field"),
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = firebasePassword,
                                onValueChange = { firebasePassword = it },
                                label = { Text("Password (min 6 characters)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("firebase_password_field"),
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                            )

                            if (isSignUpMode) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Choose Devotional Role Account:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF3E2723)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Customer Chip Option
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { firebaseRole = "CUSTOMER" },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(
                                            width = if (firebaseRole == "CUSTOMER") 2.dp else 1.dp,
                                            color = if (firebaseRole == "CUSTOMER") Color(0xFFE65100) else Color(0xFFE0E0E0)
                                        ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (firebaseRole == "CUSTOMER") Color(0xFFFFF3E0) else Color.White
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Devotee (Yajamana)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (firebaseRole == "CUSTOMER") Color(0xFFE65100) else Color.Gray,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }

                                    // Provider Chip Option
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { firebaseRole = "PROVIDER" },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(
                                            width = if (firebaseRole == "PROVIDER") 2.dp else 1.dp,
                                            color = if (firebaseRole == "PROVIDER") Color(0xFFE65100) else Color(0xFFE0E0E0)
                                        ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (firebaseRole == "PROVIDER") Color(0xFFFFF3E0) else Color.White
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Pandit Ji (Acharya)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (firebaseRole == "PROVIDER") Color(0xFFE65100) else Color.Gray,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    if (isSignUpMode) {
                                        viewModel.firebaseSignUp(firebaseEmail, firebasePassword, firebaseName, firebaseRole)
                                    } else {
                                        viewModel.firebaseSignIn(firebaseEmail, firebasePassword)
                                    }
                                },
                                enabled = !isFirebaseLoading,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .testTag("firebase_submit_button")
                            ) {
                                if (isFirebaseLoading) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                                } else {
                                    Text(
                                        text = if (isSignUpMode) "Register Secured Account" else "Sign In Securing Devotion",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            firebaseAuthError?.let { err ->
                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Error notification badge",
                                            tint = Color(0xFFD32F2F),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = err,
                                            fontSize = 11.sp,
                                            color = Color(0xFFC62828),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Beautiful primary action to enter app and dismiss landing page
            val entryAllowed = !useFirebaseAuthMode || (currentUser != null && currentUser?.firebaseUid != null)
            Button(
                onClick = {
                    viewModel.setEcosystemApp("hub")
                    viewModel.setShowLandingPage(false)
                },
                enabled = entryAllowed,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE65100), // Pure Saffron
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("enter_temple_button"),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = if (entryAllowed) 4.dp else 0.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (useFirebaseAuthMode) {
                            if (currentUser != null) "Proceed as ${currentUser?.name}" else "Sign In Securely to Enter"
                        } else {
                            "Enter Sacred Space"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Subdued disclaimer footer
            Text(
                text = "Preserving authentic Sanatan tradition & empowering Purohits spiritually.",
                fontStyle = FontStyle.Italic,
                fontSize = 9.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

data class OfferingHighlight(
    val title: String,
    val desc: String,
    val icon: ImageVector,
    val color: Color
)
