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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*
import com.smile.beggary.ui.components.*
import com.smile.beggary.util.MasterData

data class SurveyListItem(
    val sNo: Int,
    val surveyName: String,
    val createdBy: String,
    val state: String,
    val district: String,
    val location: String,
    val createdOn: String,
    val scheduler: String,
    val approvalStatus: String = "PENDING_DO" // PENDING_DO, APPROVED_DO, REJECTED_DO
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSurveyScreen(
    onBack: () -> Unit,
    onNavigateToMapSurveyor: () -> Unit = {}
) {
    var selectedState by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var surveyName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }

    // Validation
    var stateError by remember { mutableStateOf(false) }
    var districtError by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf(false) }
    var surveyNameError by remember { mutableStateOf(false) }
    var addressError by remember { mutableStateOf(false) }
    var pincodeError by remember { mutableStateOf(false) }

    var showSuccessSnackbar by remember { mutableStateOf(false) }
    var showSubmitDialog by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableIntStateOf(-1) }

    val states = MasterData.getStates()
    val districts = if (selectedState.isNotEmpty()) MasterData.getDistricts(selectedState) else emptyList()

    val existingSurveys = remember { mutableStateListOf(
        SurveyListItem(1, "Delhi Street Survey", "ABC NGO", "Delhi", "New Delhi", "Connaught Place", "01/03/2026", "Daily", "APPROVED_DO"),
        SurveyListItem(2, "Mumbai Railway Survey", "XYZ Agency", "Maharashtra", "Mumbai City", "CST Area", "10/03/2026", "Weekly", "APPROVED_DO"),
        SurveyListItem(3, "Chennai Market Survey", "PQR Institute", "Tamil Nadu", "Chennai", "T. Nagar", "15/02/2026", "Bi-Weekly", "PENDING_DO"),
        SurveyListItem(4, "Kolkata Bridge Survey", "ABC NGO", "West Bengal", "Kolkata", "Howrah Bridge", "20/03/2026", "Monthly", "REJECTED_DO"),
        SurveyListItem(5, "Hyderabad Temple Survey", "LMN Agency", "Telangana", "Hyderabad", "Charminar", "05/03/2026", "Weekly", "APPROVED_DO"),
    ) }

    fun validate(): Boolean {
        stateError = selectedState.isEmpty()
        districtError = selectedDistrict.isEmpty()
        locationError = location.isBlank()
        surveyNameError = surveyName.isBlank()
        addressError = address.isBlank()
        pincodeError = pincode.length != 6 || !pincode.all { it.isDigit() }
        return !stateError && !districtError && !locationError && !surveyNameError && !addressError && !pincodeError
    }

    // Submit to DO Confirmation Dialog
    if (showSubmitDialog) {
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            icon = { Icon(Icons.Default.Send, null, tint = SmileBlue, modifier = Modifier.size(40.dp)) },
            title = {
                Text("Submit to District Officer", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = SmileBlue)
            },
            text = {
                Text(
                    "This survey will be submitted to the District Officer (DO) for approval. You will be notified once a decision is made. Do you want to proceed?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (validate()) {
                            if (editingIndex >= 0) {
                                existingSurveys[editingIndex] = existingSurveys[editingIndex].copy(
                                    surveyName = surveyName,
                                    state = selectedState,
                                    district = selectedDistrict,
                                    location = location,
                                    approvalStatus = "PENDING_DO"
                                )
                                editingIndex = -1
                            } else {
                                existingSurveys.add(
                                    SurveyListItem(
                                        sNo = existingSurveys.size + 1,
                                        surveyName = surveyName,
                                        createdBy = "Current User",
                                        state = selectedState,
                                        district = selectedDistrict,
                                        location = location,
                                        createdOn = "09/04/2026",
                                        scheduler = "Daily",
                                        approvalStatus = "PENDING_DO"
                                    )
                                )
                            }
                            showSubmitDialog = false
                            showSuccessSnackbar = true
                            selectedState = ""
                            selectedDistrict = ""
                            location = ""
                            surveyName = ""
                            address = ""
                            pincode = ""
                        }
                    },
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue)
                ) {
                    Text("Submit to DO", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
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
                        Text("Add Survey", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("Create new survey", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f))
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
            Spacer(Modifier.height(16.dp))

            // Form Section
            SurveySection(title = "Survey Details", icon = "\uD83D\uDCCB") {
                SmileDropdownField(
                    value = selectedState,
                    onValueChange = { selectedState = it; selectedDistrict = ""; stateError = false },
                    label = "State*",
                    options = states,
                    icon = Icons.Default.Map,
                    isError = stateError,
                    errorMessage = if (stateError) "Please select state" else null
                )
                Spacer(Modifier.height(14.dp))
                SmileDropdownField(
                    value = selectedDistrict,
                    onValueChange = { selectedDistrict = it; districtError = false },
                    label = "District*",
                    options = districts,
                    icon = Icons.Default.LocationCity,
                    isError = districtError,
                    errorMessage = if (districtError) "Please select district" else null
                )
                Spacer(Modifier.height(14.dp))
                SmileTextField(
                    value = location,
                    onValueChange = { location = it; locationError = false },
                    label = "Location*",
                    icon = Icons.Default.PinDrop,
                    isError = locationError,
                    errorMessage = if (locationError) "Please enter location" else null
                )
                Spacer(Modifier.height(14.dp))
                SmileTextField(
                    value = surveyName,
                    onValueChange = { surveyName = it; surveyNameError = false },
                    label = "Survey Name*",
                    icon = Icons.Default.Description,
                    isError = surveyNameError,
                    errorMessage = if (surveyNameError) "Please enter survey name" else null
                )
                Spacer(Modifier.height(14.dp))
                SmileTextField(
                    value = address,
                    onValueChange = { address = it; addressError = false },
                    label = "Address*",
                    icon = Icons.Default.Home,
                    singleLine = false,
                    isError = addressError,
                    errorMessage = if (addressError) "Please enter address" else null
                )
                Spacer(Modifier.height(14.dp))
                SmileTextField(
                    value = pincode,
                    onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) { pincode = it; pincodeError = false } },
                    label = "Pincode*",
                    icon = Icons.Default.MarkunreadMailbox,
                    keyboardType = KeyboardType.Number,
                    isError = pincodeError,
                    errorMessage = if (pincodeError) "Please enter valid 6-digit pincode" else null
                )
                Spacer(Modifier.height(16.dp))

                // Submit to DO Button
                Button(
                    onClick = {
                        if (validate()) {
                            showSubmitDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue)
                ) {
                    Icon(Icons.Default.Send, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (editingIndex >= 0) "UPDATE & RESUBMIT TO DO" else "SUBMIT TO DO FOR APPROVAL", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                }

                if (showSuccessSnackbar) {
                    Spacer(Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = SmileShapes.small,
                        colors = CardDefaults.cardColors(SmileSuccessLight)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, null, tint = SmileSuccess, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Survey submitted to DO for approval!", style = MaterialTheme.typography.bodySmall, color = SmileSuccess, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Info Note about approval
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(SmileBlueMuted)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = SmileBlue, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Surveys must be approved by the District Officer (DO) before they appear in the active survey list and can be assigned to surveyors.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SmileBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Existing Surveys Table
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Existing Surveys", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                Button(
                    onClick = onNavigateToMapSurveyor,
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileAccent),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.PersonPin, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Map Surveyor", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(containerColor = SmileCardLight),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                val tableScrollState = rememberScrollState()
                Column(modifier = Modifier.horizontalScroll(tableScrollState)) {
                    // Table Header
                    Row(
                        modifier = Modifier.background(SmileBlue).padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SurveyTableHeaderCell("S.No", Modifier.width(40.dp))
                        SurveyTableHeaderCell("Survey Name", Modifier.width(120.dp))
                        SurveyTableHeaderCell("State", Modifier.width(90.dp))
                        SurveyTableHeaderCell("District", Modifier.width(90.dp))
                        SurveyTableHeaderCell("Location", Modifier.width(100.dp))
                        SurveyTableHeaderCell("Created On", Modifier.width(90.dp))
                        SurveyTableHeaderCell("DO Status", Modifier.width(100.dp))
                        SurveyTableHeaderCell("Action", Modifier.width(55.dp))
                    }

                    // Table Rows
                    existingSurveys.forEachIndexed { index, survey ->
                        val bgColor = if (index % 2 == 0) Color.White else NeutralGray50
                        Row(
                            modifier = Modifier.background(bgColor).padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SurveyTableDataCell(survey.sNo.toString(), Modifier.width(40.dp))
                            SurveyTableDataCell(survey.surveyName, Modifier.width(120.dp))
                            SurveyTableDataCell(survey.state, Modifier.width(90.dp))
                            SurveyTableDataCell(survey.district, Modifier.width(90.dp))
                            SurveyTableDataCell(survey.location, Modifier.width(100.dp))
                            SurveyTableDataCell(survey.createdOn, Modifier.width(90.dp))

                            // DO Approval Status Badge
                            Box(modifier = Modifier.width(100.dp).padding(horizontal = 2.dp)) {
                                val (statusText, statusColor, statusBg) = when (survey.approvalStatus) {
                                    "APPROVED_DO" -> Triple("Approved", SmileSuccess, SmileSuccessLight)
                                    "REJECTED_DO" -> Triple("Rejected", SmileError, SmileErrorLight)
                                    else -> Triple("Pending DO", SmileWarning, SmileWarningLight)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(statusBg)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(statusText, style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                }
                            }

                            Box(modifier = Modifier.width(55.dp), contentAlignment = Alignment.Center) {
                                Row {
                                    Icon(Icons.Default.Edit, "Edit", tint = SmileBlue, modifier = Modifier.size(18.dp).clickable {
                                        surveyName = survey.surveyName
                                        selectedState = survey.state
                                        selectedDistrict = survey.district
                                        location = survey.location
                                        editingIndex = index
                                        showSuccessSnackbar = false
                                    })
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Default.Delete, "Delete", tint = SmileError, modifier = Modifier.size(18.dp).clickable { existingSurveys.removeAt(index) })
                                }
                            }
                        }
                        if (index < existingSurveys.lastIndex) {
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
private fun SurveyTableHeaderCell(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(horizontal = 4.dp),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        fontSize = 11.sp
    )
}

@Composable
private fun SurveyTableDataCell(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(horizontal = 4.dp),
        style = MaterialTheme.typography.bodySmall,
        color = TextPrimary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        fontSize = 11.sp
    )
}
