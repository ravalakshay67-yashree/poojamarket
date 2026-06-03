package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.User
import com.example.ui.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EcosystemHubScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val securityLogs by viewModel.securityAuditLogs.collectAsState()
    
    var blockedAppDetail by remember { mutableStateOf<String?>(null) } // "provider", "admin"
    var showSelfPromoteDialog by remember { mutableStateOf(false) }
    var selectedRoleToPromote by remember { mutableStateOf("") }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF8E1), // Light incense cream
                        Color(0xFFF5EFE6)  // Mellow Sandalwood
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Sacred Top Header section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFFE65100), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Hub,
                        contentDescription = "Hub Portal logo",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "DHARMA ECOSYSTEM HUB",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color(0xFF3E2723),
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Unified Multi-App Portal Entry Gateway",
                        fontSize = 11.sp,
                        color = Color(0xFFD84315),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Interactive Dynamic Session Ribbon
            Card(
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE0C097)),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFFFCC80), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = currentUser?.name ?: "Guest Session",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF3E2723)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color(0xFF4CAF50), shape = CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Role: ${currentUser?.role ?: "GUEST"}",
                                    fontSize = 10.sp,
                                    color = Color(0xFFD84315),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFFAF0), shape = RoundedCornerShape(50.dp))
                            .border(1.dp, Color(0xFFFFF3E0), shape = RoundedCornerShape(50.dp))
                            .clickable { viewModel.setShowLandingPage(true) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SwitchAccount,
                                contentDescription = null,
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Switch Login",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                        }
                    }
                }
            }

            Text(
                text = "Launch Standalone Ecosystem Applications:",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = Color(0xFF3E2723),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Grid or Column of the 3 standalone apps
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // APP 1: Yajamana Client
                AppModuleCard(
                    title = "Divine Yajamana",
                    subtitle = "Devotee Client App",
                    description = "Sacred booking platform for devotees. Deposit virtual funds, schedule Havans or Vedic ceremonies, track Pandit states, and submit holy reviews.",
                    icon = Icons.Default.LocalFireDepartment,
                    colorAccent = Color(0xFFE65100), // Saffron Gold
                    appKey = "customer",
                    isAccessible = true,
                    statusText = "Open to All Sessions",
                    onLaunch = { 
                        viewModel.requestAppAccess("customer")
                    }
                )

                // APP 2: Acharya Workspace
                val isProviderAccessible = currentUser?.role == "PROVIDER" || currentUser?.role == "ADMIN"
                AppModuleCard(
                    title = "Pandit Ji Guru",
                    subtitle = "Acharya Workspace Platform",
                    description = "Comprehensive platform for vetted priests. Manage Vedic services, define personalized sanskrit slokas, set daily calendar availability, and accept devotee requests.",
                    icon = Icons.Default.SelfImprovement,
                    colorAccent = Color(0xFFFF8F00), // Turmeric Amber
                    appKey = "provider",
                    isAccessible = isProviderAccessible,
                    statusText = if (isProviderAccessible) "Verified Access Granted" else "Locked - Provider Clearance Required",
                    onLaunch = {
                        val granted = viewModel.requestAppAccess("provider")
                        if (!granted) {
                            blockedAppDetail = "provider"
                            selectedRoleToPromote = "PROVIDER"
                        }
                    }
                )

                // APP 3: Shastri Admin Portal
                val isAdminAccessible = currentUser?.role == "ADMIN"
                AppModuleCard(
                    title = "Shastri Command Board",
                    subtitle = "Super Admin Console",
                    description = "Unified supervisory console. Run analytical reviews, trigger live cloud rest synchronization, veto or verify priest permissions and review platform-wide audit trials.",
                    icon = Icons.Default.AdminPanelSettings,
                    colorAccent = Color(0xFF311B92), // Indigo purple
                    appKey = "admin",
                    isAccessible = isAdminAccessible,
                    statusText = if (isAdminAccessible) "Full Access Granted" else "Locked - Shastri Admin Credentials Required",
                    onLaunch = {
                        val granted = viewModel.requestAppAccess("admin")
                        if (!granted) {
                            blockedAppDetail = "admin"
                            selectedRoleToPromote = "ADMIN"
                        }
                    }
                )
            }

            // Beautiful Real-time Live Security Audit Mini-feed at the bottom
            Card(
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFD7CCC8)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFEBE9)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .padding(top = 10.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = Color(0xFF5D4037),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "LIVE BIOMETRIC & RULE CLEARANCE LOGS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = Color(0xFF3E2723),
                                letterSpacing = 0.5.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF424242), shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "REAL-TIME SECURED",
                                fontSize = 8.sp,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (securityLogs.isEmpty()) {
                        Text(
                            "No events recorded.",
                            fontSize = 9.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            items(securityLogs.take(3)) { log ->
                                Text(
                                    text = log,
                                    fontSize = 9.sp,
                                    color = if (log.contains("BLOCKED")) Color(0xFFC62828) 
                                            else if (log.contains("GRANTED")) Color(0xFF2E7D32)
                                            else Color(0xFF4E342E),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // Blocked App Clearance Challenge Dialog
        blockedAppDetail?.let { app ->
            val appTitle = if (app == "provider") "Pandit Ji Guru" else "Shastri Command Board"
            val requiredRole = selectedRoleToPromote
            
            Dialog(onDismissRequest = { blockedAppDetail = null }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, Color(0xFFC62828))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFFFFEBEE), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Access Blocked Icon",
                                tint = Color(0xFFD32F2F),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Access Blocked • Low Clearance",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = Color(0xFFC62828)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Dharma identity policies enforce strict separation: You are currently signed in with role '${currentUser?.role ?: "GUEST"}', which lacks the necessary '$requiredRole' clearance required to open the '$appTitle' application standalone package.",
                            fontSize = 11.sp,
                            color = Color.DarkGray,
                            textAlign = TextAlign.Center,
                            lineHeight = 15.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Live mock of ecosystem connected overrides
                        Text(
                            text = "SIMULAR OVERRIDE OPTIONS (Ecosystem Sandbox):",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Gray,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                viewModel.promoteCurrentUserTo(requiredRole)
                                viewModel.setEcosystemApp(app)
                                blockedAppDetail = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Elevate Role & Open Standalone",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedButton(
                            onClick = { 
                                blockedAppDetail = null
                                viewModel.logSecurityEvent("Clearance rejected: Client declined role elevation override.")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color.Gray)
                        ) {
                            Text("Cancel & Return to Hub", fontSize = 11.sp, color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppModuleCard(
    title: String,
    subtitle: String,
    description: String,
    icon: ImageVector,
    colorAccent: Color,
    appKey: String,
    isAccessible: Boolean,
    statusText: String,
    onLaunch: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isAccessible) 1.5.dp else 1.dp,
            color = if (isAccessible) colorAccent.copy(alpha = 0.6f) else Color(0xFFE0D4C5)
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isAccessible) Color.White else Color(0xFFF9F6F0)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isAccessible) 3.dp else 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onLaunch() }
            .testTag("hub_app_card_$appKey")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(colorAccent.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = colorAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = Color(0xFF3E2723)
                        )
                        Text(
                            text = subtitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = colorAccent,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                // Small indicator pill
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isAccessible) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .background(
                                    color = if (isAccessible) Color(0xFF2E7D32) else Color(0xFFC62828),
                                    shape = CircleShape
                                )
                        )
                        Text(
                            text = if (isAccessible) "ACCESSIBLE" else "LOCKED",
                            fontSize = 8.sp,
                            color = if (isAccessible) Color(0xFF1B5E20) else Color(0xFFC62828),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = description,
                fontSize = 11.sp,
                color = if (isAccessible) Color.DarkGray else Color.Gray,
                lineHeight = 15.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = statusText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isAccessible) Color(0xFF5D4037) else Color(0xFFD32F2F)
                )

                Button(
                    onClick = { onLaunch() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAccessible) colorAccent else Color.Gray.copy(alpha = 0.3f),
                        contentColor = if (isAccessible) Color.White else Color.Gray
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(
                        text = if (isAccessible) "Launch App" else "Unlock Portal",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
