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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentDetailScreen(
    assignmentId: String,
    onBack: () -> Unit,
    onStartSurvey: () -> Unit = {}
) {
    // Mock assignment data — replace with ViewModel loading by assignmentId
    val surveyName = "Delhi Street Survey - Connaught Place"
    val surveyId = "SMILE-SUR-20260405-A3X8KP"
    val createdBy = "Priya Verma (IA)"
    val state = "Delhi"
    val district = "New Delhi"
    val location = "Connaught Place, Near Metro Station"
    val address = "Outer Circle, Connaught Place, New Delhi - 110001"
    val instructions = "1. Survey the area around the Rajiv Chowk metro station exits.\n2. Focus on individuals near the food court and underpass.\n3. Capture GPS coordinates for each respondent.\n4. Ensure portrait photos are clear and well-lit.\n5. Record audio consent before starting the questionnaire.\n6. Complete all mandatory fields before submission."
    val assignedDate = "05 Apr 2026"
    val deadline = "15 Apr 2026"
    val daysRemaining = 6
    val assignmentStatus = "ASSIGNED" // ASSIGNED, IN_PROGRESS, COMPLETED

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Assignment Details", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("ID: $assignmentId", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f))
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
            if (assignmentStatus != "COMPLETED") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = SmileCardLight
                ) {
                    Button(
                        onClick = onStartSurvey,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(56.dp),
                        shape = SmileShapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = SmileAccent)
                    ) {
                        Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            if (assignmentStatus == "IN_PROGRESS") "CONTINUE SURVEY" else "START SURVEY",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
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
            // Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(SmileShapes.large)
                    .background(Brush.horizontalGradient(listOf(GradientStart, GradientMid, GradientEnd)))
                    .padding(24.dp)
            ) {
                Column {
                    Text(
                        "SURVEY ASSIGNMENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(0.8f),
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        surveyName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, null, tint = Color.White.copy(0.8f), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Assigned: $assignedDate",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(0.8f)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    val statusBg = when (assignmentStatus) {
                        "IN_PROGRESS" -> SmileAccent
                        "COMPLETED" -> SmileSuccess
                        else -> Color.White.copy(0.2f)
                    }
                    val statusText = when (assignmentStatus) {
                        "IN_PROGRESS" -> "In Progress"
                        "COMPLETED" -> "Completed"
                        else -> "Assigned"
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(statusBg)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            statusText,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Deadline Warning Card
            val (deadlineColor, deadlineBg, deadlineBorder) = when {
                daysRemaining <= 0 -> Triple(SmileError, SmileErrorLight, SmileError.copy(0.3f))
                daysRemaining <= 3 -> Triple(SmileWarning, SmileWarningLight, SmileWarning.copy(0.3f))
                else -> Triple(SmileSuccess, SmileSuccessLight, SmileSuccess.copy(0.3f))
            }
            val deadlineText = when {
                daysRemaining < 0 -> "Overdue by ${-daysRemaining} day(s)"
                daysRemaining == 0 -> "Due Today"
                else -> "Due in $daysRemaining day(s)"
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(containerColor = deadlineBg),
                border = BorderStroke(1.dp, deadlineBorder)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (daysRemaining <= 0) Icons.Default.Warning else Icons.Default.Schedule,
                        null,
                        tint = deadlineColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            deadlineText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = deadlineColor
                        )
                        Text(
                            "Deadline: $deadline",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Survey Information Section
            AssignmentSection(title = "Survey Information", icon = Icons.Default.Description) {
                AssignmentDetailRow("Survey Name", surveyName)
                AssignmentDetailRow("Survey ID", surveyId)
                AssignmentDetailRow("Created By", createdBy)
            }

            // Location Section
            AssignmentSection(title = "Location", icon = Icons.Default.LocationOn) {
                AssignmentDetailRow("State", state)
                AssignmentDetailRow("District", district)
                AssignmentDetailRow("Location", location)
                AssignmentDetailRow("Address", address)
            }

            // Instructions Section
            AssignmentSection(title = "Instructions", icon = Icons.Default.ListAlt) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(SmileShapes.small)
                        .background(SmileBlueMuted)
                        .border(1.dp, SmileBlue.copy(0.15f), SmileShapes.small)
                        .padding(16.dp)
                ) {
                    Text(
                        instructions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            // Timeline Section
            AssignmentSection(title = "Timeline", icon = Icons.Default.Timeline) {
                AssignmentDetailRow("Assigned Date", assignedDate)
                AssignmentDetailRow("Deadline", deadline)
                AssignmentDetailRow("Days Remaining", deadlineText)
                AssignmentDetailRow("Status", assignmentStatus.replace("_", " "))
            }

            // Info Note
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(SmileBlueMuted)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = SmileBlue, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Ensure you are physically present at the survey location before starting. GPS coordinates will be captured automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SmileBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AssignmentSection(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = SmileShapes.medium,
        colors = CardDefaults.cardColors(containerColor = SmileCardLight),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = SmileBlue, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 0.5.dp,
                color = NeutralGray100
            )
            content()
        }
    }
}

@Composable
private fun AssignmentDetailRow(label: String, value: String) {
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
