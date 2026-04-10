package com.smile.beggary.ui.screens.survey

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import com.smile.beggary.ui.theme.*
import com.smile.beggary.ui.components.*
import com.smile.beggary.util.MasterData
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * 🏛️ BRD Section B: Demographic Profile & Identity
 * Adult: Questions — (Name, Parents, Gender, Aadhaar, ID Cards, Contact, Address)
 * Child: Questions — (Same + Current Stay Arrangement)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SurveyBasicInfoScreen(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: SurveyViewModel = hiltViewModel()
) {
    val name by viewModel.name.collectAsState()
    val fatherName by viewModel.fatherName.collectAsState()
    val motherName by viewModel.motherName.collectAsState()
    val gender by viewModel.gender.collectAsState()
    val age by viewModel.age.collectAsState()
    val hasAadhaar by viewModel.hasAadhaar.collectAsState()
    val aadhaar by viewModel.aadhaar.collectAsState()
    val phoneNo by viewModel.phoneNo.collectAsState()
    val alternatePhoneNo by viewModel.alternatePhoneNo.collectAsState()
    val alternateContactName by viewModel.alternateContactName.collectAsState()
    val dob by viewModel.dob.collectAsState()
    
    val idDocumentFrontUri by viewModel.idDocumentUri.collectAsState()
    val idDocumentBackUri by viewModel.idDocumentBackUri.collectAsState()
    
    // Address
    val currentAddress by viewModel.currentAddress.collectAsState()
    val permanentAddress by viewModel.permanentAddress.collectAsState()
    val state by viewModel.state.collectAsState()
    val district by viewModel.district.collectAsState()
    val block by viewModel.block.collectAsState()
    val panchayat by viewModel.panchayat.collectAsState()
    val city by viewModel.city.collectAsState()
    val permState by viewModel.permState.collectAsState()
    val permDistrict by viewModel.permDistrict.collectAsState()
    val permCity by viewModel.permCity.collectAsState()
    val permBlock by viewModel.permBlock.collectAsState()
    val permPanchayat by viewModel.permPanchayat.collectAsState()
    val otherSurveyLocation by viewModel.otherSurveyLocation.collectAsState()

    var showIdProofDialog by remember { mutableStateOf(false) }

    // Child-specific
    val stayWithType by viewModel.stayWithType.collectAsState()
    val otherStayWithType by viewModel.otherStayWithType.collectAsState()
    val stayedMoreThanYear by viewModel.stayedMoreThanYear.collectAsState()

    val ageInt = age.toIntOrNull() ?: 0
    val isChild = ageInt < 18

    // BRD Gender options
    val genderOptions = listOf("a. Male", "b. Female", "c. Transgender")

    // BRD Aadhaar availability options
    val aadhaarOptions = listOf("a. Yes", "b. No", "c. Yes, but currently unavailable")
    var aadhaarAvailability by remember { mutableStateOf(if (hasAadhaar == true) "a. Yes" else if (hasAadhaar == false) "b. No" else "") }

    // BRD Government ID cards (multi-select a to h)
    val govtIdOptions = listOf(
        "a. Ration card", "b. Voter Id", "c. Driving license", "d. Pan card", 
        "e. E- SHRAM card", "f. BPL Card", "g. Labour Card", "h. None"
    )
    var selectedGovtIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    // BRD Current stay address type — separate lists for Adult vs Child
    val adultStayOptions = listOf(
        "a) Open Space", "b) Foot Path/Streets", "c) Under a flyover", "d) Park",
        "e) Night Shelter Homes/Rain Basera", "f) Religious Places (Temple, Mosque, Gurudwara etc)",
        "g) Bus Stop", "h) Railway Station", "i) Metro Station", "j) Residential areas",
        "k) Markets", "l) Other Specify"
    )
    val childStayOptions = listOf(
        "a) Open Space", "b) Foot Path/Streets", "c) Under a flyover", "d) Park",
        "e) Shelter Homes/Rain Basera", "f) Religious Places (Temple, Mosque, Gurudwara, Shrine)",
        "g) Bus Stop", "h) Railway Station", "i) Metro Station", "j) Residential areas",
        "k) Markets", "redlight area", "l) temporarily or moving to different places",
        "m) abandoned railway compartment", "n) Other Specify"
    )
    val currentStayOptions = if (isChild) childStayOptions else adultStayOptions
    var selectedStayType by remember { mutableStateOf("") }

    // Child Current Stay Arrangement Q12 (a-h)
    val childStayArrangementOptions = listOf(
        "a) Staying with parents",
        "b) Staying with extended family members as parents are not there (due to death, abandoned or non-traceable)",
        "c) Staying alone",
        "d) Staying with other children in a temporary shelter",
        "e) Staying with person who influences or manages begging activity",
        "f) Staying with person/group supporting livelihood activity",
        "g) Staying with religious group",
        "h) Other (Specify)"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Survey Questionnaire", style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SmileBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = SmileSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            var showValidationError by remember { mutableStateOf(false) }

            SurveyProgressBar(currentStep = 2, totalSteps = 6, stepLabel = "Identity & Demographics")
            
            Text(
                "Section B: Demographic Profile and Basic Identity Proof",
                style = MaterialTheme.typography.headlineMedium,
                color = SmileBlue,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                fontWeight = FontWeight.ExtraBold
            )

            // 1. Name of Beggar *
            SurveySection("1. Name of Beggar *", "👤") {
                SmileTextField(value = name, onValueChange = viewModel::onNameChanged, label = "Text entry", icon = Icons.Default.Person, isError = showValidationError && name.isBlank(), errorMessage = if(showValidationError && name.isBlank()) "Required" else null)
            }

            // 2. Name of Father/Mother *
            SurveySection("2. Name of Father/Mother*", "👪") {
                SmileTextField(value = fatherName, onValueChange = viewModel::onFatherNameChanged, label = "Name of Father/Mother", icon = Icons.Default.Person, isError = showValidationError && fatherName.isBlank(), errorMessage = if(showValidationError && fatherName.isBlank()) "Required" else null)
            }

            // 3. Gender *
            SurveySection("3. Gender *", "⚥") {
                if (showValidationError && gender.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(options = genderOptions, selected = if (gender.isNotEmpty()) setOf(gender) else emptySet(), onToggle = { viewModel.onGenderChanged(it) })
            }

            // 4. Aadhaar Card *
            SurveySection("4. Do you have an Aadhaar card? *", "🆔") {
                if (showValidationError && aadhaarAvailability.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(
                    options = aadhaarOptions,
                    selected = if (aadhaarAvailability.isNotEmpty()) setOf(aadhaarAvailability) else emptySet(),
                    onToggle = {
                        aadhaarAvailability = it
                        viewModel.onHasAadhaarChanged(when(it){ "a. Yes" -> true; "b. No" -> false; else -> null })
                    }
                )
                if (aadhaarAvailability == "a. Yes") {
                    Spacer(Modifier.height(16.dp))
                    SmileTextField(value = aadhaar, onValueChange = viewModel::onAadhaarChanged, label = "Insert 12 Digit of Aadhaar number*", icon = Icons.Default.CreditCard, keyboardType = KeyboardType.Number, isError = showValidationError && aadhaar.length != 12, errorMessage = if(showValidationError && aadhaar.length != 12) "Valid 12-digit Aadhaar exactly is required" else null)
                }
                if ((aadhaarAvailability == "b. No" || aadhaarAvailability == "c. Yes, but currently unavailable") && isChild) {
                    LaunchedEffect(aadhaarAvailability) {
                        showIdProofDialog = true
                    }
                }
            }

            // 🆔 Mandatory ID Proof Dialog (BRD Phase 1)
            if (showIdProofDialog) {
                AlertDialog(
                    onDismissRequest = { showIdProofDialog = false },
                    containerColor = Color.White,
                    shape = SmileShapes.large,
                    title = { Text("ID Proof Requirement", style = MaterialTheme.typography.headlineSmall, color = SmileBlue) },
                    text = { 
                        Text(
                            "At least one ID proof is required to complete the survey. Do you have ID proof available with you?",
                            style = MaterialTheme.typography.bodyLarge
                        ) 
                    },
                    confirmButton = {
                        Button(
                            onClick = { showIdProofDialog = false }, 
                            colors = ButtonDefaults.buttonColors(containerColor = SmileBlue)
                        ) {
                            Text("Yes", color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showIdProofDialog = false
                            onBack() // Survey ends — no ID proof available
                        }) {
                            Text("No", color = Color.Gray)
                        }
                    }
                )
            }

            // 5. Date of Birth *
            SurveySection("5. Date of Birth *", "📅") {
                SmileDatePickerField(
                    value = dob, 
                    onValueChange = viewModel::onDobChanged, 
                    label = "DD/MM/YYYY*", 
                    icon = Icons.Default.CalendarToday,
                    isError = showValidationError && dob.isBlank(),
                    errorMessage = if (showValidationError && dob.isBlank()) "Date of Birth is required" else null
                )
                if (isChild) {
                    Text("(Age below 18: Proceeding to Child CNCP Section)", style = MaterialTheme.typography.labelSmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                }
            }

            SurveySection("6. Do you have any of the following government-issued identity cards? *", "🪪") {
                if (showValidationError && selectedGovtIds.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(options = govtIdOptions, selected = selectedGovtIds, onToggle = { toggled ->
                    val noneOption = "h. None"
                    if (toggled == noneOption) {
                        selectedGovtIds = setOf(noneOption)
                    } else {
                        val newSet = if (selectedGovtIds.contains(toggled)) selectedGovtIds - toggled else selectedGovtIds + toggled
                        selectedGovtIds = if (newSet.contains(noneOption)) newSet - noneOption else newSet
                    }
                    viewModel.onAltIdTypeChanged(selectedGovtIds.joinToString(", "))
                })
                if (selectedGovtIds.isNotEmpty() && !selectedGovtIds.contains("h. None")) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        buildAnnotatedString {
                            append("6.1 Please click the front side picture of the supporting document and upload it. ")
                            withStyle(SpanStyle(color = SmileError)) { append("*") }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if(showValidationError && idDocumentFrontUri == null) SmileError else Color.Black
                    )
                    if (showValidationError && idDocumentFrontUri == null) Text("Required*", color = SmileError, style = MaterialTheme.typography.labelMedium)
                    MediaCaptureButton(label = "Front Side", uri = idDocumentFrontUri, icon = Icons.Default.CameraAlt) { viewModel.onIdDocumentFrontCaptured(it) }
                    Spacer(Modifier.height(12.dp))
                    Text("6.2 Please click the back side picture of the supporting document and upload it.", style = MaterialTheme.typography.labelMedium)
                    MediaCaptureButton(label = "Back Side", uri = idDocumentBackUri, icon = Icons.Default.CameraAlt) { viewModel.onIdDocumentBackCaptured(it) }
                }
            }

            // 7. Contact Number *
            SurveySection("7. Contact Number of the respondent *", "📱") {
                SmileTextField(value = phoneNo, onValueChange = viewModel::onPhoneNoChanged, label = "Mobile number 10 digits", icon = Icons.Default.Phone, keyboardType = KeyboardType.Phone, isError = showValidationError && phoneNo.isBlank(), errorMessage = if(showValidationError && phoneNo.isBlank()) "Required" else null)
            }

            // 8. Alternate Contact
            SurveySection("8. Alternate contact number", "📞") {
                val phoneDuplicate = alternatePhoneNo.isNotBlank() && alternatePhoneNo == phoneNo
                SmileTextField(
                    value = alternatePhoneNo,
                    onValueChange = viewModel::onAlternatePhoneNoChanged,
                    label = "Mobile number 10 digits",
                    icon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone,
                    isError = phoneDuplicate,
                    errorMessage = if (phoneDuplicate) "Alternate number cannot be same as primary contact" else null
                )
                Spacer(Modifier.height(10.dp))
                SmileTextField(value = alternateContactName, onValueChange = viewModel::onAlternateContactNameChanged, label = "8.1 Name of alternate contact number person", icon = Icons.Default.Person)
            }

            // 9. Current Address
            SurveySection("9. Address of your current stay", "🏠") {
                FlowRowChips(options = currentStayOptions, selected = if (selectedStayType.isNotEmpty()) setOf(selectedStayType) else emptySet(), onToggle = { selectedStayType = if (it == selectedStayType) "" else it })
                if (selectedStayType.contains("Other Specify") || selectedStayType == "n) Other Specify") {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherSurveyLocation, onValueChange = viewModel::onOtherSurveyLocationChanged, label = "Specify Other Location *", icon = Icons.Default.Edit, isError = showValidationError && otherSurveyLocation.isBlank(), errorMessage = if (showValidationError && otherSurveyLocation.isBlank()) "Required when 'Other Specify' is selected" else null)
                }
                Spacer(Modifier.height(16.dp))
                Text("9.1 Complete address of the selected option", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                SmileDropdownField(
                    value = state, 
                    onValueChange = { 
                        viewModel.onStateChanged(it)
                        viewModel.onDistrictChanged("") // Reset district on state change
                    }, 
                    label = "a) State*", 
                    options = MasterData.getStates(),
                    icon = Icons.Default.Map
                )
                Spacer(Modifier.height(8.dp))
                SmileDropdownField(
                    value = district, 
                    onValueChange = viewModel::onDistrictChanged, 
                    label = "b) District*", 
                    options = MasterData.getDistricts(state),
                    icon = Icons.Default.LocationCity
                )
                Spacer(Modifier.height(8.dp))
                SmileTextField(value = city, onValueChange = viewModel::onCityChanged, label = "c) City", icon = Icons.Default.Domain)
                Spacer(Modifier.height(8.dp))
                SmileTextField(value = block, onValueChange = viewModel::onBlockChanged, label = "d) Block", icon = Icons.Default.GridView)
                Spacer(Modifier.height(8.dp))
                SmileTextField(value = panchayat, onValueChange = viewModel::onPanchayatChanged, label = "e) Gram Panchayat", icon = Icons.Default.AccountBalance)
                Spacer(Modifier.height(8.dp))
                SmileTextField(
                    value = currentAddress, 
                    onValueChange = viewModel::onCurrentAddressChanged, 
                    label = "f) Address box*", 
                    icon = Icons.Default.Home,
                    singleLine = false
                )
                Text("(Settlement name, House no, Ward number, street name, landmark)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }

            // 10. Stay Duration
            SurveySection("10. Have you stayed in this place for more than a year? *", "📅") {
                if (showValidationError && stayedMoreThanYear == null) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                YesNoQuestion(question = null, value = stayedMoreThanYear, onChange = { viewModel.onStayedMoreThanYearChanged(it) })
            }

            // 11. Permanent Address Comparison
            var isPermAddrDifferent by remember { mutableStateOf<Boolean?>(null) }
            SurveySection("11. What is your permanent Address? (Same as Current) *", "🏡") {
                if (showValidationError && isPermAddrDifferent == null) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                YesNoQuestion(question = null, value = isPermAddrDifferent, onChange = { isPermAddrDifferent = it })
            }

            // 11. Details (if No selected)
            if (isPermAddrDifferent == false) {

                SurveySection("11. What is your permanent Address?", "📍") {
                    SmileDropdownField(
                        value = permState, 
                        onValueChange = { 
                            viewModel.onPermStateChanged(it)
                            viewModel.onPermDistrictChanged("") // Reset district on state change
                        }, 
                        label = "11.1 State*", 
                        options = MasterData.getStates(),
                        icon = Icons.Default.Map
                    )
                    Spacer(Modifier.height(8.dp))
                    SmileDropdownField(
                        value = permDistrict, 
                        onValueChange = viewModel::onPermDistrictChanged, 
                        label = "11.2 District*", 
                        options = MasterData.getDistricts(permState),
                        icon = Icons.Default.LocationCity
                    )
                    Spacer(Modifier.height(8.dp))
                    SmileTextField(value = permCity, onValueChange = viewModel::onPermCityChanged, label = "11.3 City", icon = Icons.Default.Domain)
                    Spacer(Modifier.height(8.dp))
                    SmileTextField(value = permBlock, onValueChange = viewModel::onPermBlockChanged, label = "11.4 Block", icon = Icons.Default.GridView)
                    Spacer(Modifier.height(8.dp))
                    SmileTextField(value = permPanchayat, onValueChange = viewModel::onPermPanchayatChanged, label = "11.5 Gram Panchayat", icon = Icons.Default.AccountBalance)
                    Spacer(Modifier.height(8.dp))
                    SmileTextField(
                        value = permanentAddress, 
                        onValueChange = viewModel::onPermanentAddressChanged, 
                        label = "11.6 Address box*", 
                        icon = Icons.Default.Home,
                        singleLine = false,
                        isError = showValidationError && permanentAddress.isBlank(), 
                        errorMessage = if(showValidationError && permanentAddress.isBlank()) "Required" else null
                    )
                    Text("(Settlement name, House no, Ward number, street name, landmark)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }

            // 12. Current Stay Arrangement (Only for Children as per BRD)
            if (isChild) {
                SurveySection("12. Current Stay Arrangement: Who are you staying with?", "🏕️") {
                    FlowRowChips(
                        options = childStayArrangementOptions,
                        selected = if (stayWithType.isNotEmpty()) setOf(stayWithType) else emptySet(),
                        onToggle = { viewModel.onStayWithTypeChanged(if (it == stayWithType) "" else it) }
                    )
                    if (stayWithType.contains("Other (Specify)", ignoreCase = true)) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = otherStayWithType, onValueChange = viewModel::onOtherStayWithTypeChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                    }
                }
            }

            // ═══════════ MANDATORY FIELD VALIDATION ═══════════
            val isMandatoryComplete = name.isNotBlank()
                && fatherName.isNotBlank()
                && gender.isNotEmpty()
                && aadhaarAvailability.isNotEmpty()
                && (aadhaarAvailability != "a. Yes" || aadhaar.length == 12)
                && dob.isNotBlank()
                && selectedGovtIds.isNotEmpty()
                && (selectedGovtIds.contains("h. None") || idDocumentFrontUri != null)
                && phoneNo.isNotBlank()
                && stayedMoreThanYear != null
                && (!selectedStayType.contains("Other Specify") || otherSurveyLocation.isNotBlank())
                && isPermAddrDifferent != null
                && (isPermAddrDifferent != false || (permState.isNotBlank() && permDistrict.isNotBlank() && permanentAddress.isNotBlank()))

            if (showValidationError) {

                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = SmileShapes.small,
                    colors = CardDefaults.cardColors(containerColor = SmileError.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, SmileError)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = SmileError)
                        Spacer(Modifier.width(12.dp))
                        Text("Please complete all required fields (marked red) before proceeding.", color = SmileError, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // Navigation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = SmileShapes.medium,
                    border = BorderStroke(1.5.dp, SmileBlue)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = SmileBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("Back", color = SmileBlue, style = MaterialTheme.typography.titleLarge)
                }

                Button(
                    onClick = {
                        if (isMandatoryComplete) {
                            showValidationError = false
                            viewModel.onNextClicked()
                            onNext()
                        } else {
                            showValidationError = true
                        }
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isMandatoryComplete) SmileBlue else NeutralGray400,
                        contentColor = Color.White
                    )
                ) {
                    Text("Next Section", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}
