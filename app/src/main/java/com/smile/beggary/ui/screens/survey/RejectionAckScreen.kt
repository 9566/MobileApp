package com.smile.beggary.ui.screens.survey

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RejectionAckScreen(
    surveyId: String,
    onBack: () -> Unit,
    onAcknowledge: () -> Unit = {},
    onResubmit: (String) -> Unit = {}
) {
    var isAcknowledged by remember { mutableStateOf(false) }
    var checkboxChecked by remember { mutableStateOf(false) }

    // Mock data — replace with ViewModel loading by surveyId
    val rejectionReason = "Incomplete photo evidence. The portrait photo is blurry and the location photo does not match the GPS coordinates. Please re-capture the photos at the correct survey location and resubmit."
    val surveyName = "Ravi Kumar"
    val surveyLocation = "Connaught Place, Delhi"
    val submittedDate = "07 Apr 2026"
    val reviewedBy = "Priya Verma (IA)"
    val reviewedDate = "08 Apr 2026"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Survey Rejected", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("ID: $surveyId", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SmileError,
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
            Spacer(Modifier.height(16.dp))

            // Rejection Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(containerColor = SmileErrorLight),
                border = BorderStroke(1.dp, SmileError.copy(0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(SmileError.copy(0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Cancel, null, tint = SmileError, modifier = Modifier.size(36.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Survey Rejected",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = SmileError
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Your submission requires corrections",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Rejection Details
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
                        Icon(Icons.Default.Info, null, tint = SmileBlue, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Rejection Details",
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
                    RejectionDetailRow("Survey Name", surveyName)
                    RejectionDetailRow("Location", surveyLocation)
                    RejectionDetailRow("Submitted Date", submittedDate)
                    RejectionDetailRow("Reviewed By", reviewedBy)
                    RejectionDetailRow("Reviewed Date", reviewedDate)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Rejection Reason Card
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
                        Icon(Icons.Default.ErrorOutline, null, tint = SmileError, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Reason for Rejection",
                            style = MaterialTheme.typography.titleLarge,
                            color = SmileError,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        thickness = 0.5.dp,
                        color = NeutralGray100
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SmileShapes.small)
                            .background(SmileErrorLight)
                            .border(1.dp, SmileError.copy(0.2f), SmileShapes.small)
                            .padding(16.dp)
                    ) {
                        Text(
                            rejectionReason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Acknowledgement Checkbox
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(containerColor = SmileWarningLight),
                border = BorderStroke(1.dp, SmileWarning.copy(0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { checkboxChecked = !checkboxChecked }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checkboxChecked,
                        onCheckedChange = { checkboxChecked = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = SmileBlue,
                            uncheckedColor = SmileWarning
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "I have read and understood the rejection reason",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Action Buttons
            if (!isAcknowledged) {
                Button(
                    onClick = {
                        isAcknowledged = true
                        onAcknowledge()
                    },
                    enabled = checkboxChecked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(56.dp),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue)
                ) {
                    Icon(Icons.Default.Done, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("ACKNOWLEDGE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { onResubmit(surveyId) },
                    enabled = checkboxChecked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(56.dp),
                    shape = SmileShapes.medium,
                    border = BorderStroke(1.5.dp, if (checkboxChecked) SmileAccent else NeutralGray400)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        null,
                        tint = if (checkboxChecked) SmileAccent else NeutralGray400,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "EDIT & RESUBMIT",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (checkboxChecked) SmileAccent else NeutralGray400
                    )
                }
            } else {
                // Acknowledged State
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = SmileShapes.medium,
                    colors = CardDefaults.cardColors(containerColor = SmileSuccessLight),
                    border = BorderStroke(1.dp, SmileSuccess.copy(0.3f))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = SmileSuccess, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "Rejection Acknowledged",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SmileSuccess
                            )
                            Text(
                                "You may edit and resubmit this survey from your dashboard.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun RejectionDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = SmileBlue,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1.5f),
            textAlign = TextAlign.End
        )
    }
}
