package com.smile.beggary.ui.screens.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*
import com.smile.beggary.ui.components.*
import com.smile.beggary.util.MasterData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IARegistrationScreen(
    onBack: () -> Unit,
    onSubmitSuccess: () -> Unit
) {
    var instituteType by remember { mutableStateOf("") }
    var instituteName by remember { mutableStateOf("") }
    var contactPerson by remember { mutableStateOf("") }
    var selectedState by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    // Validation error states
    var instituteTypeError by remember { mutableStateOf(false) }
    var instituteNameError by remember { mutableStateOf(false) }
    var contactPersonError by remember { mutableStateOf(false) }
    var stateError by remember { mutableStateOf(false) }
    var districtError by remember { mutableStateOf(false) }
    var mobileError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }
    var addressError by remember { mutableStateOf(false) }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    val states = MasterData.getStates()
    val districts = if (selectedState.isNotEmpty()) MasterData.getDistricts(selectedState) else emptyList()
    val instituteTypes = listOf("NGO", "Institute", "Agency")

    fun validate(): Boolean {
        instituteTypeError = instituteType.isEmpty()
        instituteNameError = instituteName.isBlank()
        contactPersonError = contactPerson.isBlank()
        stateError = selectedState.isEmpty()
        districtError = selectedDistrict.isEmpty()
        mobileError = mobile.length != 10 || !mobile.all { it.isDigit() }
        emailError = email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
        addressError = address.isBlank()
        return !instituteTypeError && !instituteNameError && !contactPersonError &&
                !stateError && !districtError && !mobileError && !emailError && !addressError
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            icon = { Icon(Icons.Default.CheckCircle, null, tint = SmileSuccess, modifier = Modifier.size(48.dp)) },
            title = {
                Text(
                    "Registration Submitted",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    "Your registration request has been submitted successfully. It will be reviewed and approved by the Manager. You will be notified once approved.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onSubmitSuccess()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue),
                    shape = SmileShapes.medium
                ) {
                    Text("OK", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            shape = SmileShapes.large,
            containerColor = SmileCardLight
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("IA Registration", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("Implementing Agency", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f))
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
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(SmileBlue, SmileBlueLight)))
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Column {
                    Text(
                        "Register as Implementing Agency",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Fill in the details below. Your registration will be sent for approval.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Registration Form
            SurveySection(title = "Agency Information", icon = "\uD83C\uDFE2") {
                // Type of Institute/Agency
                SmileDropdownField(
                    value = instituteType,
                    onValueChange = {
                        instituteType = it
                        instituteTypeError = false
                    },
                    label = "Type of Institute/Agency*",
                    options = instituteTypes,
                    icon = Icons.Default.Business,
                    isError = instituteTypeError,
                    errorMessage = if (instituteTypeError) "Please select institute type" else null
                )

                Spacer(Modifier.height(14.dp))

                // Name of Institution/Agency
                SmileTextField(
                    value = instituteName,
                    onValueChange = {
                        instituteName = it
                        instituteNameError = false
                    },
                    label = "Name of Institution/Agency*",
                    icon = Icons.Default.AccountBalance,
                    isError = instituteNameError,
                    errorMessage = if (instituteNameError) "Please enter institution name" else null
                )

                Spacer(Modifier.height(14.dp))

                // Contact Person Name
                SmileTextField(
                    value = contactPerson,
                    onValueChange = {
                        contactPerson = it
                        contactPersonError = false
                    },
                    label = "Contact Person Name*",
                    icon = Icons.Default.Person,
                    isError = contactPersonError,
                    errorMessage = if (contactPersonError) "Please enter contact person name" else null
                )
            }

            Spacer(Modifier.height(8.dp))

            SurveySection(title = "Location Details", icon = "\uD83D\uDCCD") {
                // State Dropdown
                SmileDropdownField(
                    value = selectedState,
                    onValueChange = {
                        selectedState = it
                        selectedDistrict = ""
                        stateError = false
                    },
                    label = "State*",
                    options = states,
                    icon = Icons.Default.Map,
                    isError = stateError,
                    errorMessage = if (stateError) "Please select state" else null
                )

                Spacer(Modifier.height(14.dp))

                // District Dropdown
                SmileDropdownField(
                    value = selectedDistrict,
                    onValueChange = {
                        selectedDistrict = it
                        districtError = false
                    },
                    label = "District*",
                    options = districts,
                    icon = Icons.Default.LocationCity,
                    isError = districtError,
                    errorMessage = if (districtError) "Please select district" else null
                )
            }

            Spacer(Modifier.height(8.dp))

            SurveySection(title = "Contact Information", icon = "\uD83D\uDCDE") {
                // Mobile Number
                SmileTextField(
                    value = mobile,
                    onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) { mobile = it; mobileError = false } },
                    label = "Mobile Number*",
                    icon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Number,
                    isError = mobileError,
                    errorMessage = if (mobileError) "Please enter valid 10-digit mobile number" else null
                )

                Spacer(Modifier.height(14.dp))

                // Email ID
                SmileTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = false
                    },
                    label = "Email ID*",
                    icon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email,
                    isError = emailError,
                    errorMessage = if (emailError) "Please enter valid email address" else null
                )

                Spacer(Modifier.height(14.dp))

                // Address (Multiline)
                SmileTextField(
                    value = address,
                    onValueChange = {
                        address = it
                        addressError = false
                    },
                    label = "Address*",
                    icon = Icons.Default.Home,
                    singleLine = false,
                    isError = addressError,
                    errorMessage = if (addressError) "Please enter address" else null
                )
            }

            Spacer(Modifier.height(24.dp))

            // Submit Button
            Button(
                onClick = {
                    if (validate()) {
                        isSubmitting = true
                        showSuccessDialog = true
                        isSubmitting = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                shape = SmileShapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = SmileBlue),
                enabled = !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.Send, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("SUBMIT REGISTRATION", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Info Note
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = SmileShapes.medium,
                colors = CardDefaults.cardColors(SmileBlueMuted)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = SmileBlue, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "After submission, your request will be reviewed by the Manager. Once approved, you can login using your Mobile Number and OTP.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SmileBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}
