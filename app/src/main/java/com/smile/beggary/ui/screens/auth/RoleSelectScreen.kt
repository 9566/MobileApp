package com.smile.beggary.ui.screens.auth

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*

/**
 * 🏛️ Role Identification Terminal (Master Standard)
 * Clean, structured, and professional role selection.
 */
enum class UserRole(val label: String, val description: String, val emoji: String) {
    IA("Implementing Agency", "Administrative access for survey approval, monitoring and overall project management.", "🏛️"),
    SURVEYOR("Field Surveyor", "Field-level access for beneficiary data capture, geotagging and enrollment.", "📋")
}

@Composable
fun RoleSelectScreen(onRoleSelected: (String) -> Unit) {
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SmileSurface)
            .verticalScroll(rememberScrollState())
    ) {
        // 🏛️ Security Header (Official)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(Brush.verticalGradient(listOf(GradientStart, GradientMid, GradientEnd))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Verified, null, tint = Color.White, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(16.dp))
                Text(
                    "LOGGED IN SECURELY",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
                Text(
                    "Identity Verified",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // 🛡️ Role Choice Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-32).dp),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            colors = CardDefaults.cardColors(containerColor = SmileSurface),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp)) {
                Text(
                    "Access Designation",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SmileBlue,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Select your designated operational role to proceed to your dashboard.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(Modifier.height(32.dp))

                UserRole.entries.forEach { role ->
                    val isSelected = selectedRole == role
                    val scale by animateFloatAsState(if (isSelected) 1.02f else 1f, label = "scale")

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(scale)
                            .padding(vertical = 8.dp)
                            .clickable { selectedRole = role },
                        shape = SmileShapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) SmileBlue else SmileCardLight
                        ),
                        elevation = CardDefaults.cardElevation(if (isSelected) 4.dp else 1.dp),
                        border = if (!isSelected) BorderStroke(1.dp, NeutralGray200) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(SmileShapes.small)
                                    .background(
                                        if (isSelected) Color.White.copy(0.15f)
                                        else SmileBlueMuted
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(role.emoji, fontSize = 24.sp)
                            }
                            Spacer(Modifier.width(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    role.label,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextPrimary
                                )
                                Text(
                                    role.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) Color.White.copy(0.8f) else TextSecondary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(40.dp))

                Button(
                    onClick = { selectedRole?.let { onRoleSelected(it.name) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue),
                    enabled = selectedRole != null
                ) {
                    Text("PROCEED TO DASHBOARD", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    Icon(Icons.Default.Verified, null, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
