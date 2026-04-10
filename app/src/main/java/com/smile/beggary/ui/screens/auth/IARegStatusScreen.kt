package com.smile.beggary.ui.screens.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IARegStatusScreen(
    onBack: () -> Unit,
    onProceedToLogin: () -> Unit = {},
    onReRegister: () -> Unit = {}
) {
    // Mock registration status — replace with ViewModel + backend integration
    var currentStatus by remember { mutableStateOf("AWAITING_APPROVAL") } // AWAITING_APPROVAL, APPROVED, REJECTED
    val registrationNumber = "SMILE-IA-2026-0042"
    val rejectionReason = "Incomplete documentation. Please provide a valid agency certificate and re-submit your registration."

    // Mock data for registration details
    val registrationDetails = listOf(
        "Institute Type" to "NGO",
        "Institution Name" to "Helping Hands Foundation",
        "Contact Person" to "Priya Verma",
        "State" to "Delhi",
        "District" to "New Delhi",
        "Mobile" to "+91 98765 43210",
        "Email" to "priya@helpinghands.org"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Registration Status", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("Implementing Agency", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SmileBlue,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = SmileSurface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(24.dp))

            // Status Icon & Title
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val (statusIcon, statusColor, statusBg) = when (currentStatus) {
                    "APPROVED" -> Triple(Icons.Default.CheckCircle, SmileSuccess, SmileSuccessLight)
                    "REJECTED" -> Triple(Icons.Default.Cancel, SmileError, SmileErrorLight)
                    else -> Triple(Icons.Default.HourglassEmpty, SmileWarning, SmileWarningLight)
                }

                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(statusBg)
                        .border(3.dp, statusColor.copy(0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(44.dp))
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = when (currentStatus) {
                        "APPROVED" -> "Registration Approved"
                        "REJECTED" -> "Registration Rejected"
                        else -> "Awaiting DO Approval"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = when (currentStatus) {
                        "APPROVED" -> SmileSuccess
                        "REJECTED" -> SmileError
                        else -> SmileWarning
                    },
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = when (currentStatus) {
                        "APPROVED" -> "Your registration has been verified and approved by the District Officer."
                        "REJECTED" -> "Your registration has been reviewed and rejected by the District Officer."
                        else -> "Your registration is currently under review by the District Officer. You will be notified once a decision is made."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            // Approved: Registration Number Card
            if (currentStatus == "APPROVED") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = SmileShapes.medium,
                    colors = CardDefaults.cardColors(containerColor = SmileSuccessLight),
                    border = BorderStroke(1.dp, SmileSuccess.copy(0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "REGISTRATION NUMBER",
                            style = MaterialTheme.typography.labelSmall,
                            color = SmileSuccess,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            registrationNumber,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SmileSuccess
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Use this number along with your mobile for login.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SmileSuccess,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Rejected: Reason Card
            if (currentStatus == "REJECTED") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = SmileShapes.medium,
                    colors = CardDefaults.cardColors(containerColor = SmileErrorLight),
                    border = BorderStroke(1.dp, SmileError.copy(0.3f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ErrorOutline, null, tint = SmileError, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Rejection Reason",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SmileError
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            rejectionReason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Registration Details Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(containerColor = SmileCardLight),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Description, null, tint = SmileBlue, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Registration Details",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        thickness = 0.5.dp,
                        color = NeutralGray100
                    )
                    registrationDetails.forEach { (label, value) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                value,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SmileBlue,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1.5f),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Action Buttons
            when (currentStatus) {
                "APPROVED" -> {
                    Button(
                        onClick = onProceedToLogin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(56.dp),
                        shape = SmileShapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = SmileSuccess)
                    ) {
                        Icon(Icons.Default.Login, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("PROCEED TO LOGIN", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
                "REJECTED" -> {
                    Button(
                        onClick = onReRegister,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(56.dp),
                        shape = SmileShapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = SmileAccent)
                    ) {
                        Icon(Icons.Default.Replay, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("RE-REGISTER", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
                else -> {
                    // Awaiting — Refresh button
                    OutlinedButton(
                        onClick = { /* Simulate status refresh */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(56.dp),
                        shape = SmileShapes.medium,
                        border = BorderStroke(1.5.dp, SmileBlue)
                    ) {
                        Icon(Icons.Default.Refresh, null, tint = SmileBlue, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("REFRESH STATUS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SmileBlue)
                    }

                    Spacer(Modifier.height(12.dp))

                    // Info Note
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = SmileShapes.medium,
                        colors = CardDefaults.cardColors(SmileBlueMuted)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, null, tint = SmileBlue, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "The District Officer typically reviews registrations within 2-3 business days. You will receive a notification once a decision is made.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SmileBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}
