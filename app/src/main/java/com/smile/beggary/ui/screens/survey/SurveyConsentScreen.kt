package com.smile.beggary.ui.screens.survey

import android.Manifest
import androidx.compose.foundation.layout.imePadding
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.smile.beggary.ui.theme.*
import com.smile.beggary.ui.components.*
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * 🏛️ BRD Section A: Informed Consent & Survey Location
 * Covers: I. Consent, II. Survey Location, III. Geo-Location, IV. Time, V. Age
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyConsentScreen(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: SurveyViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val isChecked by viewModel.checkboxConsent.collectAsState()
    
    // Section A fields
    val surveyLocation by viewModel.surveyLocation.collectAsState()
    val timeOfSurvey by viewModel.timeOfSurvey.collectAsState()
    val age by viewModel.age.collectAsState()
    val surveyPlaceDescription by viewModel.surveyPlaceDescription.collectAsState()
    
    // GPS
    val isGeotagged by viewModel.isGeotagged.collectAsState()
    val isCapturingLocation by viewModel.isCapturingLocation.collectAsState()
    val latitude by viewModel.latitude.collectAsState()
    val longitude by viewModel.longitude.collectAsState()
    
    var hasLocationPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
    }
    
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasLocationPermission = results[Manifest.permission.ACCESS_FINE_LOCATION] ?: hasLocationPermission
        if (hasLocationPermission) {
            viewModel.captureLocation()
        }
    }

    // BRD A-II: Survey Location Options (14 options + Other)
    val surveyLocationOptions = listOf(
        "a) Traffic Signals",
        "b) Religious Places (Temple, Mosque, Gurudwara, Church, Shrines)",
        "c) Under-Bridge/Fly-overs/Surveys",
        "d) Bus Stop",
        "e) Railway Station",
        "f) Red light areas",
        "g) Metro Station",
        "h) Street/Footpath",
        "i) Tourist Places(historical places define)",
        "j) Residential areas",
        "k) Markets",
        "l) Malls",
        "m) Outside schools and colleges",
        "n) Other, Specify"
    )

    // BRD A-IV: Time options
    val timeOptions = listOf("Morning", "Afternoon", "Evening")

    val ageInt = age.toIntOrNull() ?: -1
    val canProceed = isChecked && 
                     surveyLocation.isNotEmpty() && timeOfSurvey.isNotEmpty() && 
                     ageInt >= 0 && isGeotagged

    var showValidationError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Section A: Consent & Location", style = MaterialTheme.typography.headlineSmall) },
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
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            SurveyProgressBar(currentStep = 1, totalSteps = 6, stepLabel = "Consent & Location")
            
            // ═══════════════════════════════════════════════════════════════
            // A-I: INFORMED CONSENT
            // ═══════════════════════════════════════════════════════════════
            SurveySection("I. Informed Consent", "⚖️") {
                if (showValidationError && !isChecked) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                Text(
                    "This survey is being conducted by the Ministry of Social Justice and Empowerment (MoSJE), " +
                    "Government of India, under the SMILE Beggary sub-scheme. The SMILE Beggary Scheme is a " +
                    "Central Government initiative under the Ministry of Social Justice & Empowerment aimed at " +
                    "the rehabilitation of persons engaged in the act of beggary. As part of the SMILE (Support " +
                    "for Marginalized Individuals for Livelihood and Enterprise) umbrella scheme, the scheme " +
                    "focuses on identification, outreach, shelter, healthcare, counselling, education, skill " +
                    "training, and livelihood support, with the objective of reintegrating individuals into " +
                    "society with dignity and moving towards a Begging-Free India (Bhiksha Vritti Mukt Bharat).\n\n" +
                    "Your participation in this survey is voluntary. Your information, including your name, " +
                    "mobile number, Aadhaar number or ID, and information about your family or employers, " +
                    "will be kept confidential. By continuing with this survey, you provide your consent to " +
                    "the Ministry of Social Justice and Empowerment, India, to collect and utilize your data " +
                    "in accordance with their privacy policies.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    lineHeight = 24.sp
                )
                
                // Spacer(Modifier.height(20.dp)) removed as part of audio removal 
                Spacer(Modifier.height(12.dp))
                
                // Checkbox consent as fallback
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = { viewModel.onCheckboxConsentChanged(it) },
                        colors = CheckboxDefaults.colors(checkedColor = SmileBlue)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Beneficiary has understood and agreed to the terms of this survey.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            // A-II: SURVEY LOCATION (Single-Select, 14 options)
            // ═══════════════════════════════════════════════════════════════
            SurveySection("II. Survey Location *", "📍") {
                if (showValidationError && surveyLocation.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                Text(
                    "What is your survey location?",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                FlowRowChips(
                    options = surveyLocationOptions,
                    selected = if (surveyLocation.isNotEmpty()) setOf(surveyLocation) else emptySet(),
                    onToggle = { viewModel.onSurveyLocationChanged(it) }
                )
                
                if (surveyLocation.contains("Other", ignoreCase = true)) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(
                        value = viewModel.otherSurveyLocation.collectAsState().value,
                        onValueChange = viewModel::onOtherSurveyLocationChanged,
                        label = "Please Specify Other Location",
                        icon = Icons.Default.Edit
                    )
                }
            }

            // A-III: SURVEY GEO-LOCATION (Auto-fetch)
            // ═══════════════════════════════════════════════════════════════
            SurveySection("III. Survey Geo-Location *", "🛰️") {
                if (showValidationError && !isGeotagged) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = SmileShapes.medium,
                    colors = CardDefaults.cardColors(containerColor = if (isGeotagged) SmileSuccessLight else SmileBlueMuted),
                    border = BorderStroke(1.dp, if (isGeotagged) SmileSuccess else NeutralGray100)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocationOn, 
                            contentDescription = null, 
                            tint = if (isGeotagged) SmileSuccess else SmileBlue, 
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isGeotagged) "Location Captured ✅" else if (isCapturingLocation) "Fetching Geotag..." else "GPS Location Required",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isGeotagged) SmileSuccess else if (isCapturingLocation) SmileBlue else TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (isGeotagged) {
                                Text(
                                    "Lat: ${String.format("%.6f", latitude)}, Lon: ${String.format("%.6f", longitude)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SmileSuccess
                                )
                            } else {
                                Text(
                                    if (isCapturingLocation) "High-accuracy GPS lock in progress..." else "Tap 'Capture' to auto-fetch GPS coordinates",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        if (!isGeotagged) {
                            Button(
                                onClick = {
                                    if (hasLocationPermission) viewModel.captureLocation()
                                    else locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                },
                                enabled = !isCapturingLocation,
                                shape = SmileShapes.small,
                                colors = ButtonDefaults.buttonColors(containerColor = SmileBlue),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                if (isCapturingLocation) {
                                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                } else {
                                    Text("Capture", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            // A-IV: TIME OF SURVEY (Single-Select: Morning / Afternoon / Evening)
            // ═══════════════════════════════════════════════════════════════
            SurveySection("IV. Time of Survey *", "🕐") {
                if (showValidationError && timeOfSurvey.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    timeOptions.forEach { time ->
                        FilterChip(
                            selected = timeOfSurvey == time,
                            onClick = { viewModel.onTimeOfSurveyChanged(time) },
                            label = { Text(time) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SmileBlue,
                                selectedLabelColor = Color.White
                            ),
                            shape = SmileShapes.medium
                        )
                    }
                }
            }

            // A-V: AGE (Determines Adult vs Child route)
            // ═══════════════════════════════════════════════════════════════
            SurveySection("V. Age *", "🎂") {
                SmileTextField(
                    value = age,
                    onValueChange = { viewModel.onAgeChanged(it) },
                    label = "Beneficiary Age",
                    icon = Icons.Default.Cake,
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.padding(vertical = 4.dp),
                    isError = showValidationError && ageInt < 0,
                    errorMessage = if (showValidationError && ageInt < 0) "Required" else null
                )
                
                if (ageInt >= 0) {
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SmileShapes.small)
                            .background(if (ageInt >= 18) SmileInfoLight else SmileWarningLight)
                            .padding(12.dp)
                    ) {
                        Text(
                            if (ageInt >= 18) 
                                "ℹ️ Adult survey (Section B onwards) will be used" 
                            else 
                                "⚠️ Survey for Children in Need of Care and Protection (CNCP) will be used",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (ageInt >= 18) SmileInfo else SmileWarning
                        )
                    }
                }
            }

            if (showValidationError && !canProceed) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = SmileShapes.small,
                    colors = CardDefaults.cardColors(containerColor = SmileError.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, SmileError)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = SmileError, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Please complete all required fields (marked red) before proceeding.",
                            color = SmileError,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(32.dp))
            }

            Button(
                onClick = {
                    if (canProceed) {
                        showValidationError = false
                        onNext()
                    } else {
                        showValidationError = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                shape = SmileShapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canProceed) SmileBlue else NeutralGray400,
                    contentColor = Color.White
                )
            ) {
                Text("Proceed to Survey", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
            }
            
            Spacer(Modifier.height(40.dp))
        }
    }
}
