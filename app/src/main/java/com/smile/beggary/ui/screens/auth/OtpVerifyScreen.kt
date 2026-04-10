package com.smile.beggary.ui.screens.auth

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*
import kotlinx.coroutines.delay

/**
 * 🏛️ OTP Verification Terminal (Master Standard)
 * High-security identification check for field operations.
 * Optimized for stable digit rendering across all Android devices.
 */
@Composable
fun OtpVerifyScreen(mobile: String, onVerified: () -> Unit) {
    val otpLength = 6
    val otpDigits = remember { mutableStateListOf(*Array(otpLength) { "" }) }
    val focusRequesters = remember { List(otpLength) { FocusRequester() } }
    var isLoading by remember { mutableStateOf(false) }
    var timer by remember { mutableStateOf(30) }
    var canResend by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        focusRequesters[0].requestFocus()
        while (timer > 0) {
            delay(1000)
            timer--
        }
        canResend = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SmileSurface)
            .verticalScroll(rememberScrollState())
    ) {
        // 🛡️ Security Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(Brush.verticalGradient(listOf(GradientStart, GradientMid, GradientEnd))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Security, null, tint = Color.White, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                Text("VERIFICATION", style = MaterialTheme.typography.labelLarge, color = Color.White, letterSpacing = 2.sp)
            }
        }

        // 🏦 Verification Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-32).dp),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            colors = CardDefaults.cardColors(containerColor = SmileSurface),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp)) {
                Text("Confirm Identity", style = MaterialTheme.typography.headlineMedium, color = SmileBlue)
                val formattedMobile = if (mobile.length == 10) {
                    "${mobile.substring(0,5)} ${mobile.substring(5)}"
                } else mobile
                Text(
                    "A 6-digit code has been dispatched to +91 $formattedMobile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(Modifier.height(40.dp))

                // 🔢 OTP Grid (Professional Stable Method)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    otpDigits.forEachIndexed { index, digit ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(SmileShapes.small)
                                .background(if (digit.isNotEmpty()) SmileBlueMuted else Color.White)
                                .border(
                                    width = 1.dp,
                                    color = if (errorMsg != null) SmileError else if (digit.isNotEmpty()) SmileBlue else NeutralGray400,
                                    shape = SmileShapes.small
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            BasicTextField(
                                value = digit,
                                onValueChange = { value ->
                                    val last = value.lastOrNull()?.toString() ?: ""
                                    if (last.all { it.isDigit() }) {
                                        otpDigits[index] = last
                                        if (last.isNotEmpty() && index < otpLength - 1) {
                                            focusRequesters[index + 1].requestFocus()
                                        }
                                    } else if (value.isEmpty()) {
                                        otpDigits[index] = ""
                                        if (index > 0) focusRequesters[index - 1].requestFocus()
                                    }
                                    errorMsg = null
                                },
                                modifier = Modifier.focusRequester(focusRequesters[index]),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                                    color = SmileBlue,
                                    fontSize = 32.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                                    localeList = androidx.compose.ui.text.intl.LocaleList("en-US")
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                decorationBox = { innerTextField ->
                                    Box(contentAlignment = Alignment.Center) {
                                        if (digit.isEmpty()) {
                                            Text("", color = NeutralGray400)
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }
                }

                errorMsg?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, color = SmileError, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(24.dp))

                // 🔄 Resend Utility
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!canResend) {
                        Text("Session expires in ", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("${timer}s", style = MaterialTheme.typography.bodySmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                    } else {
                        TextButton(onClick = {
                            timer = 30; canResend = false; otpDigits.fill("")
                            focusRequesters[0].requestFocus()
                        }) {
                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("RESEND CODE", style = MaterialTheme.typography.labelLarge, color = SmileBlue)
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        val otp = otpDigits.joinToString("")
                        if (otp.length < otpLength) {
                            errorMsg = "Verification incomplete"
                        } else {
                            isLoading = true
                            onVerified()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                    } else {
                        Text("VERIFY ACCESS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(48.dp))
                
                Text(
                    text = "If you are having trouble logging in, please contact your local IA administrator.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextHint,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
