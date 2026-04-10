package com.smile.beggary.ui.screens.dashboard

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*

data class SurveySubmissionItem(
    val id: String,
    val respondentName: String,
    val surveyorName: String,
    val surveyLocation: String,
    val submittedDate: String,
    val status: String // SYNCED (pending review), APPROVED, REJECTED
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IASurveyReviewListScreen(
    onBack: () -> Unit,
    onNavigateToDetail: (String) -> Unit = {},
    initialFilter: String = "ALL"
) {
    var selectedFilter by remember { mutableStateOf(initialFilter) }
    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectTargetId by remember { mutableStateOf("") }
    var rejectionReason by remember { mutableStateOf("") }

    // Mock submission data
    val allSubmissions = remember {
        mutableStateListOf(
            SurveySubmissionItem("SUR-001", "Ravi Kumar", "Amit Singh", "Connaught Place, Delhi", "07 Apr 2026", "SYNCED"),
            SurveySubmissionItem("SUR-002", "Sita Devi", "Amit Singh", "Chandni Chowk, Delhi", "06 Apr 2026", "SYNCED"),
            SurveySubmissionItem("SUR-003", "Mohammed Ali", "Priya Sharma", "Gateway of India, Mumbai", "05 Apr 2026", "SYNCED"),
            SurveySubmissionItem("SUR-004", "Lakshmi Bai", "Rahul Verma", "Marina Beach, Chennai", "04 Apr 2026", "APPROVED"),
            SurveySubmissionItem("SUR-005", "Suresh Yadav", "Priya Sharma", "Howrah Bridge, Kolkata", "03 Apr 2026", "APPROVED"),
            SurveySubmissionItem("SUR-006", "Anita Kumari", "Amit Singh", "Charminar, Hyderabad", "02 Apr 2026", "REJECTED"),
            SurveySubmissionItem("SUR-007", "Ganesh Patel", "Rahul Verma", "Hawa Mahal, Jaipur", "01 Apr 2026", "APPROVED"),
        )
    }

    val filteredSubmissions = when (selectedFilter) {
        "PENDING" -> allSubmissions.filter { it.status == "SYNCED" }
        "APPROVED" -> allSubmissions.filter { it.status == "APPROVED" }
        "REJECTED" -> allSubmissions.filter { it.status == "REJECTED" }
        else -> allSubmissions.toList()
    }

    val pendingCount = allSubmissions.count { it.status == "SYNCED" }
    val approvedCount = allSubmissions.count { it.status == "APPROVED" }
    val rejectedCount = allSubmissions.count { it.status == "REJECTED" }

    // Rejection Reason Dialog
    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = {
                showRejectDialog = false
                rejectionReason = ""
            },
            icon = { Icon(Icons.Default.Cancel, null, tint = SmileError, modifier = Modifier.size(40.dp)) },
            title = {
                Text("Reject Survey", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = SmileError)
            },
            text = {
                Column {
                    Text(
                        "Please provide a reason for rejection. This will be visible to the surveyor.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = rejectionReason,
                        onValueChange = { rejectionReason = it },
                        label = { Text("Rejection Reason*") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        shape = SmileShapes.small,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SmileError,
                            unfocusedBorderColor = NeutralGray400,
                            focusedLabelColor = SmileError,
                            cursorColor = SmileError
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val index = allSubmissions.indexOfFirst { it.id == rejectTargetId }
                        if (index >= 0) {
                            allSubmissions[index] = allSubmissions[index].copy(status = "REJECTED")
                        }
                        showRejectDialog = false
                        rejectionReason = ""
                    },
                    enabled = rejectionReason.isNotBlank(),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileError)
                ) {
                    Text("Confirm Rejection", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRejectDialog = false
                    rejectionReason = ""
                }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            shape = SmileShapes.large,
            containerColor = Color.White
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Survey Submissions", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("Review & Approve", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f))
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
        ) {
            // Summary Stats
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    Triple("PENDING", pendingCount.toString().padStart(2, '0'), SmileWarning),
                    Triple("APPROVED", approvedCount.toString().padStart(2, '0'), SmileSuccess),
                    Triple("REJECTED", rejectedCount.toString().padStart(2, '0'), SmileError),
                ).forEach { (label, count, color) ->
                    Card(
                        modifier = Modifier.weight(1f).height(75.dp),
                        shape = SmileShapes.medium,
                        colors = CardDefaults.cardColors(containerColor = SmileCardLight),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(count, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = color)
                            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                        }
                    }
                }
            }

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to "All (${allSubmissions.size})",
                    "PENDING" to "Pending ($pendingCount)",
                    "APPROVED" to "Approved ($approvedCount)",
                    "REJECTED" to "Rejected ($rejectedCount)"
                ).forEach { (filter, label) ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selectedFilter == filter) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SmileBlue,
                            selectedLabelColor = Color.White,
                            containerColor = SmileCardLight,
                            labelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedFilter == filter,
                            borderColor = NeutralGray200,
                            borderWidth = 1.dp
                        ),
                        shape = SmileShapes.medium
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Submissions List
            if (filteredSubmissions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(SmileBlueMuted),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Inbox, null, tint = SmileBlue, modifier = Modifier.size(36.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("No Submissions", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("No survey submissions found for this filter.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    items(filteredSubmissions, key = { it.id }) { submission ->
                        SubmissionReviewCard(
                            submission = submission,
                            onViewDetail = { onNavigateToDetail(submission.id) },
                            onApprove = {
                                val index = allSubmissions.indexOfFirst { it.id == submission.id }
                                if (index >= 0) {
                                    allSubmissions[index] = allSubmissions[index].copy(status = "APPROVED")
                                }
                            },
                            onReject = {
                                rejectTargetId = submission.id
                                showRejectDialog = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubmissionReviewCard(
    submission: SurveySubmissionItem,
    onViewDetail: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val (statusColor, statusBg) = when (submission.status) {
        "APPROVED" -> SmileSuccess to SmileSuccessLight
        "REJECTED" -> SmileError to SmileErrorLight
        else -> SmileWarning to SmileWarningLight
    }
    val statusLabel = when (submission.status) {
        "SYNCED" -> "PENDING REVIEW"
        else -> submission.status
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onViewDetail),
        shape = SmileShapes.medium,
        colors = CardDefaults.cardColors(containerColor = SmileCardLight),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SmileInfoLight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        submission.respondentName.first().toString(),
                        fontWeight = FontWeight.Bold,
                        color = SmileBlue,
                        fontSize = 18.sp
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        submission.respondentName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        "By ${submission.surveyorName} \u00B7 ${submission.submittedDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        submission.surveyLocation,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextHint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(statusBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Action Buttons — only for pending review
            if (submission.status == "SYNCED") {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(thickness = 0.5.dp, color = NeutralGray100)
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // View Detail
                    OutlinedButton(
                        onClick = onViewDetail,
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = SmileShapes.small,
                        border = BorderStroke(1.dp, SmileBlue),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.Visibility, null, tint = SmileBlue, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Review", style = MaterialTheme.typography.labelMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                    }

                    // Approve
                    Button(
                        onClick = onApprove,
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = SmileShapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = SmileSuccess),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Approve", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }

                    // Reject
                    Button(
                        onClick = onReject,
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = SmileShapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = SmileError),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.Cancel, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reject", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
