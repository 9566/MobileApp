package com.smile.beggary.ui.screens.dashboard

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.smile.beggary.ui.theme.*
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyorDashboardScreen(
    onStartNewSurvey: () -> Unit,
    onResumeSurvey: (Long) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToRejectionAck: (String) -> Unit = {},
    onNavigateToAssignmentDetail: (String) -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val surveyLedger by viewModel.allSurveys.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()

    val pendingCount = surveyLedger.count { it.status == "PENDING" }
    val approvedCount = surveyLedger.count { it.status == "APPROVED" }
    val rejectedCount = surveyLedger.count { it.status == "REJECTED" }

    // Show sync feedback via Toast
    LaunchedEffect(syncStatus) {
        when {
            syncStatus.startsWith("SUCCESS") -> {
                val count = syncStatus.substringAfter(":").toIntOrNull() ?: 0
                android.widget.Toast.makeText(context, "$count survey(s) synced successfully", android.widget.Toast.LENGTH_SHORT).show()
            }
            syncStatus == "OFFLINE" -> {
                android.widget.Toast.makeText(context, "No internet connection. Surveys saved locally.", android.widget.Toast.LENGTH_SHORT).show()
            }
            syncStatus.startsWith("FAILED") -> {
                android.widget.Toast.makeText(context, "Sync failed. Please try again.", android.widget.Toast.LENGTH_SHORT).show()
            }
            syncStatus == "SYNCING" -> {
                android.widget.Toast.makeText(context, "Syncing...", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Mock assignments data
    val assignments = remember {
        listOf(
            Triple("ASG-001", "Delhi Street Survey - Connaught Place", "Due in 6 days"),
            Triple("ASG-002", "Mumbai Railway Survey - CST Area", "Due in 2 days"),
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("FIELD OPERATIONS", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.7f), letterSpacing = 1.sp)
                        Text("Surveyor Dashboard", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToNotifications) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = SmileAccent) {
                                    Text("2", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        ) {
                            Icon(Icons.Default.NotificationsNone, null, tint = Color.White)
                        }
                    }
                    IconButton(onClick = onNavigateToProfile) {
                        Box(
                            modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(0.15f)),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SmileBlue)
            )
        },
        containerColor = SmileSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("OFFICER STATUS", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f))
                        Spacer(Modifier.height(4.dp))
                        Text("Session Active", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("\uD83D\uDCCB", fontSize = 64.sp)
                }
            }

            // Performance Statistics
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    Triple("PENDING", pendingCount.toString().padStart(2, '0'), SmileWarning),
                    Triple("APPROVED", approvedCount.toString().padStart(2, '0'), SmileSuccess),
                    Triple("REJECTED", rejectedCount.toString().padStart(2, '0'), SmileError),
                ).forEach { (label, count, color) ->
                    Card(
                        modifier = Modifier.weight(1f).height(85.dp),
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

            // Sync Utility Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(containerColor = SmileWarningLight),
                border = BorderStroke(1.dp, SmileWarning.copy(0.3f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CloudSync, null, tint = SmileWarning, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Deduplication Pending", style = MaterialTheme.typography.titleMedium, color = SmileWarning, fontWeight = FontWeight.Bold)
                        Text("$pendingCount record(s) waiting for cloud transmit", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Button(
                        onClick = { viewModel.syncAll() },
                        shape = SmileShapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = SmileWarning)
                    ) {
                        Text("Sync Now", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Assignments Section
            if (assignments.isNotEmpty()) {
                Text(
                    "ACTIVE ASSIGNMENTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(start = 18.dp, bottom = 8.dp)
                )

                assignments.forEach { (id, name, deadline) ->
                    val deadlineColor = if (deadline.contains("2 days") || deadline.contains("1 day") || deadline.contains("Today")) SmileWarning else SmileSuccess
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .clickable { onNavigateToAssignmentDetail(id) },
                        shape = SmileShapes.medium,
                        colors = CardDefaults.cardColors(containerColor = SmileCardLight),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(SmileAccentLight),
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Default.LocationOn, null, tint = SmileAccent, modifier = Modifier.size(20.dp)) }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text(deadline, style = MaterialTheme.typography.labelSmall, color = deadlineColor, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = NeutralGray400)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Recent Logs
            Text(
                "RECENTLY PROCESSED",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 18.dp, bottom = 8.dp)
            )

            surveyLedger.take(5).forEach { survey ->
                val status = survey.status
                val date = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date(survey.createdAt))
                val (sColor, sBg) = when(status) {
                    "APPROVED" -> SmileSuccess to SmileSuccessLight
                    "REJECTED" -> SmileError to SmileErrorLight
                    "SYNCED" -> SmileBlue to SmileBlueMuted
                    else -> TextHint to NeutralGray100
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clickable {
                            when (status) {
                                "REJECTED" -> onNavigateToRejectionAck(survey.id.toString())
                                "PENDING" -> onResumeSurvey(survey.id)
                                else -> {}
                            }
                        },
                    shape = SmileShapes.medium,
                    colors = CardDefaults.cardColors(containerColor = SmileCardLight),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(SmileBlueMuted),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Default.History, null, tint = SmileBlue, modifier = Modifier.size(20.dp)) }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(survey.name.ifEmpty { "Incomplete Draft" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("ID: ${survey.surveyUniqueId ?: "GEN-PENDING"}", style = MaterialTheme.typography.labelSmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                            Text("LOGGED ON: $date", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Box(
                                modifier = Modifier.clip(SmileShapes.extraSmall).background(sBg).padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(status, style = MaterialTheme.typography.labelSmall, color = sColor, fontWeight = FontWeight.ExtraBold)
                            }
                            if (status == "REJECTED") {
                                Spacer(Modifier.height(4.dp))
                                Text("Tap to acknowledge", style = MaterialTheme.typography.labelSmall, color = SmileError, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (status == "PENDING") {
                            IconButton(onClick = { viewModel.deleteSurvey(survey) }) {
                                Icon(Icons.Default.DeleteSweep, null, tint = SmileError.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(100.dp))
        }
    }
}
