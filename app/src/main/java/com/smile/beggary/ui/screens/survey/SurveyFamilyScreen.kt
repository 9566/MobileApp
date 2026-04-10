package com.smile.beggary.ui.screens.survey

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*
import com.smile.beggary.ui.components.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.smile.beggary.model.FamilyMember

/**
 * 🏛️ BRD Section F (Adult): Family Information
 * Marital Status
 * Number of Family Members
 * Family Member Details (Name, DOB, Aadhaar, Relation, Begging involvement, School status)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SurveyFamilyScreen(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: SurveyViewModel = hiltViewModel()
) {
    val familyMembers by viewModel.familyMembers.collectAsState()
    val maritalStatus by viewModel.maritalStatus.collectAsState()
    val otherMaritalStatus by viewModel.otherMaritalStatus.collectAsState()
    var familySize by remember { mutableStateOf("") }

    // BRD Marital status options (a-d)
    val maritalOptions = listOf("a) Married", "b) Single", "c) Widowed", "d) Divorced")

    val relations = listOf(
        "a. Father ", "b. Mother ", "c. Son ", "d. Daughter ", 
        "e. Wife ", "f. Husband ", "g. Brother", "h. Sister", "i. Others"
    )
    
    val educationLevels = listOf("a. Anganwadi", "b. Class 1-5 ", "c. Class 6-10", "d. Class 11-12", "e. Above Class 12")
    val highestEducationLevels = listOf("a. Anganwadi", "b. Class 1-5 ", "c. Class 6-10", "d. Class 11-12", "e. Above Class 12", "f. Never went to school")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Section F: Family Information", style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = { viewModel.saveSurvey() }) {
                        Icon(Icons.Default.Save, "Save Draft", tint = Color.White)
                    }
                },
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
            SurveyProgressBar(currentStep = 4, totalSteps = 7, stepLabel = "Family Information")

            // ═══════════════════════════════════════════════
            // Marital Status (Single-select)
            // ═══════════════════════════════════════════════
            SurveySection("27. Marital Status *", "💍") {
                FlowRowChips(
                    options = maritalOptions,
                    selected = if (maritalStatus.isNotEmpty()) setOf(maritalStatus) else emptySet(),
                    onToggle = { viewModel.onMaritalStatusChanged(it) }
                )
                if (maritalStatus == "Other") {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(
                        value = otherMaritalStatus,
                        onValueChange = viewModel::onOtherMaritalStatusChanged,
                        label = "Specify Other",
                        icon = Icons.Default.Edit
                    )
                }
            }

            // ═══════════════════════════════════════════════
            // 28. How many family members?
            // ═══════════════════════════════════════════════
            SurveySection("28 How many family members do you have? *", "🏘️") {
                Text("(Please do not include the respondent when answering this question)", style = MaterialTheme.typography.bodySmall)
                SmileTextField(
                    value = familySize,
                    onValueChange = { if (it.isEmpty() || it.all { c -> c.isDigit() }) familySize = it },
                    label = "Total Household Count",
                    icon = Icons.Default.Groups,
                    keyboardType = KeyboardType.Number
                )
            }

            // ═══════════════════════════════════════════════
            // 8.1. Family Composition (Household Register)
            // ═══════════════════════════════════════════════
            SurveySection("29 Details of family members (including Aadhaar) *", "👪") {
                Text(
                    "FOR EACH FAMILY MEMBER, PLEASE ENTER THE FOLLOWING DETAILS (Q29)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(16.dp))

                familyMembers.forEachIndexed { index, member ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        shape = SmileShapes.medium,
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, NeutralGray100),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Header with member number and delete
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(32.dp).clip(CircleShape).background(SmileBlueMuted),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${index + 1}", style = MaterialTheme.typography.labelLarge, color = SmileBlue, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text("Family Member ${index + 1}", style = MaterialTheme.typography.titleMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                                }
                                if (familyMembers.size > 1) {
                                    IconButton(onClick = { viewModel.removeFamilyMember(index) }) {
                                        Icon(Icons.Default.Delete, "Remove", tint = SmileError)
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            // Name
                            SmileTextField(
                                value = member.name,
                                onValueChange = { viewModel.updateFamilyMember(index, member.copy(name = it)) },
                                label = "29.1 Name of the immediate family member *",
                                icon = Icons.Default.Person
                            )

                            Spacer(Modifier.height(10.dp))

                            // Date of Birth / Age
                            SmileDatePickerField(
                                value = member.dateOfBirth,
                                onValueChange = { viewModel.updateFamilyMember(index, member.copy(dateOfBirth = it)) },
                                label = "29.2 Date of Birth *",
                                icon = Icons.Default.Cake
                            )

                            Spacer(Modifier.height(10.dp))

                            // Aadhaar
                            SmileTextField(
                                value = member.aadhaar,
                                onValueChange = { if (it.length <= 12 && it.all { c -> c.isDigit() }) viewModel.updateFamilyMember(index, member.copy(aadhaar = it)) },
                                label = "29.3 Aadhaar No.",
                                icon = Icons.Default.CreditCard,
                                keyboardType = KeyboardType.Number
                            )

                            Spacer(Modifier.height(10.dp))

                            // Relation
                            Text("29.5 Relationship with the Respondent:", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                relations.forEach { rel ->
                                    FilterChip(
                                        selected = member.relation == rel,
                                        onClick = { viewModel.updateFamilyMember(index, member.copy(relation = rel)) },
                                        label = { Text(rel, style = MaterialTheme.typography.labelMedium) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SmileBlue,
                                            selectedLabelColor = Color.White
                                        ),
                                        shape = SmileShapes.small
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            // Involved in begging?
                            YesNoQuestion(
                                "29.4 Are they also involved in the act of beggary?",
                                member.involvedInBegging
                            ) { viewModel.updateFamilyMember(index, member.copy(involvedInBegging = it)) }

                             // School status (if Son/Daughter)
                            if (member.relation.contains("Son") || member.relation.contains("Daughter")) {
                                Spacer(Modifier.height(12.dp))
                                Text("29.6 Does your child go to school? *", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(6.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(true to "a. Yes", false to "b. No").forEach { (v, label) ->
                                        FilterChip(
                                            selected = member.goingToSchool == v,
                                            onClick = { viewModel.updateFamilyMember(index, member.copy(goingToSchool = v)) },
                                            label = { Text(label) },
                                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SmileBlue, selectedLabelColor = Color.White),
                                            shape = SmileShapes.medium
                                        )
                                    }
                                }

                                if (member.goingToSchool == true) {
                                    Spacer(Modifier.height(8.dp))
                                    Text("29.6.1 What level of education is your child currently in? *", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                    Spacer(Modifier.height(6.dp))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        educationLevels.forEach { level ->
                                            FilterChip(
                                                selected = member.educationLevel == level,
                                                onClick = { viewModel.updateFamilyMember(index, member.copy(educationLevel = level)) },
                                                label = { Text(level, style = MaterialTheme.typography.labelSmall) },
                                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SmileAccent, selectedLabelColor = Color.White),
                                                shape = SmileShapes.small
                                            )
                                        }
                                    }
                                } else if (member.goingToSchool == false) {
                                    Spacer(Modifier.height(8.dp))
                                    Text("29.6.2 What is the highest level of education your child has received? *", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                    Spacer(Modifier.height(6.dp))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        highestEducationLevels.forEach { level ->
                                            FilterChip(
                                                selected = member.educationLevel == level,
                                                onClick = { viewModel.updateFamilyMember(index, member.copy(educationLevel = level)) },
                                                label = { Text(level, style = MaterialTheme.typography.labelSmall) },
                                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SmileError, selectedLabelColor = Color.White),
                                                shape = SmileShapes.small
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                OutlinedButton(
                    onClick = { viewModel.addFamilyMember() },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = SmileShapes.medium,
                    border = BorderStroke(1.5.dp, SmileBlue)
                ) {
                    Icon(Icons.Default.PersonAdd, null, tint = SmileBlue)
                    Spacer(Modifier.width(12.dp))
                    Text("Add Family Member", color = SmileBlue, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(32.dp))

            // Navigation
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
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
                    onClick = onNext,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = SmileBlue)
                ) {
                    Text("Photo Capture", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}
