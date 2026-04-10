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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*
import com.smile.beggary.ui.components.*
import com.smile.beggary.util.MasterData

data class SurveyorListItem(
    val sNo: Int,
    val name: String,
    val email: String,
    val mobile: String,
    val state: String,
    val district: String,
    val createdOn: String,
    val status: String = "ACTIVE" // ACTIVE, INACTIVE
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSurveyorScreen(
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedState by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf("") }
    var agencyName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var areaAssigned by remember { mutableStateOf("") }

    // Validation
    var nameError by remember { mutableStateOf(false) }
    var stateError by remember { mutableStateOf(false) }
    var districtError by remember { mutableStateOf(false) }
    var agencyNameError by remember { mutableStateOf(false) }
    var mobileError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }
    var areaAssignedError by remember { mutableStateOf(false) }

    var showSuccessMessage by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableIntStateOf(-1) }

    val states = MasterData.getStates()
    val districts = if (selectedState.isNotEmpty()) MasterData.getDistricts(selectedState) else emptyList()

    val surveyors = remember {
        mutableStateListOf(
            SurveyorListItem(1, "Amit Kumar", "amit@email.com", "9876543210", "Delhi", "New Delhi", "01/03/2026", "ACTIVE"),
            SurveyorListItem(2, "Priya Sharma", "priya@email.com", "9876543211", "Maharashtra", "Mumbai City", "05/03/2026", "ACTIVE"),
            SurveyorListItem(3, "Ravi Singh", "ravi@email.com", "9876543212", "Tamil Nadu", "Chennai", "10/03/2026", "ACTIVE"),
            SurveyorListItem(4, "Sunita Devi", "sunita@email.com", "9876543213", "West Bengal", "Kolkata", "15/03/2026", "INACTIVE"),
            SurveyorListItem(5, "Mohammad Ali", "ali@email.com", "9876543214", "Telangana", "Hyderabad", "20/03/2026", "ACTIVE"),
        )
    }

    val activeCount = surveyors.count { it.status == "ACTIVE" }
    val totalCount = surveyors.size

    fun validate(): Boolean {
        nameError = name.isBlank()
        stateError = selectedState.isEmpty()
        districtError = selectedDistrict.isEmpty()
        agencyNameError = agencyName.isBlank()
        mobileError = mobile.length != 10 || !mobile.all { it.isDigit() }
        emailError = email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
        areaAssignedError = areaAssigned.isBlank()
        return !nameError && !stateError && !districtError && !agencyNameError && !mobileError && !emailError && !areaAssignedError
    }

    // Confirmation dialog for adding surveyor
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            icon = { Icon(Icons.Default.PersonAdd, null, tint = SmileBlue, modifier = Modifier.size(40.dp)) },
            title = {
                Text(
                    if (editingIndex >= 0) "Update Surveyor" else "Add Surveyor",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = SmileBlue
                )
            },
            text = {
                Text(
                    if (editingIndex >= 0) "Are you sure you want to update this surveyor's details?"
                    else "The surveyor will be registered and can log in using their mobile number with OTP. An OTP will be sent to $mobile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editingIndex >= 0) {
                            surveyors[editingIndex] = surveyors[editingIndex].copy(
                                name = name,
                                email = email,
                                mobile = mobile,
                                state = selectedState,
                                district = selectedDistrict
                            )
                            editingIndex = -1
                        } else {
                            surveyors.add(
                                SurveyorListItem(
                                    sNo = surveyors.size + 1,
                                    name = name,
                                    email = email,
                                    mobile = mobile,
                                    state = selectedState,
                                    district = selectedDistrict,
                                    createdOn = "09/04/2026",
                                    status = "ACTIVE"
                                )
                            )
                        }
                        showConfirmDialog = false
                        showSuccessMessage = true
                        name = ""
                        selectedState = ""
                        selectedDistrict = ""
                        agencyName = ""
                        mobile = ""
                        email = ""
                        areaAssigned = ""
                    },
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue)
                ) {
                    Text("Confirm", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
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
                        Text("Add Surveyor", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("Register new field surveyor", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f))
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
            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f).height(70.dp),
                    shape = SmileShapes.medium,
                    colors = CardDefaults.cardColors(containerColor = SmileCardLight),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(totalCount.toString().padStart(2, '0'), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = SmileBlue)
                        Text("TOTAL", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontWeight = FontWeight.Bold)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f).height(70.dp),
                    shape = SmileShapes.medium,
                    colors = CardDefaults.cardColors(containerColor = SmileCardLight),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(activeCount.toString().padStart(2, '0'), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = SmileSuccess)
                        Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontWeight = FontWeight.Bold)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f).height(70.dp),
                    shape = SmileShapes.medium,
                    colors = CardDefaults.cardColors(containerColor = SmileCardLight),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text((totalCount - activeCount).toString().padStart(2, '0'), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = SmileError)
                        Text("INACTIVE", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Form Section
            SurveySection(title = "Surveyor Information", icon = "\uD83D\uDC64") {
                SmileTextField(value = name, onValueChange = { name = it; nameError = false }, label = "Name*", icon = Icons.Default.Person, isError = nameError, errorMessage = if (nameError) "Please enter name" else null)
                Spacer(Modifier.height(14.dp))
                SmileDropdownField(value = selectedState, onValueChange = { selectedState = it; selectedDistrict = ""; stateError = false }, label = "State*", options = states, icon = Icons.Default.Map, isError = stateError, errorMessage = if (stateError) "Please select state" else null)
                Spacer(Modifier.height(14.dp))
                SmileDropdownField(value = selectedDistrict, onValueChange = { selectedDistrict = it; districtError = false }, label = "District*", options = districts, icon = Icons.Default.LocationCity, isError = districtError, errorMessage = if (districtError) "Please select district" else null)
                Spacer(Modifier.height(14.dp))
                SmileTextField(value = agencyName, onValueChange = { agencyName = it; agencyNameError = false }, label = "Agency Name*", icon = Icons.Default.Business, isError = agencyNameError, errorMessage = if (agencyNameError) "Please enter agency name" else null)
                Spacer(Modifier.height(14.dp))
                SmileTextField(value = mobile, onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) { mobile = it; mobileError = false } }, label = "Mobile Number*", icon = Icons.Default.Phone, keyboardType = KeyboardType.Number, isError = mobileError, errorMessage = if (mobileError) "Please enter valid 10-digit mobile number" else null)
                Spacer(Modifier.height(14.dp))
                SmileTextField(value = email, onValueChange = { email = it; emailError = false }, label = "Email ID*", icon = Icons.Default.Email, keyboardType = KeyboardType.Email, isError = emailError, errorMessage = if (emailError) "Please enter valid email address" else null)
                Spacer(Modifier.height(14.dp))
                SmileTextField(value = areaAssigned, onValueChange = { areaAssigned = it; areaAssignedError = false }, label = "Area Assigned*", icon = Icons.Default.PinDrop, isError = areaAssignedError, errorMessage = if (areaAssignedError) "Please enter area assigned" else null)

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = { if (validate()) showConfirmDialog = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue)
                ) {
                    Icon(if (editingIndex >= 0) Icons.Default.Save else Icons.Default.PersonAdd, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (editingIndex >= 0) "UPDATE SURVEYOR" else "ADD SURVEYOR", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                }

                if (showSuccessMessage) {
                    Spacer(Modifier.height(8.dp))
                    Card(modifier = Modifier.fillMaxWidth(), shape = SmileShapes.small, colors = CardDefaults.cardColors(SmileSuccessLight)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, null, tint = SmileSuccess, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Surveyor registered successfully! OTP sent to their mobile.", style = MaterialTheme.typography.bodySmall, color = SmileSuccess, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Surveyor List
            Text("Registered Surveyors", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(12.dp))

            // Card-based list instead of table for better mobile UX
            surveyors.forEachIndexed { index, surveyor ->
                val (statusColor, statusBg) = if (surveyor.status == "ACTIVE") SmileSuccess to SmileSuccessLight else SmileError to SmileErrorLight

                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = SmileShapes.medium,
                    colors = CardDefaults.cardColors(containerColor = SmileCardLight),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(SmileInfoLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(surveyor.name.first().toString(), fontWeight = FontWeight.Bold, color = SmileBlue, fontSize = 18.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(surveyor.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("${surveyor.mobile} \u00B7 ${surveyor.state}, ${surveyor.district}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("Registered: ${surveyor.createdOn}", style = MaterialTheme.typography.labelSmall, color = TextHint)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(statusBg).padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(surveyor.status, style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row {
                                Icon(Icons.Default.Edit, "Edit", tint = SmileBlue, modifier = Modifier.size(20.dp).clickable {
                                    name = surveyor.name; email = surveyor.email; mobile = surveyor.mobile
                                    selectedState = surveyor.state; selectedDistrict = surveyor.district
                                    editingIndex = index; showSuccessMessage = false
                                })
                                Spacer(Modifier.width(12.dp))
                                Icon(Icons.Default.Delete, "Delete", tint = SmileError, modifier = Modifier.size(20.dp).clickable { surveyors.removeAt(index) })
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}
