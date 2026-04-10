package com.smile.beggary.ui.screens.dashboard

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import com.smile.beggary.ui.components.*

data class MapSurveyorItem(
    val sNo: Int,
    val surveyorName: String,
    val surveyName: String,
    val scheduleDate: String,
    val remark: String,
    val notified: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapSurveyorScreen(
    onBack: () -> Unit
) {
    val mappedSurveyors = remember {
        mutableStateListOf(
            MapSurveyorItem(1, "Amit Kumar", "Delhi Street Survey", "05/04/2026", "Assigned", notified = true),
            MapSurveyorItem(2, "Priya Sharma", "Delhi Street Survey", "06/04/2026", "Assigned", notified = true),
            MapSurveyorItem(3, "Ravi Singh", "Mumbai Railway Survey", "08/04/2026", "Pending", notified = false),
            MapSurveyorItem(4, "Sunita Devi", "Chennai Market Survey", "10/04/2026", "Completed", notified = true),
            MapSurveyorItem(5, "Mohammad Ali", "Kolkata Bridge Survey", "12/04/2026", "Assigned", notified = true),
        )
    }

    // Add mapping form state
    var surveyorName by remember { mutableStateOf("") }
    var surveyName by remember { mutableStateOf("") }
    var scheduleDate by remember { mutableStateOf("") }
    var remark by remember { mutableStateOf("") }

    var surveyorNameError by remember { mutableStateOf(false) }
    var surveyNameError by remember { mutableStateOf(false) }
    var scheduleDateError by remember { mutableStateOf(false) }

    var showForm by remember { mutableStateOf(false) }
    var showNotificationSent by remember { mutableStateOf(false) }
    var lastAssignedSurveyor by remember { mutableStateOf("") }

    val availableSurveyors = listOf("Amit Kumar", "Priya Sharma", "Ravi Singh", "Sunita Devi", "Mohammad Ali", "Neha Gupta")
    val availableSurveys = listOf("Delhi Street Survey", "Mumbai Railway Survey", "Chennai Market Survey", "Kolkata Bridge Survey", "Hyderabad Temple Survey")

    fun validateMapping(): Boolean {
        surveyorNameError = surveyorName.isEmpty()
        surveyNameError = surveyName.isEmpty()
        scheduleDateError = scheduleDate.isBlank()
        return !surveyorNameError && !surveyNameError && !scheduleDateError
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Map Surveyor", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("Assign surveyors to surveys", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f))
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showForm = !showForm },
                containerColor = SmileAccent,
                contentColor = Color.White
            ) {
                Icon(
                    if (showForm) Icons.Default.Close else Icons.Default.Add,
                    contentDescription = if (showForm) "Close Form" else "Add Mapping"
                )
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
            // Notification sent banner
            if (showNotificationSent) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = SmileShapes.medium,
                    colors = CardDefaults.cardColors(containerColor = SmileSuccessLight),
                    border = BorderStroke(1.dp, SmileSuccess.copy(0.3f))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, null, tint = SmileSuccess, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Notification Sent!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SmileSuccess
                            )
                            Text(
                                "$lastAssignedSurveyor has been notified about their new survey assignment.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(onClick = { showNotificationSent = false }) {
                            Icon(Icons.Default.Close, null, tint = TextHint, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Add Mapping Form (toggleable)
            if (showForm) {
                Spacer(Modifier.height(16.dp))
                SurveySection(title = "New Mapping", icon = "\uD83D\uDD17") {
                    SmileDropdownField(
                        value = surveyorName,
                        onValueChange = { surveyorName = it; surveyorNameError = false },
                        label = "Surveyor Name*",
                        options = availableSurveyors,
                        icon = Icons.Default.Person,
                        isError = surveyorNameError,
                        errorMessage = if (surveyorNameError) "Please select surveyor" else null
                    )

                    Spacer(Modifier.height(14.dp))

                    SmileDropdownField(
                        value = surveyName,
                        onValueChange = { surveyName = it; surveyNameError = false },
                        label = "Survey Name*",
                        options = availableSurveys,
                        icon = Icons.Default.Description,
                        isError = surveyNameError,
                        errorMessage = if (surveyNameError) "Please select survey" else null
                    )

                    Spacer(Modifier.height(14.dp))

                    SmileDatePickerField(
                        value = scheduleDate,
                        onValueChange = { scheduleDate = it; scheduleDateError = false },
                        label = "Schedule Date*",
                        icon = Icons.Default.CalendarMonth,
                        isError = scheduleDateError,
                        errorMessage = if (scheduleDateError) "Please select schedule date" else null,
                        maxDateMillis = null
                    )

                    Spacer(Modifier.height(14.dp))

                    SmileTextField(
                        value = remark,
                        onValueChange = { remark = it },
                        label = "Remark",
                        icon = Icons.Default.Notes
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (validateMapping()) {
                                mappedSurveyors.add(
                                    MapSurveyorItem(
                                        sNo = mappedSurveyors.size + 1,
                                        surveyorName = surveyorName,
                                        surveyName = surveyName,
                                        scheduleDate = scheduleDate,
                                        remark = remark.ifBlank { "Assigned" },
                                        notified = true
                                    )
                                )
                                lastAssignedSurveyor = surveyorName
                                showNotificationSent = true
                                surveyorName = ""
                                surveyName = ""
                                scheduleDate = ""
                                remark = ""
                                showForm = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = SmileShapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = SmileBlue)
                    ) {
                        Icon(Icons.Default.Link, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("MAP & NOTIFY SURVEYOR", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    }

                    Spacer(Modifier.height(8.dp))

                    // Info note about notification
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = SmileShapes.small,
                        colors = CardDefaults.cardColors(SmileBlueMuted)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, null, tint = SmileBlue, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "The surveyor will receive a notification about this assignment and can view details in their dashboard.",
                                style = MaterialTheme.typography.labelSmall,
                                color = SmileBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Mapping Table
            Text(
                "Surveyor Mappings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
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
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MapTableHeaderCell("S.No", Modifier.width(36.dp))
                        MapTableHeaderCell("Surveyor", Modifier.weight(1f))
                        MapTableHeaderCell("Survey", Modifier.weight(1f))
                        MapTableHeaderCell("Date", Modifier.weight(0.7f))
                        MapTableHeaderCell("Status", Modifier.weight(0.7f))
                        MapTableHeaderCell("", Modifier.width(60.dp))
                    }

                    if (mappedSurveyors.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.PersonOff, null, tint = NeutralGray400, modifier = Modifier.size(48.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No mappings found", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text("Tap + to add a new mapping", style = MaterialTheme.typography.bodySmall, color = TextHint)
                            }
                        }
                    } else {
                        mappedSurveyors.forEachIndexed { index, item ->
                            val bgColor = if (index % 2 == 0) Color.White else NeutralGray50
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(bgColor)
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MapTableDataCell(item.sNo.toString(), Modifier.width(36.dp))
                                MapTableDataCell(item.surveyorName, Modifier.weight(1f))
                                MapTableDataCell(item.surveyName, Modifier.weight(1f))
                                MapTableDataCell(item.scheduleDate, Modifier.weight(0.7f))

                                // Status with color
                                Box(modifier = Modifier.weight(0.7f).padding(horizontal = 2.dp)) {
                                    val (remarkColor, remarkBg) = when (item.remark) {
                                        "Completed" -> SmileSuccess to SmileSuccessLight
                                        "Pending" -> SmileWarning to SmileWarningLight
                                        else -> SmileBlue to SmileBlueMuted
                                    }
                                    Box(
                                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(remarkBg).padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(item.remark, style = MaterialTheme.typography.labelSmall, color = remarkColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    }
                                }

                                // Actions: notification indicator + delete
                                Row(modifier = Modifier.width(60.dp), horizontalArrangement = Arrangement.Center) {
                                    if (item.notified) {
                                        Icon(Icons.Default.NotificationsActive, "Notified", tint = SmileSuccess, modifier = Modifier.size(16.dp))
                                    } else {
                                        Icon(Icons.Default.NotificationsOff, "Not Notified", tint = NeutralGray400, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = SmileError,
                                        modifier = Modifier.size(18.dp).clickable { mappedSurveyors.removeAt(index) }
                                    )
                                }
                            }
                            if (index < mappedSurveyors.lastIndex) {
                                HorizontalDivider(thickness = 0.5.dp, color = NeutralGray200)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun MapTableHeaderCell(text: String, modifier: Modifier = Modifier) {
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
private fun MapTableDataCell(text: String, modifier: Modifier = Modifier) {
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
