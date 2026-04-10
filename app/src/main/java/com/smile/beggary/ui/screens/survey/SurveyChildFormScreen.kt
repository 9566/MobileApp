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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smile.beggary.ui.theme.*
import com.smile.beggary.ui.components.*
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * 🏛️ BRD Child (CNCP) Survey: Sections B – I
 * B: Beggary Info (Q13–Q22)
 * C: Education & Social (Q23–Q25)
 * D: Financial (Q26–Q27)
 * E: Family (Q28–Q28.1)
 * F: Rehabilitation (Q29–Q31)
 * G: Aspirations (Q32–Q33.1)
 * H: Social Entitlements (Q34)
 * I: Counselling/Custody (Q35–Q35.1)
 */
private fun toggleExclusive(current: Set<String>, toggled: String): Set<String> {
    val isExclusive = toggled.lowercase().contains("none") || toggled.lowercase().contains("not applicable")
    return if (current.contains(toggled)) {
        current - toggled
    } else {
        if (isExclusive) {
            setOf(toggled)
        } else {
            current.filter { !it.lowercase().contains("none") && !it.lowercase().contains("not applicable") }.toSet() + toggled
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SurveyChildFormScreen(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: SurveyViewModel = hiltViewModel()
) {
    // ── Section B (Child) ──
    val beggaryFactors by viewModel.beggaryFactors.collectAsState()
    val otherBeggaryFactor by viewModel.otherBeggaryFactor.collectAsState()
    val separationReason by viewModel.separationReason.collectAsState()
    val otherSeparationReason by viewModel.otherSeparationReason.collectAsState()
    val controllerName by viewModel.controllerName.collectAsState()
    val yearsInBeggary by viewModel.yearsInBeggary.collectAsState()
    val beggaryLocations by viewModel.beggaryLocations.collectAsState()
    val payForPlace by viewModel.payForPlace.collectAsState()
    val hasOtherIncome by viewModel.hasOtherIncome.collectAsState()
    val alternateIncomeTypes by viewModel.alternateIncomeTypes.collectAsState()
    val dailyEarnings by viewModel.dailyEarnings.collectAsState()
    val averageDailyHours by viewModel.averageDailyHours.collectAsState()
    val solicitationMethod by viewModel.solicitationMethod.collectAsState()
    val otherSolicitationMethod by viewModel.otherSolicitationMethod.collectAsState()
    val expenditurePurpose by viewModel.expenditurePurpose.collectAsState()
    val otherExpenditurePurpose by viewModel.otherExpenditurePurpose.collectAsState()
    val averageExpenditure by viewModel.averageExpenditure.collectAsState()
    val voluntaryBegging by viewModel.voluntaryBegging.collectAsState()
    val forcedByWhom by viewModel.forcedByWhom.collectAsState()
    val guardianName by viewModel.guardianName.collectAsState()
    val guardianMobile by viewModel.guardianMobile.collectAsState()
    val guardianAddress by viewModel.guardianAddress.collectAsState()
    val otherBeggaryLocation by viewModel.otherBeggaryLocation.collectAsState()
    val otherAlternateIncome by viewModel.otherAlternateIncome.collectAsState()

    // ── Section C ──
    val educationStatus by viewModel.educationStatus.collectAsState()
    val dropoutReason by viewModel.dropoutReason.collectAsState()
    val otherDropoutReason by viewModel.otherDropoutReason.collectAsState()
    val religion by viewModel.religion.collectAsState()
    val otherReligion by viewModel.otherReligion.collectAsState()
    val socialCategory by viewModel.socialCategory.collectAsState()
    val otherSocialCategory by viewModel.otherSocialCategory.collectAsState()

    // ── Section D ──
    val hasBankAccount by viewModel.hasBankAccount.collectAsState()
    val bankName by viewModel.bankName.collectAsState()
    val bankAccountNo by viewModel.bankAccountNo.collectAsState()
    val ifscCode by viewModel.ifscCode.collectAsState()
    val nameOfAccountHolder by viewModel.nameOfAccountHolder.collectAsState()
    val accountType by viewModel.accountType.collectAsState()
    val branchName by viewModel.branchName.collectAsState()
    val isAccountLinkedWithAadhaarMobile by viewModel.isAccountLinkedWithAadhaarMobile.collectAsState()
    val bankPassbookUri by viewModel.bankPassbookUri.collectAsState()

    // ── Section E ──
    val sibilingCount by viewModel.sibilingCount.collectAsState()

    // ── Section F ──
    val accessedRehab by viewModel.accessedRehab.collectAsState()
    val rehabilitationSupport by viewModel.rehabilitationSupport.collectAsState()
    val rehabFacilitator by viewModel.rehabFacilitator.collectAsState()
    val otherRehabFacilitator by viewModel.otherRehabFacilitator.collectAsState()
    val rehabExperience by viewModel.rehabExperience.collectAsState()
    val otherRehabExperience by viewModel.otherRehabExperience.collectAsState()
    val otherRehabSupport by viewModel.otherRehabSupport.collectAsState()

    // ── Section G ──
    val schoolEnrolled by viewModel.schoolEnrolled.collectAsState()
    val childEducationSupport by viewModel.childEducationSupport.collectAsState()
    val otherChildEducationSupport by viewModel.otherChildEducationSupport.collectAsState()
    val skillTrainingChoices by viewModel.skillTrainingChoices.collectAsState()
    val otherSkillTraining by viewModel.otherSkillTraining.collectAsState()
    val wantToLeaveBegging by viewModel.wantToLeaveBegging.collectAsState()
    val leaveBeggingReason by viewModel.leaveBeggingReason.collectAsState()

    // ── Section H ──
    val socialEntitlements by viewModel.socialEntitlements.collectAsState()
    val otherSocialEntitlement by viewModel.otherSocialEntitlement.collectAsState()
    val familyMembersPresent by viewModel.familyMembersPresent.collectAsState()
    val otherFamilyMembersPresent by viewModel.otherFamilyMembersPresent.collectAsState()

    // ── Section I ──
    val counselledOrCustody by viewModel.counselledOrCustody.collectAsState()
    val custodyAuthorities by viewModel.custodyAuthorities.collectAsState()
    val otherCustodyAuthority by viewModel.otherCustodyAuthority.collectAsState()

    // ── Disability ──
    val hasDisability by viewModel.hasDisability.collectAsState()
    val disabilityType by viewModel.disabilityType.collectAsState()
    val otherDisabilityType by viewModel.otherDisabilityType.collectAsState()

    // ═══════════ CHILD BRD OPTION LISTS ═══════════

    // Child Factors Q13 (a-m)
    val childFactorsOptions = listOf(
        "a. Family is involved in begging",
        "b. Lack of any source of income",
        "c. Loss of parent or primary care giver",
        "d. Forced by extended family member that I stay with",
        "e. Mother/father is a drug addict",
        "f. Mother/Father is mentally unfit to earn a living",
        "g. Abandoned by family due to physical disability or health conditions",
        "h. Abandoned by family due to mental disability",
        "i. Exploitation by organized begging networks or intermediaries",
        "j. Separated or lost contact with family",
        "k. Trafficked and abducted from another place for begging",
        "l. Intentional injury or amputated for forced begging by traffickers",
        "m. Other (Specify)"
    )

    // Child How separated Q13.1 (a-i)
    val separationOptions = listOf(
        "a) Lost in a public place (mela, railway station, market, etc.)",
        "b) Separated during migration",
        "c) Separated during disaster/emergency",
        "d) Ran away due to abuse or violence at home",
        "e) Ran away due to forced labor/child marriage pressure",
        "f) Ran away due to family conflict or neglect",
        "g) Trafficked for labor",
        "h) Trafficked for sexual exploitation",
        "i) Other (Specify)"
    )

    // Child Years in beggary (same ranges)
    val yearsOptions = listOf(
        "a) Less than 6 months",
        "b) 6 months to 2 years",
        "c) 2 years to 5 years",
        "d) 5 years to 10 years",
        "e) 10 years or more"
    )

    // Child Places of begging Q15 (a-o)
    val placesOptions = listOf(
        "a) Traffic Signals",
        "b) Religious Places (Temple, Mosque, Gurudwara, shrines)",
        "c) Under-Bridge/Fly-overs/Surveys",
        "d) Bus Stop",
        "e) Railway Station",
        "f) Red Light area",
        "g) Metro Station",
        "h) Street/Footpath",
        "i) Tourist Places",
        "k) Residential areas",
        "l) Markets",
        "m) Malls",
        "n) In bus/Trains",
        "o) Other (Specify)"
    )

    // Child Alt income Q17.1 (a-c)
    val childAltIncomeOptions = listOf(
        "a) Daily wage labor at shop, restaurants, vending etc.",
        "b) waste picking on street, dumpsite etc.",
        "c) Other (Specify)"
    )

    // Daily earnings
    val earningsOptions = listOf(
        "a. Less than Rs 100",
        "b. Rs 101 – 250",
        "c. Rs 251 – 500",
        "d. More than Rs 500"
    )

    // Hours spent Q19 (d-f)
    val hoursOptions = listOf(
        "d) 0-4 Hours",
        "e) 4-8 Hours",
        "f) More than 8 hours"
    )

    // Solicitation method Q20 (a-n)
    val solicitationOptions = listOf(
        "a)By verbally requesting alms",
        "b) By showing physical injury or wounds caused by trafficker",
        "c) By displaying physical disability",
        "d) By sitting or lying in a public place",
        "e) By carrying children",
        "f) By performing (singing, dancing, playing musical instruments, acting)",
        "g) By using religious symbols or chants",
        "h) By displaying written messages or placards",
        "i) By seeking alms near religious places",
        "j) By seeking alms at traffic signals or busy public places",
        "k) By accompanying another person or group",
        "l) Under direction or control of another person",
        "m) by selling items such as pens",
        "n) Other (Specify)"
    )

    // Child Expenditure purpose Q21 (8 options)
    val childExpenditureOptions = listOf(
        "Food and daily meals",
        "Clothing and footwear",
        "Shelter / rent / sleeping arrangements",
        "Healthcare and medicines",
        "Substance use (alcohol, tobacco, etc.)",
        "Giving money to family members or dependents",
        "Payments to intermediaries / traffickers",
        "Other (Specify)"
    )

    // Daily expenditure
    val dailyExpenditureOptions = listOf(
        "a) Less than ₹50",
        "b) ₹50 – ₹100",
        "c) ₹101 – ₹200",
        "d) ₹201 – ₹300",
        "e) More than ₹300"
    )

    // Education
    val educationOptions = listOf(
        "a. Not Literate",
        "b. Functional Literacy",
        "c. Class 1-5",
        "d. Class 6-10",
        "e. Class 11-12",
        "f. Above Class 12",
        "g. Drop out"
    )
    val dropoutOptions = listOf(
        "a) Financial constraints / poverty",
        "b) Need to earn income (begging, street work, daily wage work)",
        "c) Migration / homelessness / living on streets",
        "d) Family issues (death of parent, separation, domestic problems)",
        "e) Illness or disability (self or family member)",
        "f) Separated or lost contact from parents",
        "g) Exploitation by organised begging networks or intermediaries",
        "h) Other (Specify)"
    )
    val religionOptions = listOf("a)Hindu", "b) Muslim", "c) Christian", "d) Sikh", "g) Other (Specify)", "h) Prefer not to say")
    val socialCategoryOptions = listOf("a. General", "b. SC", "c. ST", "d. OBC", "e. Other (Specify)")
    val bankOptions = listOf("Yes", "No", "Yes, but currently details are not available")
    var bankAvailability by remember { mutableStateOf(if (hasBankAccount == true) "Yes" else if (hasBankAccount == false) "No" else "") }
    val accountTypeOptions = listOf("a.Saving Account", "b.Current Account")

    // Child E Family members present Q28.1 (a-e)
    val familyMemberOptions = listOf("a) Father", "b) Mother", "c) Brother", "d) Sister", "e) Other (Specify)")
    var selectedFamilyMembers by remember { mutableStateOf<Set<String>>(emptySet()) }

    // Child F: Rehab
    val rehabSupportOptions = listOf(
        "a) Shelter home / temporary accommodation",
        "b) Skill training programme",
        "c) Livelihood / employment support",
        "d) Financial assistance",
        "e) Health services",
        "f) Education & scholarship support (self/children)",
        "g) De-addiction services",
        "h) Other (Specify)"
    )
    val facilitatorOptions = listOf(
        "a) Urban Local Body (ULB)",
        "b) NGO / Civil Society Organization",
        "c) Police / Administration",
        "d) Social worker",
        "e) Self-initiated",
        "f) Not applicable"
    )
    val experienceOptions = listOf(
        "a) Satisfactory / Very helpful",
        "b) Partially helpful / Somewhat useful",
        "c) Not helpful / Poor experience",
        "d) Did not stay / Did not avail services",
        "e) Other (Specify)"
    )

    // Child Education support options Q33.1 (a-l)
    val childEducationSupportOptions = listOf(
        "a. Financial assistance (fees, stipend, scholarship)",
        "b. Free books, uniforms, and study materials",
        "c. Admission/re-enrolment support",
        "d. Bridge course / remedial classes",
        "e. Hostel / residential facility",
        "f. Mid-day meals / nutritional support",
        "g. Counselling and guidance",
        "h. Support for identity documents (Aadhaar, birth certificate, etc.)",
        "i. Transport facility",
        "j. Family livelihood support to reduce dependence on begging",
        "k. Vocational Courses",
        "l. Any other (please specify)"
    )

    // Child H: Social entitlements Q34
    val childEntitlementOptions = listOf(
        "Anganwadi",
        "National Child help line- 1098",
        "Pre-Matric Scholarship (MoSJE)",
        "Ayushman Bharat Pradhan Mantri Jan Arogya Yojana",
        "Pradhan Mantri Suraksha Bima Yojana (PMSBY)",
        "Pradhan Mantri Jeevan Jyoti Bima Yojana (PMJJBY)",
        "Pradhan Mantri Kaushalya Vikas Yojana",
        "None"
    )

    // Child I: Custody authorities Q35.1 (a-i)
    val authorityOptions = listOf(
        "a) Police",
        "b. Municipal Corporation / Urban Local Body officials",
        "c. Social Welfare Department officials",
        "d. District Administration (SDM / Collectorate officials)",
        "e. NGO / Civil Society Organization",
        "f. Child Welfare Committee (CWC) / Juvenile Justice authorities (if applicable)",
        "g. Shelter home / Rehabilitation centre staff",
        "h. Labour Department officials",
        "i. Any other authority/organisation, please specify:"
    )

    // Disability types
    val disabilityOptions = listOf(
        "Visual impairment", "Hearing impairment", "Locomotor disability",
        "Intellectual disability", "Mental illness", "Multiple disabilities",
        "Other (Specify)"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Child (CNCP) Survey: Sections B – I", style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = { viewModel.saveSurvey() }) {
                        Icon(Icons.Default.Save, contentDescription = "Save Draft", tint = Color.White)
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
            var showValidationError by remember { mutableStateOf(false) }

            SurveyProgressBar(currentStep = 3, totalSteps = 6, stepLabel = "Child CNCP Survey")

            // ═══════════════════════════════════════════════
            // SECTION B (Child): Information Related to Beggary
            // ═══════════════════════════════════════════════
            Text(
                "SECTION B: Information Related to Beggary",
                style = MaterialTheme.typography.headlineMedium,
                color = SmileBlue,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                fontWeight = FontWeight.ExtraBold
            )

            // Factors (child-specific, 13 options)
            SurveySection("13. Factors for engagement in the act of beggary?", "📊") {
                FlowRowChips(options = childFactorsOptions, selected = beggaryFactors, onToggle = { t ->
                    viewModel.onBeggaryFactorsChanged(if (beggaryFactors.contains(t)) beggaryFactors - t else beggaryFactors + t)
                })
                if (beggaryFactors.any { it.contains("Other (Specify)", ignoreCase = true) }) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherBeggaryFactor, onValueChange = viewModel::onOtherBeggaryFactorChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                }
            }

            // How separated (Q13.1) - If option 'j' (Separated/lost) selected
            if (beggaryFactors.any { it.startsWith("j.") }) {
                SurveySection("13.1 How were you separated from your family members?", "🔗") {
                    FlowRowChips(
                        options = separationOptions,
                        selected = if (separationReason.isNotEmpty()) setOf(separationReason) else emptySet(),
                        onToggle = { viewModel.onSeparationReasonChanged(if (it == separationReason) "" else it) }
                    )
                    if (separationReason.contains("Other (Specify)", ignoreCase = true)) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = otherSeparationReason, onValueChange = viewModel::onOtherSeparationReasonChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                    }
                }
            }

            // Guardian info (13.2) - If option 'g', 'h', 'j', or 'k' selected
            if (beggaryFactors.any { it.startsWith("g.") || it.startsWith("h.") || it.startsWith("j.") || it.startsWith("k.") }) {
                SurveySection("13.2 Guardian / Parent Contact", "📞") {
                    SmileTextField(value = guardianName, onValueChange = viewModel::onGuardianNameChanged, label = "a) Name of Parent / Guardian", icon = Icons.Default.Person)
                    Spacer(Modifier.height(8.dp))
                    SmileTextField(value = guardianMobile, onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) viewModel.onGuardianMobileChanged(it) }, label = "b) Mobile Number (10 digits)", icon = Icons.Default.Phone, keyboardType = KeyboardType.Phone)
                    Spacer(Modifier.height(8.dp))
                    SmileTextField(value = guardianAddress, onValueChange = viewModel::onGuardianAddressChanged, label = "c) Residential Address", icon = Icons.Default.Home)
                }
            }

            // Years in beggary
            SurveySection("14. Since how many years have you are engaged in the act of begging? *", "📅") {
                if (showValidationError && yearsInBeggary.isEmpty()) Text("Required*", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(
                    options = yearsOptions,
                    selected = if (yearsInBeggary.isNotEmpty()) setOf(yearsInBeggary) else emptySet(),
                    onToggle = { viewModel.onYearsInBeggaryChanged(it) }
                )
            }

            // Places of begging (child-specific)
            SurveySection("15. Places/Location of engaging in begging (Multiple Select) *", "📍") {
                if (showValidationError && beggaryLocations.isEmpty()) Text("Required*", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(options = placesOptions, selected = beggaryLocations, onToggle = { t ->
                    viewModel.onBeggaryLocationsChanged(toggleExclusive(beggaryLocations, t))
                })
                if (beggaryLocations.any { it.contains("Other (Specify)", ignoreCase = true) }) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherBeggaryLocation, onValueChange = viewModel::onOtherBeggaryLocationChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                }
            }

            // Pay for place
            SurveySection("16. Do you have to pay for the place where you beg?", "💰") {
                YesNoQuestion(null, payForPlace) { viewModel.onPayForPlaceChanged(it) }
            }

            // Other income (Q17 per BRD)
            SurveySection("17. Do you have any other source of income apart from begging? *", "💵") {
                if (showValidationError && hasOtherIncome == null) Text("Required*", color = SmileError, style = MaterialTheme.typography.labelMedium)
                YesNoQuestion(null, hasOtherIncome) { viewModel.onHasOtherIncomeChanged(it) }
                if (hasOtherIncome == true) {
                    Spacer(Modifier.height(12.dp))
                    Text("17.1 Please specify the type of alternate income generation:", style = MaterialTheme.typography.titleMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    FlowRowChips(options = childAltIncomeOptions, selected = alternateIncomeTypes, onToggle = { t ->
                        viewModel.onAlternateIncomeTypesChanged(toggleExclusive(alternateIncomeTypes, t))
                    })
                    if (alternateIncomeTypes.any { it.contains("Other (Specify)", ignoreCase = true) }) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = otherAlternateIncome, onValueChange = viewModel::onOtherAlternateIncomeChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                    }
                }
            }

            // Daily earnings (Q18 per BRD)
            SurveySection("18. How much do you earn per day from act of Begging? *", "🪙") {
                if (showValidationError && dailyEarnings.isEmpty()) Text("Required*", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(
                    options = earningsOptions,
                    selected = if (dailyEarnings.isNotEmpty()) setOf(dailyEarnings) else emptySet(),
                    onToggle = { viewModel.onDailyEarningsChanged(it) }
                )
            }

            // Hours spent
            SurveySection("19. How many hours do you spend in the act of begging?", "⏱️") {
                FlowRowChips(
                    options = hoursOptions,
                    selected = if (averageDailyHours.isNotEmpty()) setOf(averageDailyHours) else emptySet(),
                    onToggle = { viewModel.onAverageDailyHoursChanged(if (it == averageDailyHours) "" else it) }
                )
            }

            // Solicitation method
            SurveySection("20. How do you usually solicit while begging?", "🙏") {
                FlowRowChips(options = solicitationOptions, selected = solicitationMethod, onToggle = { t ->
                    viewModel.onSolicitationMethodChanged(if (solicitationMethod.contains(t)) solicitationMethod - t else solicitationMethod + t)
                })
                if (solicitationMethod.any { it.contains("Other (Specify)", ignoreCase = true) }) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherSolicitationMethod, onValueChange = viewModel::onOtherSolicitationMethodChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                }
            }

            // Expenditure purpose (child-specific)
            SurveySection("21. Purpose of expenditure", "🛒") {
                FlowRowChips(options = childExpenditureOptions, selected = expenditurePurpose, onToggle = { t ->
                    viewModel.onExpenditurePurposeChanged(toggleExclusive(expenditurePurpose, t))
                })
                if (expenditurePurpose.any { it.contains("Other (Specify)", ignoreCase = true) }) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherExpenditurePurpose, onValueChange = viewModel::onOtherExpenditurePurposeChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                }
            }

            // Daily expenditure (Q22)
            SurveySection("22. Approximate amount spent per day", "📉") {
                FlowRowChips(
                    options = dailyExpenditureOptions,
                    selected = if (averageExpenditure.isNotEmpty()) setOf(averageExpenditure) else emptySet(),
                    onToggle = { viewModel.onAverageExpenditureChanged(if (it == averageExpenditure) "" else it) }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            // ═══════════════════════════════════════════════
            // SECTION C (Child): Education & Social Profile
            // ═══════════════════════════════════════════════
            Text("SECTION C: Education & Social Profile", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("23. Educational Status *", "📚") {
                if (showValidationError && educationStatus.isEmpty()) Text("Required*", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(
                    options = educationOptions,
                    selected = if (educationStatus.isNotEmpty()) setOf(educationStatus) else emptySet(),
                    onToggle = { viewModel.onEducationStatusChanged(it) }
                )
                if (educationStatus == "Dropped out" || educationStatus == "g. Drop out") {
                    Spacer(Modifier.height(12.dp))
                    Text("Reason for dropout:", style = MaterialTheme.typography.titleMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    FlowRowChips(
                        options = dropoutOptions,
                        selected = if (dropoutReason.isNotEmpty()) setOf(dropoutReason) else emptySet(),
                        onToggle = { viewModel.onDropoutReasonChanged(it) }
                    )
                    if (dropoutReason.contains("Other (Specify)", ignoreCase = true)) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = otherDropoutReason, onValueChange = viewModel::onOtherDropoutReasonChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                    }
                }
            }

            SurveySection("24. What is your religion? *", "🛕") {
                if (showValidationError && religion.isEmpty()) Text("Required*", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(
                    options = religionOptions,
                    selected = if (religion.isNotEmpty()) setOf(religion) else emptySet(),
                    onToggle = { viewModel.onReligionChanged(it) }
                )
                if (religion.contains("Other (Specify)", ignoreCase = true)) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherReligion, onValueChange = viewModel::onOtherReligionChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                }
            }

            SurveySection("25. Social Background *", "🏛️") {
                if (showValidationError && socialCategory.isEmpty()) Text("Required*", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(
                    options = socialCategoryOptions,
                    selected = if (socialCategory.isNotEmpty()) setOf(socialCategory) else emptySet(),
                    onToggle = { viewModel.onSocialCategoryChanged(it) }
                )
                if (socialCategory.contains("Other (Specify)", ignoreCase = true)) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherSocialCategory, onValueChange = viewModel::onOtherSocialCategoryChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            // ═══════════════════════════════════════════════
            // SECTION D (Child): Financial Inclusion
            // ═══════════════════════════════════════════════
            Text("SECTION D: Financial Inclusion", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("26. Do you have a Bank account in your name?", "🏦") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    bankOptions.forEach { option ->
                        FilterChip(
                            selected = bankAvailability == option,
                            onClick = { 
                                val newVal = if (bankAvailability == option) "" else option
                                bankAvailability = newVal
                                viewModel.onHasBankAccountChanged(when (newVal) { "Yes" -> true; "No" -> false; else -> null })
                            },
                            label = { Text(option) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SmileBlue, selectedLabelColor = Color.White),
                            shape = SmileShapes.medium
                        )
                    }
                }
                if (bankAvailability == "Yes") {
                    Spacer(Modifier.height(16.dp))
                    SmileTextField(value = nameOfAccountHolder, onValueChange = viewModel::onNameOfAccountHolderChanged, label = "26.1 Name of Account Holder*", icon = Icons.Default.Person, isError = showValidationError && nameOfAccountHolder.isBlank(), errorMessage = if(showValidationError && nameOfAccountHolder.isBlank()) "Required" else null)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("26.2 Type of Account ")
                            withStyle(SpanStyle(color = SmileError)) { append("*") }
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    if (showValidationError && accountType.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                    FlowRowChips(options = listOf("a) Saving Account", "b) Current Account"), selected = if (accountType.isNotEmpty()) setOf(accountType) else emptySet(), onToggle = { viewModel.onAccountTypeChanged(it) })
                    Spacer(Modifier.height(10.dp))
                    SmileTextField(value = bankAccountNo, onValueChange = viewModel::onBankAccountNoChanged, label = "26.3 Account Number*", icon = Icons.Default.Numbers, keyboardType = KeyboardType.Number, isError = showValidationError && bankAccountNo.isBlank(), errorMessage = if(showValidationError && bankAccountNo.isBlank()) "Required" else null)
                    Spacer(Modifier.height(10.dp))
                    SmileTextField(value = bankName, onValueChange = viewModel::onBankNameChanged, label = "26.4 Name of Bank*", icon = Icons.Default.AccountBalance, isError = showValidationError && bankName.isBlank(), errorMessage = if(showValidationError && bankName.isBlank()) "Required" else null)
                    Spacer(Modifier.height(10.dp))
                    SmileTextField(value = branchName, onValueChange = viewModel::onBranchNameChanged, label = "26.5 Branch Name*", icon = Icons.Default.Domain, isError = showValidationError && branchName.isBlank(), errorMessage = if(showValidationError && branchName.isBlank()) "Required" else null)
                    Spacer(Modifier.height(10.dp))
                    SmileTextField(value = ifscCode, onValueChange = viewModel::onIfscCodeChanged, label = "26.6 IFSC Code*", icon = Icons.Default.Code, isError = showValidationError && ifscCode.isBlank(), errorMessage = if(showValidationError && ifscCode.isBlank()) "Required" else null)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("26.7 Photo of first page of the bank passbook ")
                            withStyle(SpanStyle(color = SmileError)) { append("*") }
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = SmileBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    if (showValidationError && bankPassbookUri == null) Text("Image Upload Required*", color = SmileError, style = MaterialTheme.typography.labelMedium)
                    MediaCaptureButton(
                        label = "Capture Bank Passbook",
                        uri = bankPassbookUri,
                        icon = Icons.Default.CameraAlt,
                        onCaptured = { viewModel.onBankPassbookCaptured(it) }
                    )
                }

            }

            SurveySection("27. Is your Bank Account linked with Aadhaar and Mobile?", "📱") {
                YesNoQuestion(null, isAccountLinkedWithAadhaarMobile) { viewModel.onIsAccountLinkedWithAadhaarMobileChanged(it) }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            // ═══════════════════════════════════════════════
            // SECTION E (Child): Family Information
            // ═══════════════════════════════════════════════
            Text("SECTION E: Family Information", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("28. How many family members do you have?", "👨‍👩‍👧‍👦") {
                SmileTextField(value = sibilingCount, onValueChange = viewModel::onSibilingCountChanged, label = "Number of Family Members", icon = Icons.Default.Groups, keyboardType = KeyboardType.Number)

                Spacer(Modifier.height(16.dp))
                Text("28.1. Please specify the members of your immediate family. *", style = MaterialTheme.typography.titleMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                FlowRowChips(options = familyMemberOptions, selected = familyMembersPresent, onToggle = { t ->
                    viewModel.onFamilyMembersPresentChanged(if (familyMembersPresent.contains(t)) familyMembersPresent - t else familyMembersPresent + t)
                })
                if (familyMembersPresent.any { it.contains("Other (Specify)", ignoreCase = true) }) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherFamilyMembersPresent, onValueChange = viewModel::onOtherFamilyMembersPresentChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            // ═══════════════════════════════════════════════
            // SECTION F (Child): Rehabilitation Linkages
            // ═══════════════════════════════════════════════
            Text("SECTION F: Rehabilitation Linkages", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("29. Have you ever accessed any rehabilitation benefits?", "🏥") {
                YesNoQuestion(null, accessedRehab) { viewModel.onAccessedRehabChanged(it) }
                if (accessedRehab == true) {
                    Spacer(Modifier.height(12.dp))
                    Text("29.1 What type of rehabilitation support were you linked to?", style = MaterialTheme.typography.titleMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    FlowRowChips(options = rehabSupportOptions, selected = rehabilitationSupport, onToggle = { t ->
                        viewModel.onRehabilitationChoicesChanged(if (rehabilitationSupport.contains(t)) rehabilitationSupport - t else rehabilitationSupport + t)
                    })
                    if (rehabilitationSupport.any { it.contains("Other (Specify)", ignoreCase = true) }) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = otherRehabSupport, onValueChange = viewModel::onOtherRehabSupportChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                    }
                }
            }

            if (accessedRehab == true) {
                SurveySection("30. Who facilitated or referred you for rehabilitation support?", "🤝") {
                    FlowRowChips(
                        options = facilitatorOptions,
                        selected = if (rehabFacilitator.isNotEmpty()) setOf(rehabFacilitator) else emptySet(),
                        onToggle = { viewModel.onRehabFacilitatorChanged(if (it == rehabFacilitator) "" else it) }
                    )
                }
                SurveySection("31. What was your experience of the rehabilitation center?", "📋") {
                    FlowRowChips(
                        options = experienceOptions,
                        selected = if (rehabExperience.isNotEmpty()) setOf(rehabExperience) else emptySet(),
                        onToggle = { viewModel.onRehabExperienceChanged(if (it == rehabExperience) "" else it) }
                    )
                    if (rehabExperience.contains("Other (Specify)", ignoreCase = true)) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = otherRehabExperience, onValueChange = viewModel::onOtherRehabExperienceChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            // ═══════════════════════════════════════════════
            // SECTION G (Child): Aspirations
            // ═══════════════════════════════════════════════
            Text("SECTION G: Aspiration related to skill development and livelihood", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("32. Do you want to leave begging?", "🌱") {
                YesNoQuestion(null, wantToLeaveBegging) { viewModel.onWantToLeaveBeggingChanged(it) }
                if (wantToLeaveBegging == false) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = leaveBeggingReason, onValueChange = viewModel::onLeaveBeggingReasonChanged, label = "Reason", icon = Icons.Default.Edit)
                }
            }

            SurveySection("33. Do you wish to continue education instead of engaging in begging?", "🎓") {
                YesNoQuestion(null, schoolEnrolled) { viewModel.onSchoolEnrolledChanged(it) }
                if (schoolEnrolled == true) {
                    Spacer(Modifier.height(12.dp))
                    Text("33.1 What support do you need?", style = MaterialTheme.typography.titleMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    FlowRowChips(
                        options = childEducationSupportOptions,
                        selected = childEducationSupport,
                        onToggle = { t ->
                            viewModel.onEducationSupportChanged(if (childEducationSupport.contains(t)) childEducationSupport - t else childEducationSupport + t)
                        }
                    )
                    if (childEducationSupport.contains("k. Vocational Courses")) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            buildAnnotatedString {
                                append("Please select from given vocational choices ")
                                withStyle(SpanStyle(color = SmileError)) { append("*") }
                            },
                            style = MaterialTheme.typography.titleMedium, color = SmileBlue
                        )
                        if (showValidationError && skillTrainingChoices.isEmpty()) {
                            Text("Required when Vocational Courses is selected", color = SmileError, style = MaterialTheme.typography.labelMedium)
                        }
                        Spacer(Modifier.height(8.dp))
                        val vocationalChoices = listOf(
                            "a) Handicraft papermaking", "b) Bamboo work", "c) Plastic recycling operator",
                            "d) Plastic waste recycling and processing", "e) Telecom E-waste Handler", "f) Gardener",
                            "g) Beekeeping", "h) Mushroom cultivation", "i) Elderly care/gerontology", "j) Hair dresser",
                            "k) Street food vendor-standalone", "l) Soap making", "m) Masonry/Construction",
                            "n) Housekeeping", "o) Security Guard", "p) Other"
                        )
                        FlowRowChips(options = vocationalChoices, selected = skillTrainingChoices, onToggle = { t ->
                            viewModel.onSkillChoicesChanged(if (skillTrainingChoices.contains(t)) skillTrainingChoices - t else skillTrainingChoices + t)
                        })
                        // "p) Other" triggers specify text field
                        if (skillTrainingChoices.any { it.contains("p) Other", ignoreCase = true) }) {
                            Spacer(Modifier.height(12.dp))
                            SmileTextField(value = otherSkillTraining, onValueChange = viewModel::onOtherSkillChoicesChanged, label = "Others, specify", icon = Icons.Default.Edit)
                        }
                    }
                    // "l. Any other" triggers specify text field
                    if (childEducationSupport.any { it.contains("Any other", ignoreCase = true) }) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = otherChildEducationSupport, onValueChange = viewModel::onOtherEducationSupportChanged, label = "Any other, please specify", icon = Icons.Default.Edit)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            // ═══════════════════════════════════════════════
            // SECTION H (Child): Social Entitlements
            // ═══════════════════════════════════════════════
            Text("SECTION H: Information related to Access to Social entitlements", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("34. Are you covered/aware of any of the following schemes? *", "🏛️") {
                if (showValidationError && socialEntitlements.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                // TC-36: "None" is mutually exclusive with all scheme options
                val onEntitlementToggle: (String) -> Unit = { t ->
                    val noneOption = "None"
                    val updated = when {
                        socialEntitlements.contains(t) -> socialEntitlements - t
                        t == noneOption -> setOf(t)
                        else -> socialEntitlements.filter { it != noneOption }.toSet() + t
                    }
                    viewModel.onSocialEntitlementsChanged(updated)
                }
                Text("Child Care and Protection", style = MaterialTheme.typography.titleSmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                FlowRowChips(options = listOf("Anganwadi", "National Child help line- 1098"), selected = socialEntitlements, onToggle = onEntitlementToggle)
                Spacer(Modifier.height(8.dp))
                Text("Education Support", style = MaterialTheme.typography.titleSmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                FlowRowChips(options = listOf("Pre-Matric Scholarship (MoSJE)"), selected = socialEntitlements, onToggle = onEntitlementToggle)
                Spacer(Modifier.height(8.dp))
                Text("Healthcare Schemes", style = MaterialTheme.typography.titleSmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                FlowRowChips(options = listOf("Ayushman Bharat Pradhan Mantri Jan Arogya Yojana"), selected = socialEntitlements, onToggle = onEntitlementToggle)
                Spacer(Modifier.height(8.dp))
                Text("Social Security and Insurance Schemes", style = MaterialTheme.typography.titleSmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                FlowRowChips(options = listOf("Pradhan Mantri Suraksha Bima Yojana (PMSBY)", "Pradhan Mantri Jeevan Jyoti Bima Yojana (PMJJBY)"), selected = socialEntitlements, onToggle = onEntitlementToggle)
                Spacer(Modifier.height(8.dp))
                Text("Employment and Skill Development Schemes", style = MaterialTheme.typography.titleSmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                FlowRowChips(options = listOf("Pradhan Mantri Kaushalya Vikas Yojana"), selected = socialEntitlements, onToggle = onEntitlementToggle)
                Spacer(Modifier.height(8.dp))
                FlowRowChips(options = listOf("None"), selected = socialEntitlements, onToggle = onEntitlementToggle)
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            // ═══════════════════════════════════════════════
            // SECTION I (Child): Counselling / Custody
            // ═══════════════════════════════════════════════
            Text("SECTION I: Information related to counselling/Custody", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("35. Have you ever been counselled or taken into custody by any authority in relation to begging?", "⚖️") {
                YesNoQuestion(null, counselledOrCustody) { viewModel.onCounselledOrCustodyChanged(it) }
                if (counselledOrCustody == true) {
                    Spacer(Modifier.height(12.dp))
                    Text("35.1 Which authority/organization was involved?", style = MaterialTheme.typography.titleMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    FlowRowChips(options = authorityOptions, selected = custodyAuthorities, onToggle = { t ->
                        viewModel.onCustodyAuthoritiesChanged(toggleExclusive(custodyAuthorities, t))
                    })
                    if (custodyAuthorities.any { it.contains("Any other authority", ignoreCase = true) }) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = otherCustodyAuthority, onValueChange = viewModel::onOtherCustodyAuthorityChanged, label = "Other (Specify)", icon = Icons.Default.Edit)
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            val isMandatoryComplete = yearsInBeggary.isNotEmpty()       // Q14 *
                && beggaryLocations.isNotEmpty()                          // Q15 *
                && hasOtherIncome != null                                 // Q17 *
                && dailyEarnings.isNotEmpty()                             // Q18 *
                && educationStatus.isNotEmpty()                           // Q23 *
                && religion.isNotEmpty()                                  // Q24 *
                && socialCategory.isNotEmpty()                            // Q25 *
                && (bankAvailability != "Yes" || (
                    nameOfAccountHolder.isNotBlank() &&
                    accountType.isNotEmpty() &&
                    bankAccountNo.isNotBlank() &&
                    bankName.isNotBlank() &&
                    branchName.isNotBlank() &&
                    ifscCode.isNotBlank() &&
                    bankPassbookUri != null
                ))
                && socialEntitlements.isNotEmpty()                        // Q34 *
                // If k. Vocational Courses selected in Q34.1, sub-choices are mandatory
                && (!childEducationSupport.contains("k. Vocational Courses") || skillTrainingChoices.isNotEmpty())
                // Q13,Q16,Q19,Q20,Q21,Q22,Q26,Q27,Q28,Q29,Q30,Q31,Q32,Q33,Q35 — NOT mandatory per BRD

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
                    onClick = {
                        if (isMandatoryComplete) {
                            showValidationError = false
                            onNext()
                        } else {
                            showValidationError = true
                        }
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = SmileShapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = if (isMandatoryComplete) SmileBlue else NeutralGray400)
                ) {
                    Text("Photo Capture", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White)
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}
