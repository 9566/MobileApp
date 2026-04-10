package com.smile.beggary.ui.screens.notifications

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*

data class NotificationItem(
    val id: Long,
    val title: String,
    val message: String,
    val type: String, // IA_REG_STATUS, SURVEY_APPROVAL, SURVEYOR_ASSIGNMENT, SUBMISSION_UPDATE, SURVEY_REJECTED
    val referenceId: String = "",
    val isRead: Boolean = false,
    val timestamp: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    role: String = "IA", // "IA" or "SURVEYOR"
    onNavigateToRegStatus: () -> Unit = {},
    onNavigateToSurveyReview: (String) -> Unit = {},
    onNavigateToAssignmentDetail: (String) -> Unit = {},
    onNavigateToRejectionAck: (String) -> Unit = {}
) {
    // IA notification types: IA_REG_STATUS, SURVEY_APPROVAL, SUBMISSION_UPDATE
    // Surveyor notification types: SURVEYOR_ASSIGNMENT, SURVEY_REJECTED

    val allNotifications = remember {
        mutableStateListOf(
            // IA Notifications
            NotificationItem(
                id = 1,
                title = "Registration Approved",
                message = "Your IA registration has been approved by the District Officer. You can now log in and start operations.",
                type = "IA_REG_STATUS",
                referenceId = "REG-001",
                isRead = false,
                timestamp = "2 hours ago"
            ),
            NotificationItem(
                id = 2,
                title = "Survey Approved by DO",
                message = "Your survey 'Delhi Street Survey' has been approved by the District Officer. It is now visible in the survey list.",
                type = "SURVEY_APPROVAL",
                referenceId = "SUR-001",
                isRead = false,
                timestamp = "5 hours ago"
            ),
            NotificationItem(
                id = 4,
                title = "Survey Submission Received",
                message = "Surveyor Amit Kumar has submitted a survey for 'Chennai Market Survey'. Please review and approve.",
                type = "SUBMISSION_UPDATE",
                referenceId = "SUR-003",
                isRead = true,
                timestamp = "2 days ago"
            ),
            NotificationItem(
                id = 6,
                title = "Registration Under Review",
                message = "Your IA registration is currently being reviewed by the District Officer. You will be notified once a decision is made.",
                type = "IA_REG_STATUS",
                referenceId = "REG-002",
                isRead = true,
                timestamp = "5 days ago"
            ),
            NotificationItem(
                id = 7,
                title = "Survey Rejected by DO",
                message = "Your survey 'Hyderabad Temple Survey' has been rejected by the District Officer. Reason: Incorrect location details.",
                type = "SURVEY_APPROVAL",
                referenceId = "SUR-005",
                isRead = true,
                timestamp = "1 week ago"
            ),
            // Surveyor Notifications
            NotificationItem(
                id = 3,
                title = "New Survey Assignment",
                message = "You have been assigned to 'Mumbai Railway Survey'. Please review the details and begin the survey.",
                type = "SURVEYOR_ASSIGNMENT",
                referenceId = "ASG-001",
                isRead = true,
                timestamp = "1 day ago"
            ),
            NotificationItem(
                id = 5,
                title = "Survey Rejected",
                message = "Your survey submission for 'Kolkata Bridge Survey' has been rejected. Reason: Incomplete photo evidence. Please acknowledge and resubmit.",
                type = "SURVEY_REJECTED",
                referenceId = "SUR-004",
                isRead = false,
                timestamp = "3 days ago"
            ),
            NotificationItem(
                id = 8,
                title = "New Survey Assignment",
                message = "You have been assigned to 'Delhi Street Survey - Connaught Place'. Check assignment details.",
                type = "SURVEYOR_ASSIGNMENT",
                referenceId = "ASG-002",
                isRead = false,
                timestamp = "4 hours ago"
            ),
            NotificationItem(
                id = 9,
                title = "Survey Approved",
                message = "Your survey submission for 'Chennai Market Survey' has been approved by the IA.",
                type = "SURVEY_APPROVED_BY_IA",
                referenceId = "SUR-006",
                isRead = true,
                timestamp = "3 days ago"
            )
        )
    }

    val iaTypes = setOf("IA_REG_STATUS", "SURVEY_APPROVAL", "SUBMISSION_UPDATE")
    val surveyorTypes = setOf("SURVEYOR_ASSIGNMENT", "SURVEY_REJECTED", "SURVEY_APPROVED_BY_IA")

    val notifications = allNotifications.filter {
        if (role == "IA") it.type in iaTypes else it.type in surveyorTypes
    }

    val unreadCount = notifications.count { !it.isRead }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Notifications", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        if (unreadCount > 0) {
                            Text(
                                "$unreadCount unread",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(0.8f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                actions = {
                    if (unreadCount > 0) {
                        TextButton(onClick = {
                            val targetTypes = if (role == "IA") iaTypes else surveyorTypes
                            allNotifications.replaceAll {
                                if (it.type in targetTypes) it.copy(isRead = true) else it
                            }
                        }) {
                            Text("Mark All Read", color = Color.White.copy(0.9f), style = MaterialTheme.typography.labelMedium)
                        }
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
        if (notifications.isEmpty()) {
            // Empty State
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(SmileBlueMuted),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.NotificationsNone,
                            contentDescription = null,
                            tint = SmileBlue,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "No Notifications",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "You're all caught up! New notifications will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(notifications, key = { it.id }) { notification ->
                    NotificationCard(
                        notification = notification,
                        onClick = {
                            // Mark as read
                            val index = allNotifications.indexOfFirst { it.id == notification.id }
                            if (index >= 0) {
                                allNotifications[index] = notification.copy(isRead = true)
                            }
                            // Navigate based on type
                            when (notification.type) {
                                "IA_REG_STATUS" -> onNavigateToRegStatus()
                                "SURVEY_APPROVAL" -> onNavigateToSurveyReview(notification.referenceId)
                                "SURVEYOR_ASSIGNMENT" -> onNavigateToAssignmentDetail(notification.referenceId)
                                "SURVEY_REJECTED" -> onNavigateToRejectionAck(notification.referenceId)
                                "SUBMISSION_UPDATE" -> onNavigateToSurveyReview(notification.referenceId)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    notification: NotificationItem,
    onClick: () -> Unit
) {
    val (icon, iconColor, iconBg) = when (notification.type) {
        "IA_REG_STATUS" -> Triple(Icons.Default.HowToReg, SmileInfo, SmileInfoLight)
        "SURVEY_APPROVAL" -> Triple(Icons.Default.TaskAlt, SmileSuccess, SmileSuccessLight)
        "SURVEYOR_ASSIGNMENT" -> Triple(Icons.Default.PersonPin, SmileAccent, SmileAccentLight)
        "SURVEY_REJECTED" -> Triple(Icons.Default.Cancel, SmileError, SmileErrorLight)
        "SUBMISSION_UPDATE" -> Triple(Icons.Default.CloudDone, SmileBlue, SmileBlueMuted)
        else -> Triple(Icons.Default.Notifications, SmileBlue, SmileBlueMuted)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = SmileShapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (!notification.isRead) Color.White else NeutralGray50
        ),
        elevation = CardDefaults.cardElevation(if (!notification.isRead) 2.dp else 0.dp),
        border = if (!notification.isRead) BorderStroke(1.dp, SmileBlue.copy(0.15f)) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(22.dp))
            }

            Spacer(Modifier.width(14.dp))

            // Content
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        notification.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (!notification.isRead) FontWeight.Bold else FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!notification.isRead) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SmileAccent)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    notification.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    notification.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextHint
                )
            }
        }
    }
}
