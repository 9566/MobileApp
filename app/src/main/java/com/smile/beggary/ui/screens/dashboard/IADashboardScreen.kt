package com.smile.beggary.ui.screens.dashboard

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.components.SmileTopBar
import com.smile.beggary.ui.theme.*

data class IAStatCard(val title: String, val count: String, val icon: ImageVector, val color: Color, val bg: Color)

data class SurveyTableRow(
    val sNo: Int,
    val surveyName: String,
    val startDate: String,
    val endDate: String,
    val remark: String,
    val mapped: Int,
    val status: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IADashboardScreen(
    onNavigateToProfile: () -> Unit,
    onNavigateToAddSurveyor: () -> Unit = {},
    onNavigateToAddSurvey: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToSubmissions: (String) -> Unit = {} // filter: ALL, PENDING, APPROVED, REJECTED
) {
    val stats = listOf(
        IAStatCard("Total Surveys", "1,284", Icons.AutoMirrored.Filled.Assignment, SmileBlue, SmileInfoLight),
        IAStatCard("Pending Review", "47", Icons.Default.HourglassEmpty, StatusPending, SmileWarningLight),
        IAStatCard("Approved", "1,190", Icons.Default.CheckCircle, SmileSuccess, SmileSuccessLight),
        IAStatCard("Rejected", "47", Icons.Default.Cancel, SmileError, SmileErrorLight),
    )

    val surveyTableData = listOf(
        SurveyTableRow(1, "Delhi Street Survey", "01/03/2026", "31/03/2026", "In Progress", 3, "Active"),
        SurveyTableRow(2, "Mumbai Railway Survey", "10/03/2026", "10/04/2026", "Scheduled", 2, "Active"),
        SurveyTableRow(3, "Chennai Market Survey", "15/02/2026", "15/03/2026", "Completed", 4, "Completed"),
        SurveyTableRow(4, "Kolkata Bridge Survey", "20/03/2026", "20/04/2026", "Pending Start", 0, "Pending"),
        SurveyTableRow(5, "Hyderabad Temple Survey", "05/03/2026", "05/04/2026", "In Progress", 2, "Active"),
    )

    Scaffold(
        topBar = {
            SmileTopBar(
                title = "IA Dashboard",
                subtitle = "Implementing Agency",
                showNotifications = true,
                notificationCount = 3,
                onNotifications = onNavigateToNotifications,
                showProfile = true,
                onProfile = onNavigateToProfile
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
            // Stats Grid
            Spacer(Modifier.height(16.dp))
            Text(
                "Overview",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(stat = stats[0], modifier = Modifier.weight(1f), onClick = { onNavigateToSubmissions("ALL") })
                StatCard(stat = stats[1], modifier = Modifier.weight(1f), onClick = { onNavigateToSubmissions("PENDING") })
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(stat = stats[2], modifier = Modifier.weight(1f), onClick = { onNavigateToSubmissions("APPROVED") })
                StatCard(stat = stats[3], modifier = Modifier.weight(1f), onClick = { onNavigateToSubmissions("REJECTED") })
            }

            Spacer(Modifier.height(20.dp))

            // Action Buttons: Add Surveyor, Add Survey & Review Submissions
            Text(
                "Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToAddSurveyor,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue)
                ) {
                    Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add Surveyor", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onNavigateToAddSurvey,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileAccent)
                ) {
                    Icon(Icons.Default.NoteAdd, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add Survey", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Review Submissions Button
            Button(
                onClick = { onNavigateToSubmissions("PENDING") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(52.dp),
                shape = SmileShapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = SmileWarning)
            ) {
                Icon(Icons.Default.RateReview, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Review Submissions (47 Pending)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(20.dp))

            // Survey Table
            Text(
                "Survey List",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(containerColor = SmileCardLight),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column {
                    // Table Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SmileBlue)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableHeaderCell("S.No", Modifier.width(40.dp))
                        TableHeaderCell("Survey Name", Modifier.weight(1.2f))
                        TableHeaderCell("Start Date", Modifier.weight(0.8f))
                        TableHeaderCell("End Date", Modifier.weight(0.8f))
                        TableHeaderCell("Remark", Modifier.weight(0.8f))
                        TableHeaderCell("Mapped", Modifier.width(55.dp))
                        TableHeaderCell("Action", Modifier.width(55.dp))
                    }

                    // Table Rows
                    surveyTableData.forEachIndexed { index, row ->
                        val bgColor = if (index % 2 == 0) Color.White else NeutralGray50
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bgColor)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TableCell(row.sNo.toString(), Modifier.width(40.dp))
                            TableCell(row.surveyName, Modifier.weight(1.2f))
                            TableCell(row.startDate, Modifier.weight(0.8f))
                            TableCell(row.endDate, Modifier.weight(0.8f))
                            TableCell(row.remark, Modifier.weight(0.8f))
                            TableCell(row.mapped.toString(), Modifier.width(55.dp))
                            Box(modifier = Modifier.width(55.dp), contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Visibility,
                                    contentDescription = "View",
                                    tint = SmileBlue,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clickable { }
                                )
                            }
                        }
                        if (index < surveyTableData.lastIndex) {
                            HorizontalDivider(thickness = 0.5.dp, color = NeutralGray200)
                        }
                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
fun TableHeaderCell(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(horizontal = 2.dp),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        fontSize = 11.sp
    )
}

@Composable
fun TableCell(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(horizontal = 2.dp),
        style = MaterialTheme.typography.bodySmall,
        color = TextPrimary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        fontSize = 11.sp
    )
}

@Composable
fun StatCard(stat: IAStatCard, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Card(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SmileCardLight),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(stat.bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(stat.icon, contentDescription = null, tint = stat.color, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(stat.count, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
            Text(stat.title, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        }
    }
}

@Composable
fun QuickActionBtn(label: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SmileCardLight),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(color.copy(0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun SubmissionRow(submission: RecentSubmission) {
    val (statusColor, statusBg) = when (submission.status) {
        "Approved" -> SmileSuccess to SmileSuccessLight
        "Rejected" -> SmileError to SmileErrorLight
        else -> StatusPending to SmileWarningLight
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SmileCardLight),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(SmileInfoLight),
                contentAlignment = Alignment.Center
            ) {
                Text(submission.name.first().toString(), fontWeight = FontWeight.Bold, color = SmileBlue, fontSize = 18.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(submission.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text("${submission.surveyor} · ${submission.date}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(statusBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(submission.status, style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

data class RecentSubmission(val name: String, val surveyor: String, val date: String, val status: String)
