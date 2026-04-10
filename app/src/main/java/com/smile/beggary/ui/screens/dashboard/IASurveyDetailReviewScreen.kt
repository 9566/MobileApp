package com.smile.beggary.ui.screens.dashboard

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IASurveyDetailReviewScreen(
    surveyId: String,
    onBack: () -> Unit,
    onActionComplete: () -> Unit = {}
) {
    var showApproveDialog by remember { mutableStateOf(false) }
    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectionReason by remember { mutableStateOf("") }
    var isActionTaken by remember { mutableStateOf(false) }
    var actionStatus by remember { mutableStateOf("") } // APPROVED or REJECTED

    // Mock survey data — replace with ViewModel loading by surveyId
    val surveyStatus = "SYNCED" // pending review

    // Approve Confirmation Dialog
    if (showApproveDialog) {
        AlertDialog(
            onDismissRequest = { showApproveDialog = false },
            icon = { Icon(Icons.Default.CheckCircle, null, tint = SmileSuccess, modifier = Modifier.size(40.dp)) },
            title = {
                Text("Approve Survey", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = SmileSuccess)
            },
            text = {
                Text(
                    "Are you sure you want to approve this survey submission? This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showApproveDialog = false
                        isActionTaken = true
                        actionStatus = "APPROVED"
                    },
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileSuccess)
                ) {
                    Text("Confirm Approval", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showApproveDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            shape = SmileShapes.large,
            containerColor = Color.White
        )
    }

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
                        showRejectDialog = false
                        isActionTaken = true
                        actionStatus = "REJECTED"
                        rejectionReason = ""
                    },
                    enabled = rejectionReason.isNotBlank(),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileError)
                ) {
                    Text("Confirm Rejection", color = Color.White, fontWeight = FontWeight.Bold)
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
                        Text("Survey Review", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("ID: $surveyId", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f))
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
        bottomBar = {
            // Action bar — only if no action has been taken yet
            if (!isActionTaken) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = SmileCardLight
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { showRejectDialog = true },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = SmileShapes.medium,
                            colors = ButtonDefaults.buttonColors(containerColor = SmileError)
                        ) {
                            Icon(Icons.Default.Cancel, null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("REJECT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showApproveDialog = true },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = SmileShapes.medium,
                            colors = ButtonDefaults.buttonColors(containerColor = SmileSuccess)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("APPROVE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        containerColor = SmileSurface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Action Taken Banner
            if (isActionTaken) {
                val (bannerColor, bannerBg, bannerIcon, bannerText) = if (actionStatus == "APPROVED") {
                    listOf(SmileSuccess, SmileSuccessLight, Icons.Default.CheckCircle, "Survey Approved Successfully")
                } else {
                    listOf(SmileError, SmileErrorLight, Icons.Default.Cancel, "Survey Rejected")
                }

                @Suppress("UNCHECKED_CAST")
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = SmileShapes.medium,
                    colors = CardDefaults.cardColors(containerColor = bannerBg as Color),
                    border = BorderStroke(1.dp, (bannerColor as Color).copy(0.3f))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(bannerIcon as ImageVector, null, tint = bannerColor, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            bannerText as String,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = bannerColor
                        )
                    }
                }
            }

            // Survey Metadata Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(containerColor = SmileBlueMuted),
                border = BorderStroke(1.dp, SmileBlue.copy(0.15f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SmileBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("RK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Ravi Kumar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Surveyor: Amit Singh", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Submitted: 07 Apr 2026", style = MaterialTheme.typography.bodySmall, color = TextHint)
                    }
                }
            }

            // Section: Primary Identity
            DetailReviewSection(title = "Primary Identity", icon = Icons.Default.Person) {
                DetailRow("Full Name", "Ravi Kumar")
                DetailRow("Age", "42 Years")
                DetailRow("Gender", "Male")
                DetailRow("Marital Status", "Married")
                DetailRow("Father's Name", "Shyam Kumar")
                DetailRow("Mother's Name", "Kamla Devi")
                DetailRow("Aadhaar", "**** **** 5678")
                DetailRow("Phone", "+91 87654 32100")
            }

            // Section: Location & Survey Details
            DetailReviewSection(title = "Location & Survey Details", icon = Icons.Default.LocationOn) {
                DetailRow("Survey Location", "Connaught Place, Delhi")
                DetailRow("Time of Survey", "Afternoon")
                DetailRow("Place Description", "Near metro station entrance")
                DetailRow("Current Address", "Footpath near Rajiv Chowk, New Delhi")
                DetailRow("State", "Delhi")
                DetailRow("District", "New Delhi")
                DetailRow("Latitude", "28.632735")
                DetailRow("Longitude", "77.219696")
            }

            // Section: Beggary Circumstances
            DetailReviewSection(title = "Beggary Circumstances", icon = Icons.Default.Inventory) {
                DetailRow("Years in Beggary", "8 Years")
                DetailRow("Daily Hours", "10 Hours")
                DetailRow("Daily Earnings", "\u20B9 250")
                DetailRow("Solicitation Method", "Door-to-door, Public places")
                DetailRow("Beggary Factors", "Poverty, Disability, Migration")
                DetailRow("Expenditure Purpose", "Food, Alcohol")
                DetailRow("Average Expenditure", "\u20B9 180")
            }

            // Section: Health & Disability
            DetailReviewSection(title = "Health & Disability", icon = Icons.Default.HealthAndSafety) {
                DetailRow("Has Disability", "Yes")
                DetailRow("Disability Type", "Physical (Locomotor)")
            }

            // Section: Financial Information
            DetailReviewSection(title = "Financial Information", icon = Icons.Default.AccountBalance) {
                DetailRow("Has Bank Account", "Yes")
                DetailRow("Bank Name", "State Bank of India")
                DetailRow("Account No.", "****4321")
                DetailRow("IFSC Code", "SBIN0001234")
                DetailRow("Social Category", "SC")
                DetailRow("Religion", "Hindu")
            }

            // Section: Rehabilitation & Aspirations
            DetailReviewSection(title = "Rehabilitation & Aspirations", icon = Icons.Default.Psychology) {
                DetailRow("Accessed Rehab", "Yes")
                DetailRow("Rehab Support", "Shelter Home, Medical Aid")
                DetailRow("Wants to Leave Begging", "Yes")
                DetailRow("Livelihood Needed", "Vocational Training, Self-employment")
                DetailRow("Skill Preferences", "Tailoring, Handicraft")
            }

            // Section: Social Entitlements
            DetailReviewSection(title = "Social Entitlements", icon = Icons.Default.Shield) {
                DetailRow("Housing Status", "Homeless")
                DetailRow("Entitlements", "BPL Card, Ration Card")
                DetailRow("Counselled/Custody", "No")
            }

            // Section: Household Structure
            DetailReviewSection(title = "Household Structure", icon = Icons.Default.Groups) {
                DetailRow("Family Members", "3 Members")
                DetailRow("Listed Names", "Sita Devi (Wife), Raju (Son), Meena (Daughter)")
            }

            // Section: Verification Media
            DetailReviewSection(title = "Verification Media", icon = Icons.Default.Verified) {
                DetailRow("Portrait Photo", "Captured")
                DetailRow("Location Photo", "Captured")
                DetailRow("ID Document", "Front & Back Captured")
                DetailRow("Audio Consent", "Recorded (28 sec)")
                DetailRow("Signature", "Captured")
                DetailRow("GPS Geotagging", "Geotagged Successfully")
            }

            Spacer(Modifier.height(if (isActionTaken) 32.dp else 16.dp))
        }
    }
}

@Composable
private fun DetailReviewSection(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = SmileShapes.medium,
        colors = CardDefaults.cardColors(containerColor = SmileCardLight),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = SmileBlue, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(Modifier.padding(vertical = 12.dp), thickness = 0.5.dp, color = NeutralGray100)
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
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
