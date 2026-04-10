package com.smile.beggary.ui.screens.auth

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import com.smile.beggary.R
import com.smile.beggary.ui.theme.*
import com.smile.beggary.ui.components.*
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun LoginScreen(
    onOtpSent: (String, String) -> Unit,
    onNavigateToIARegistration: () -> Unit = {}
) {
    var mobile by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var mobileError by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        return if (mobile.length != 10 || !mobile.all { it.isDigit() }) {
            mobileError = "Invalid 10-digit mobile identifier"
            false
        } else {
            mobileError = null
            true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SmileSurface)
            .verticalScroll(rememberScrollState())
    ) {
        // Official Header Gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    Brush.verticalGradient(listOf(GradientStart, GradientMid, GradientEnd))
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(id = R.drawable.ic_smile_logo),
                    contentDescription = "SMILE Logo",
                    modifier = Modifier.size(100.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "SMILE SURVEY",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
                Text(
                    "Department of Social Justice & Empowerment",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Authentication Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-32).dp)
                .padding(horizontal = 0.dp),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            colors = CardDefaults.cardColors(containerColor = SmileSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp)) {
                Text(
                    "Officer Identification",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SmileBlue
                )
                Text(
                    "Select authorized role and enter mobile identifier.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(Modifier.height(32.dp))

                // Role Selection
                var selectedRole by remember { mutableStateOf("SURVEYOR") }
                Row(
                    modifier = Modifier.fillMaxWidth().height(50.dp).clip(SmileShapes.medium).background(NeutralGray100),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .clip(SmileShapes.medium)
                            .background(if (selectedRole == "SURVEYOR") SmileBlue else Color.Transparent)
                            .clickable { selectedRole = "SURVEYOR" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("FIELD SURVEYOR", color = if (selectedRole == "SURVEYOR") Color.White else TextSecondary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .clip(SmileShapes.medium)
                            .background(if (selectedRole == "IA") SmileBlue else Color.Transparent)
                            .clickable { selectedRole = "IA" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("AGENCY (IA)", color = if (selectedRole == "IA") Color.White else TextSecondary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = mobile,
                    onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) mobile = it },
                    label = { Text("Mobile ID Number", style = MaterialTheme.typography.labelLarge) },
                    leadingIcon = {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = SmileBlue)
                    },
                    prefix = { Text("+91 ", color = TextSecondary, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)) },
                    isError = mobileError != null,
                    supportingText = mobileError?.let { { Text(it, color = SmileError) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = SmileShapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SmileBlue,
                        unfocusedBorderColor = NeutralGray400,
                        focusedLabelColor = SmileBlue,
                        cursorColor = SmileBlue
                    ),
                    singleLine = true
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (validate()) {
                            isLoading = true
                            onOtpSent(mobile, selectedRole)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            "LOG IN AS ${if (selectedRole == "IA") "IA" else "SURVEYOR"}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Register as IA Button
                OutlinedButton(
                    onClick = onNavigateToIARegistration,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = SmileShapes.medium,
                    border = BorderStroke(1.5.dp, SmileBlue),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SmileBlue)
                ) {
                    Text(
                        "Register as IA (Implementing Agency)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SmileBlue
                    )
                }

                Spacer(Modifier.height(24.dp))

                // Security Disclaimer
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = SmileShapes.medium,
                    colors = CardDefaults.cardColors(SmileBlueMuted),
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("\uD83D\uDEE1\uFE0F", fontSize = 20.sp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Unauthorized access to this terminal is strictly prohibited. Activity is logged by MoSJE.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SmileBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(48.dp))

                Text(
                    text = "Ministry of Social Justice & Empowerment\nGovernment of India",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextHint,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
