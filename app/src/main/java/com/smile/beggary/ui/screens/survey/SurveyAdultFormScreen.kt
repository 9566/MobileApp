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
import androidx.compose.ui.text.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import com.smile.beggary.ui.theme.*
import com.smile.beggary.ui.components.*
import com.smile.beggary.model.FamilyMember
import com.smile.beggary.utils.AadhaarUtils
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * 🏛️ BRD Adult Survey: Sections C – J
 * C: Beggary Info (Q12–Q21)
 * D: Education & Social (Q22–Q24)
 * E: Financial Inclusion (Q25–Q26)
 * F: Family (Q27–Q29) → Separate Screen
 * G: Rehabilitation (Q30–Q32)
 * H: Aspirations (Q33–Q34.2)
 * I: Social Entitlements (Q35)
 * J: Counselling/Custody (Q36)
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
fun SurveyAdultFormScreen(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: SurveyViewModel = hiltViewModel()
) {
    // ── Section C ──
    val beggaryFactors by viewModel.beggaryFactors.collectAsState()
    val otherBeggaryFactor by viewModel.otherBeggaryFactor.collectAsState()
    val yearsInBeggary by viewModel.yearsInBeggary.collectAsState()
    val beggaryLocations by viewModel.beggaryLocations.collectAsState()
    val payForPlace by viewModel.payForPlace.collectAsState()
    val hasOtherIncome by viewModel.hasOtherIncome.collectAsState()
    val alternateIncomeTypes by viewModel.alternateIncomeTypes.collectAsState()
    val otherAlternateIncome by viewModel.otherAlternateIncome.collectAsState()
    val otherLivelihoodSupport by viewModel.otherLivelihoodSupport.collectAsState()
    val otherDropoutReason by viewModel.otherDropoutReason.collectAsState()
    val dailyEarnings by viewModel.dailyEarnings.collectAsState()
    val averageDailyHours by viewModel.averageDailyHours.collectAsState()
    val solicitationMethod by viewModel.solicitationMethod.collectAsState()
    val otherSolicitationMethod by viewModel.otherSolicitationMethod.collectAsState()
    val expenditurePurpose by viewModel.expenditurePurpose.collectAsState()
    val otherExpenditurePurpose by viewModel.otherExpenditurePurpose.collectAsState()
    val averageExpenditure by viewModel.averageExpenditure.collectAsState()

    // ── Section D ──
    val educationStatus by viewModel.educationStatus.collectAsState()
    val otherEducationStatus by viewModel.otherEducationStatus.collectAsState()
    val dropoutReason by viewModel.dropoutReason.collectAsState()
    val religion by viewModel.religion.collectAsState()
    val otherReligion by viewModel.otherReligion.collectAsState()
    val socialCategory by viewModel.socialCategory.collectAsState()
    val otherSocialCategory by viewModel.otherSocialCategory.collectAsState()

    // ── Section E ──
    val hasBankAccount by viewModel.hasBankAccount.collectAsState()
    val bankName by viewModel.bankName.collectAsState()
    val bankAccountNo by viewModel.bankAccountNo.collectAsState()
    val ifscCode by viewModel.ifscCode.collectAsState()
    val nameOfAccountHolder by viewModel.nameOfAccountHolder.collectAsState()
    val accountType by viewModel.accountType.collectAsState()
    val branchName by viewModel.branchName.collectAsState()
    val isAccountLinkedWithAadhaarMobile by viewModel.isAccountLinkedWithAadhaarMobile.collectAsState()
    val bankPassbookUri by viewModel.bankPassbookUri.collectAsState()
    
    // ── Section F ──
    val familyMembers by viewModel.familyMembers.collectAsState()
    val hasFamilyMembers by viewModel.hasFamilyMembers.collectAsState()
    val maritalStatus by viewModel.maritalStatus.collectAsState()
    val otherMaritalStatus by viewModel.otherMaritalStatus.collectAsState()

    // ── Section G ──
    val accessedRehab by viewModel.accessedRehab.collectAsState()
    val rehabilitationSupport by viewModel.rehabilitationSupport.collectAsState()
    val rehabFacilitator by viewModel.rehabFacilitator.collectAsState()
    val rehabExperience by viewModel.rehabExperience.collectAsState()
    val rehabExperienceFeedback by viewModel.rehabExperienceFeedback.collectAsState()

    // ── Section H ──
    val wantToLeaveBegging by viewModel.wantToLeaveBegging.collectAsState()
    val leaveBeggingReason by viewModel.leaveBeggingReason.collectAsState()
    val wishToTakeLivelihood by viewModel.wishToTakeLivelihood.collectAsState()
    val livelihoodSupportNeeded by viewModel.livelihoodSupportNeeded.collectAsState()
    val skillTrainingChoices by viewModel.skillTrainingChoices.collectAsState()
    val otherSkillTraining by viewModel.otherSkillTraining.collectAsState()

    // ── Section I ──
    val socialEntitlements by viewModel.socialEntitlements.collectAsState()

    // ── Section J ──
    val counselledOrCustody by viewModel.counselledOrCustody.collectAsState()
    val custodyAuthorities by viewModel.custodyAuthorities.collectAsState()
    val otherCustodyAuthority by viewModel.otherCustodyAuthority.collectAsState()

    // ═══════════ BRD OPTION LISTS ═══════════

    val maritalOptions = listOf("a) Married", "b) Single", "c) Widowed", "d) Divorced")
    val relations = listOf(
        "a. Father ", "b. Mother ", "c. Son ", "d. Daughter ", 
        "e. Wife ", "f. Husband ", "g. Brother", "h. Sister", "i. Others"
    )
    val educationLevels = listOf("a. Anganwadi", "b. Class 1-5 ", "c. Class 6-10", "d. Class 11-12", "e. Above Class 12")
    val highestEducationLevels = listOf("a. Anganwadi", "b. Class 1-5 ", "c. Class 6-10", "d. Class 11-12", "e. Above Class 12", "f. Never went to school")

    val factorsOptions = listOf(
        "a) Inter-generational (passed on from family as an occupation)",
        "b) Child in need of care and protection",
        "c) Person with physical disability",
        "d) Person with mental disability",
        "e) Person with Geriatric issues & old Ages",
        "f) Person with substance abuse",
        "g) Abandoned",
        "h) Single Woman/Widowed/deserted Woman",
        "i) Extreme poverty and lack of livelihood opportunities",
        "j) Migration-related distress (seasonal or forced migration)",
        "k) Homelessness / lack of shelter",
        "l) Chronic illness or long-term health condition",
        "m) Exploitation by organized begging networks or intermediaries",
        "n) Loss of employment or income due to crisis (pandemic, disaster, accident)",
        "o) Family breakdown, domestic violence, or neglect",
        "p) Other Specify"
    )

    val yearsOptions = listOf(
        "a) Less than 6 months",
        "b) 6 months to 2 years",
        "c) 2 years to 5 years",
        "d) 5 years to 10 years",
        "e) 10 years or more"
    )

    val placesOptions = listOf(
        "a) Traffic Signals",
        "b) Religious Places (Temple, Mosque, Gurudwara etc)",
        "c) Under-Bridge/Fly-overs/Surveys",
        "d) Bus Stop",
        "e) Railway Station",
        "f) Metro Station",
        "g) Street/Footpath",
        "h) Tourist Places",
        "i) Residential areas",
        "j) Markets",
        "k) Malls",
        "l) In bus/Trains",
        "m) Other, Specify"
    )

    val altIncomeOptions = listOf(
        "a) Daily wage labor",
        "b) Informal work (rag picking, vending, domestic work, etc.)",
        "c) Self-employment / small business",
        "d) Skilled work (carpentry, tailoring, driving, etc.)",
        "e) Pension or social security benefits",
        "f) Support from family or relatives",
        "g) Charity or religious support",
        "h) Others (please specify)"
    )

    val earningsOptions = listOf(
        "a. Less than Rs 100",
        "b. Rs 101 - 250",
        "c. Rs 251 – 500",
        "d. More than Rs 500"
    )

    val hoursOptions = listOf(
        "a) 0-4 Hours",
        "b) 4-8 Hours",
        "c) More than 8 hours"
    )

    val solicitationOptions = listOf(
        "a)By verbally requesting alms",
        "b) By showing physical injury or wounds",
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
        "n) Others (please specify)"
    )

    val expenditureOptions = listOf(
        "a) Food and daily meals",
        "b) Clothing and footwear",
        "c) Shelter / rent / sleeping arrangements",
        "d) Healthcare and medicines",
        "e) Education-related expenses (self/children)",
        "f) Travel and transportation",
        "g) Substance use (alcohol, tobacco, etc.)",
        "h) Giving money to family members or dependents",
        "i) Savings (cash or informal savings)",
        "j) Repayment of loans or debts",
        "k) Payments to intermediaries / controllers",
        "l) Religious offerings or donations",
        "m) Others (please specify)"
    )

    val dailyExpenditureOptions = listOf(
        "a) Less than ₹50",
        "b) ₹50 – ₹100",
        "c) ₹101 – ₹200",
        "d) ₹201 – ₹300",
        "e) More than ₹300"
    )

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
        "f) Lack of access to school (distance, documents, frequent movement)",
        "g) Exploitation by organised begging networks or intermediaries",
        "h) Any other reason, please specify:"
    )

    val religionOptions = listOf("a)Hindu", "b) Muslim", "c) Christian", "d) Sikh", "g) Other (please specify)", "h) Prefer not to say")
    val socialCategoryOptions = listOf("a. General", "b. SC", "c. ST", "d. OBC", "e. Others")
    val bankOptions = listOf("Yes", "No", "Yes, but currently details are not available")
    val accountTypeOptions = listOf("a.Saving Account", "b.Current Account")

    val rehabSupportOptions = listOf(
        "a) Shelter home / temporary accommodation",
        "b) Skill training programme",
        "c) Livelihood / employment support",
        "d) Financial assistance",
        "e) Health services",
        "f) Education & scholarship support (self/children)",
        "g) De-addiction services",
        "h) Any other (please specify)"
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
        "e) Any other feedback:"
    )

    val livelihoodOptions = listOf(
        "a) Entrepreneurship training",
        "b) Skill training",
        "c) Education Support/Scholarship Support",
        "d) Any other"
    )

    val vocationalOptions = listOf(
        "a) Beautician", "b) Handicraft papermaking", "c) Bamboo work", "d) Plastic recycling operator",
        "e) Plastic waste recycling and processing", "f) Telecom E-waste Handler", "g) Gardener",
        "h) Beekeeping", "i) Mushroom cultivation", "j) Elderly care/gerontology", "k) Hair dresser",
        "l) Specialized sewing machine operator", "m) Street food vendor-standalone", "n) Soap making",
        "o) Masonry/Construction", "p) Carpentry", "q) Welding", "r) Vending", "s) Housekeeping",
        "t) Security Guard", "u) Others, specify"
    )

    val entitlementOptions = listOf(
        "a. Pradhan Mantri Awas Yojana",
        "b. Pre-Matric Scholarship (MoSJE)",
        "c. Ayushman Bharat Pradhan Mantri Jan Arogya Yojana",
        "d. e-SHRAM registration",
        "e. One Nation One Ration Card Scheme",
        "f. Sukanya Samriddhi Yojana",
        "g. Pradhan Mantri Suraksha Bima Yojana (PMSBY)",
        "h. Pradhan Mantri Jeevan Jyoti Bima Yojana (PMJJBY)",
        "i. National Urban Livelihoods Mission",
        "j. Pradhan Mantri Kaushalya Vikas Yojana",
        "k. None"
    )

    val authorityOptions = listOf(
        "a. Police",
        "b. Municipal Corporation / Urban Local Body officials",
        "c. Social Welfare Department officials",
        "d. District Administration (SDM / Collectorate officials)",
        "e. NGO / Civil Society Organisation",
        "f. Child Welfare Committee (CWC) / Juvenile Justice authorities (if applicable)",
        "g. Shelter home / Rehabilitation centre staff",
        "h. Labour Department officials",
        "i. Any other authority/organisation, please specify:"
    )

    var bankAvailability by remember { mutableStateOf(if (hasBankAccount == true) "Yes" else if (hasBankAccount == false) "No" else "") }
    val otherRehabSupport by viewModel.otherRehabSupport.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Adult Survey: Sections C – J", style = MaterialTheme.typography.headlineSmall) },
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

            SurveyProgressBar(currentStep = 3, totalSteps = 6, stepLabel = "Survey Questionnaire")

            Text(
                "SECTION C: Information Related to Beggary",
                style = MaterialTheme.typography.headlineMedium,
                color = SmileBlue,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                fontWeight = FontWeight.ExtraBold
            )

            SurveySection("12. Factors for engagement in the act of beggary?", "📊") {
                FlowRowChips(options = factorsOptions, selected = beggaryFactors, onToggle = { t ->
                    viewModel.onBeggaryFactorsChanged(if (beggaryFactors.contains(t)) beggaryFactors - t else beggaryFactors + t)
                })
                if (beggaryFactors.any { it.contains("p) Other Specify") }) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherBeggaryFactor, onValueChange = viewModel::onOtherBeggaryFactorChanged, label = "Specify Others", icon = Icons.Default.Edit)
                }
            }

            SurveySection("13. Since how many years have you are engaged in the act of begging? *", "📅") {
                if (showValidationError && yearsInBeggary.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(options = yearsOptions, selected = if (yearsInBeggary.isNotEmpty()) setOf(yearsInBeggary) else emptySet(), onToggle = { viewModel.onYearsInBeggaryChanged(it) })
            }

            SurveySection("14. Places/Location of engaging in begging *", "📍") {
                if (showValidationError && beggaryLocations.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(options = placesOptions, selected = beggaryLocations, onToggle = { t ->
                    viewModel.onBeggaryLocationsChanged(toggleExclusive(beggaryLocations, t))
                })
                if (beggaryLocations.any { it.contains("m) Other, Specify") }) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = viewModel.otherBeggaryLocation.collectAsState().value, onValueChange = viewModel::onOtherBeggaryLocationChanged, label = "Specify Location", icon = Icons.Default.Edit)
                }
            }

            SurveySection("15. Do you have to pay for the place where you beg?", "💰") {
                YesNoQuestion(null, payForPlace) { viewModel.onPayForPlaceChanged(it) }
            }

            SurveySection("16. Do you have any other source of income apart from begging? *", "💵") {
                if (showValidationError && hasOtherIncome == null) Text("Required*", color = SmileError, style = MaterialTheme.typography.labelMedium)
                YesNoQuestion(null, hasOtherIncome) { viewModel.onHasOtherIncomeChanged(it) }
                if (hasOtherIncome == true) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "16.1 please specify the type of alternate income generation:",
                        style = MaterialTheme.typography.titleMedium,
                        color = SmileBlue,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))
                    FlowRowChips(options = altIncomeOptions, selected = alternateIncomeTypes, onToggle = { t ->
                        viewModel.onAlternateIncomeTypesChanged(toggleExclusive(alternateIncomeTypes, t))
                    })
                    if (alternateIncomeTypes.any { it.contains("Others") }) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = otherAlternateIncome, onValueChange = viewModel::onOtherAlternateIncomeChanged, label = "Please Specify Others*", icon = Icons.Default.Edit, isError = showValidationError && otherAlternateIncome.isBlank())
                    }
                }
            }

            SurveySection("17. How much do you earn per day from act of Begging? *", "🪙") {
                if (showValidationError && dailyEarnings.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(options = earningsOptions, selected = if (dailyEarnings.isNotEmpty()) setOf(dailyEarnings) else emptySet(), onToggle = { viewModel.onDailyEarningsChanged(it) })
            }

            SurveySection("18. How many hours do you spend in the act of begging?", "⏱️") {
                FlowRowChips(options = hoursOptions, selected = if (averageDailyHours.isNotEmpty()) setOf(averageDailyHours) else emptySet(), onToggle = { 
                    viewModel.onAverageDailyHoursChanged(if (it == averageDailyHours) "" else it)
                })
            }

            SurveySection("19 . How do you usually solicit while begging?", "🙏") {
                FlowRowChips(options = solicitationOptions, selected = solicitationMethod, onToggle = { t ->
                    viewModel.onSolicitationMethodChanged(toggleExclusive(solicitationMethod, t))
                })
                if (solicitationMethod.contains("n) Others (please specify)")) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherSolicitationMethod, onValueChange = viewModel::onOtherSolicitationMethodChanged, label = "Specify Other", icon = Icons.Default.Edit)
                }
            }

            SurveySection("20. Purpose of expenditure", "🛒") {
                FlowRowChips(options = expenditureOptions, selected = expenditurePurpose, onToggle = { t ->
                    viewModel.onExpenditurePurposeChanged(toggleExclusive(expenditurePurpose, t))
                })
                if (expenditurePurpose.contains("m) Others (please specify)")) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherExpenditurePurpose, onValueChange = viewModel::onOtherExpenditurePurposeChanged, label = "Specify Other", icon = Icons.Default.Edit)
                }
            }

            SurveySection("21. Approximate amount spent per day", "📉") {
                FlowRowChips(options = dailyExpenditureOptions, selected = if (averageExpenditure.isNotEmpty()) setOf(averageExpenditure) else emptySet(), onToggle = { 
                    viewModel.onAverageExpenditureChanged(if (it == averageExpenditure) "" else it)
                })
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            Text("SECTION D: Education & Social Profile", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("22. Educational Status *", "📚") {
                if (showValidationError && educationStatus.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(options = educationOptions, selected = if (educationStatus.isNotEmpty()) setOf(educationStatus) else emptySet(), onToggle = { viewModel.onEducationStatusChanged(it) })
                if (educationStatus == "g. Drop out") {
                    Spacer(Modifier.height(16.dp))
                    Text("22.1 What is the reason of Drop out?", style = MaterialTheme.typography.titleMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                    FlowRowChips(options = dropoutOptions, selected = if (dropoutReason.isNotEmpty()) setOf(dropoutReason) else emptySet(), onToggle = { t ->
                        viewModel.onDropoutReasonChanged(t)
                    })
                    if (dropoutReason.lowercase().contains("other")) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = otherDropoutReason, onValueChange = viewModel::onOtherDropoutReasonChanged, label = "Reason of Drop out", icon = Icons.Default.Edit)
                    }
                }
            }

            SurveySection("23. What is your religion? *", "🛕") {
                if (showValidationError && religion.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(options = religionOptions, selected = if (religion.isNotEmpty()) setOf(religion) else emptySet(), onToggle = { viewModel.onReligionChanged(it) })
                if (religion.contains("g) Other")) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherReligion, onValueChange = viewModel::onOtherReligionChanged, label = "Specify Religion", icon = Icons.Default.Edit)
                }
            }

            SurveySection("24. Social Background *", "🏛️") {
                if (showValidationError && socialCategory.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                FlowRowChips(options = socialCategoryOptions, selected = if (socialCategory.isNotEmpty()) setOf(socialCategory) else emptySet(), onToggle = { viewModel.onSocialCategoryChanged(it) })
                if (socialCategory == "e. Others") {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = otherSocialCategory, onValueChange = viewModel::onOtherSocialCategoryChanged, label = "Specify Category", icon = Icons.Default.Edit)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            Text("SECTION E: Financial Inclusion", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("25. Do you have a Bank account in your name?", "🏦") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Yes", "No", "Yes, but unavailable").forEach { option ->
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
                    SmileTextField(value = nameOfAccountHolder, onValueChange = viewModel::onNameOfAccountHolderChanged, label = "25.1 Name of Account Holder*", icon = Icons.Default.Person, isError = showValidationError && nameOfAccountHolder.isBlank(), errorMessage = if(showValidationError && nameOfAccountHolder.isBlank()) "Required" else null)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("25.2 Type of Account ")
                            withStyle(SpanStyle(color = SmileError)) { append("*") }
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    if (showValidationError && accountType.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                    FlowRowChips(options = accountTypeOptions, selected = if (accountType.isNotEmpty()) setOf(accountType) else emptySet(), onToggle = { viewModel.onAccountTypeChanged(it) })
                    Spacer(Modifier.height(10.dp))
                    SmileTextField(value = bankAccountNo, onValueChange = viewModel::onBankAccountNoChanged, label = "25.3 Account Number*", icon = Icons.Default.Numbers, keyboardType = KeyboardType.Number, isError = showValidationError && bankAccountNo.isBlank(), errorMessage = if(showValidationError && bankAccountNo.isBlank()) "Required" else null)
                    Spacer(Modifier.height(10.dp))
                    SmileTextField(value = bankName, onValueChange = viewModel::onBankNameChanged, label = "25.4 Name of Bank*", icon = Icons.Default.AccountBalance, isError = showValidationError && bankName.isBlank(), errorMessage = if(showValidationError && bankName.isBlank()) "Required" else null)
                    Spacer(Modifier.height(10.dp))
                    SmileTextField(value = branchName, onValueChange = viewModel::onBranchNameChanged, label = "25.5 Branch Name*", icon = Icons.Default.Domain, isError = showValidationError && branchName.isBlank(), errorMessage = if(showValidationError && branchName.isBlank()) "Required" else null)
                    Spacer(Modifier.height(10.dp))
                    SmileTextField(value = ifscCode, onValueChange = viewModel::onIfscCodeChanged, label = "25.6 IFSC Code*", icon = Icons.Default.Code, isError = showValidationError && ifscCode.isBlank(), errorMessage = if(showValidationError && ifscCode.isBlank()) "Required" else null)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("25.7 Photo of first page of the bank passbook ")
                            withStyle(SpanStyle(color = SmileError)) { append("*") }
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = SmileBlue,
                        fontWeight = FontWeight.Bold
                    )
                    if (showValidationError && bankPassbookUri == null) Text("Image Upload Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                    MediaCaptureButton(label = "Capture Bank Passbook", uri = bankPassbookUri, icon = Icons.Default.CameraAlt) { viewModel.onBankPassbookCaptured(it) }
                    
                    Spacer(Modifier.height(20.dp))
                    YesNoQuestion("26. Is your Bank Account linked with Aadhaar and Mobile?", isAccountLinkedWithAadhaarMobile) { viewModel.onIsAccountLinkedWithAadhaarMobileChanged(it) }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            Text("SECTION F: Family Information", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("27. Marital Status", "💍") {
                FlowRowChips(options = maritalOptions, selected = if (maritalStatus.isNotEmpty()) setOf(maritalStatus) else emptySet(), onToggle = { 
                    viewModel.onMaritalStatusChanged(if (it == maritalStatus) "" else it)
                })
            }

            SurveySection("28 Do you have any family members? *", "🏘️") {
                Text("(Please do not include the respondent when answering this question)", style = MaterialTheme.typography.bodySmall)
                YesNoQuestion(null, hasFamilyMembers) { viewModel.onHasFamilyMembersChanged(it) }
                if (hasFamilyMembers == true) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = familyMembers.size.toString(), onValueChange = { /* Count based on list */ }, label = "Total Household Count", icon = Icons.Default.Groups, keyboardType = KeyboardType.Number, readOnly = true)
                }
            }

            if (hasFamilyMembers == true) {
                SurveySection("29 Details of family members (including Aadhaar)", "👪") {
                familyMembers.forEachIndexed { index, member ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), 
                        shape = SmileShapes.medium, 
                        border = BorderStroke(1.dp, NeutralGray100),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Family Member ${index + 1}", fontWeight = FontWeight.Bold, color = SmileBlue)
                                if (familyMembers.size > 1) { IconButton(onClick = { viewModel.removeFamilyMember(index) }) { Icon(Icons.Default.Delete, null, tint = SmileError) } }
                            }
                            SmileTextField(value = member.name, onValueChange = { viewModel.updateFamilyMember(index, member.copy(name = it)) }, label = "29.1 Name *", icon = Icons.Default.Person)
                            Spacer(Modifier.height(8.dp))
                            SmileDatePickerField(value = member.dateOfBirth, onValueChange = { viewModel.updateFamilyMember(index, member.copy(dateOfBirth = it)) }, label = "29.2 DOB/Age *", icon = Icons.Default.Cake)
                            Spacer(Modifier.height(8.dp))
                            SmileTextField(
                                value = member.aadhaar,
                                onValueChange = { if (it.length <= 12 && it.all { c -> c.isDigit() }) viewModel.updateFamilyMember(index, member.copy(aadhaar = it)) },
                                label = "29.3 Aadhaar",
                                icon = Icons.Default.CreditCard,
                                keyboardType = KeyboardType.Number
                            )
                            // BRD: Run Verhoeff algorithm ONLY on family member Aadhaar when 12 digits are entered
                            if (member.aadhaar.length == 12 && !AadhaarUtils.validateAadhaar(member.aadhaar)) {
                                Text(
                                    "⚠️ Invalid Aadhaar number. Please re-check.",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            YesNoQuestion("29.4 Are they also involved in the act of beggary? *", member.involvedInBegging) { viewModel.updateFamilyMember(index, member.copy(involvedInBegging = it)) }
                            
                            Spacer(Modifier.height(12.dp))
                            AnnotatedLabel("29.5 Relationship with the Respondent *", MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                            Spacer(Modifier.height(8.dp))
                            FlowRowChips(options = relations, selected = if(member.relation.isNotEmpty()) setOf(member.relation) else emptySet(), onToggle = { viewModel.updateFamilyMember(index, member.copy(relation = it)) })
                            
                            // 🏛️ BRD Smart Branching: If Son or Daughter (c or d)
                            if (member.relation.contains("c. Son") || member.relation.contains("d. Daughter")) {
                                Spacer(Modifier.height(16.dp))
                                HorizontalDivider(color = NeutralGray100)
                                Spacer(Modifier.height(16.dp))
                                
                                YesNoQuestion("29.6 Does your child go to school? *", member.goingToSchool) { viewModel.updateFamilyMember(index, member.copy(goingToSchool = it)) }
                                
                                if (member.goingToSchool == true) {
                                    Spacer(Modifier.height(12.dp))
                                    Text("29.6.1 What level of education is your child currently in? *", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(8.dp))
                                    FlowRowChips(options = educationLevels, selected = if(member.educationLevel.isNotEmpty()) setOf(member.educationLevel) else emptySet(), onToggle = { viewModel.updateFamilyMember(index, member.copy(educationLevel = it)) })
                                } else if (member.goingToSchool == false) {
                                    Spacer(Modifier.height(12.dp))
                                    Text("29.6.2 What is the highest level of education your child has received? *", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(8.dp))
                                    FlowRowChips(options = highestEducationLevels, selected = if(member.highestEducation.isNotEmpty()) setOf(member.highestEducation) else emptySet(), onToggle = { viewModel.updateFamilyMember(index, member.copy(highestEducation = it)) })
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = { viewModel.addFamilyMember() }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.PersonAdd, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add Family Member")
                }
            }
        }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            Text("SECTION G: Rehabilitation Linkages", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("30. Have you ever accessed any rehabilitation benefits?", "🏥") {
                YesNoQuestion(null, accessedRehab) { viewModel.onAccessedRehabChanged(it) }
                if (accessedRehab == true) {
                    Spacer(Modifier.height(16.dp))
                    Text("30.1 If yes, what type of rehabilitation support did you receive?", style = MaterialTheme.typography.titleMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                    FlowRowChips(options = rehabSupportOptions, selected = rehabilitationSupport, onToggle = { t ->
                        viewModel.onRehabilitationChoicesChanged(toggleExclusive(rehabilitationSupport, t))
                    })
                    if (rehabilitationSupport.any { it.contains("h) Any other") }) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = otherRehabSupport, onValueChange = viewModel::onOtherRehabSupportChanged, label = "Specify", icon = Icons.Default.Edit)
                    }
                }
            }

            if (accessedRehab == true) {
                SurveySection("31. Who facilitated or referred you for rehabilitation support?", "🤝") {
                    FlowRowChips(options = facilitatorOptions, selected = if (rehabFacilitator.isNotEmpty()) setOf(rehabFacilitator) else emptySet(), onToggle = {
                        viewModel.onRehabFacilitatorChanged(if (it == rehabFacilitator) "" else it)
                    })
                }
                SurveySection("32. What was your experience of the rehabilitation center?", "📋") {
                    FlowRowChips(options = experienceOptions, selected = if (rehabExperience.isNotEmpty()) setOf(rehabExperience) else emptySet(), onToggle = {
                        viewModel.onRehabExperienceChanged(if (it == rehabExperience) "" else it)
                    })
                    if (rehabExperience.contains("e) Any other feedback:")) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = rehabExperienceFeedback, onValueChange = viewModel::onRehabExperienceFeedbackChanged, label = "Any other feedback*", icon = Icons.Default.Edit)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            Text("SECTION H: Aspirations — Skill & Livelihood", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("33. Do you want to leave begging?", "🌱") {
                YesNoQuestion(null, wantToLeaveBegging) { viewModel.onWantToLeaveBeggingChanged(it) }
                if (wantToLeaveBegging == false) {
                    Spacer(Modifier.height(12.dp))
                    SmileTextField(value = leaveBeggingReason, onValueChange = viewModel::onLeaveBeggingReasonChanged, label = "Please Specify Reason", icon = Icons.Default.Edit)
                }
            }

            if (wantToLeaveBegging == true) {
                SurveySection("34. Do you wish to take up a livelihood activity instead of engaging in begging?", "💼") {
                    YesNoQuestion(null, wishToTakeLivelihood) { viewModel.onWishToTakeLivelihoodChanged(it) }
                    if (wishToTakeLivelihood == true) {
                        Spacer(Modifier.height(16.dp))
                        Text("34.1 If yes, what support do you need?", style = MaterialTheme.typography.titleMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                        FlowRowChips(options = livelihoodOptions, selected = livelihoodSupportNeeded, onToggle = { t ->
                            viewModel.onLivelihoodSupportNeededChanged(if (livelihoodSupportNeeded.contains(t)) emptySet() else setOf(t))
                        })
                        if (livelihoodSupportNeeded.any { it.contains("Any other") }) {
                            Spacer(Modifier.height(12.dp))
                            SmileTextField(value = otherLivelihoodSupport, onValueChange = viewModel::onOtherLivelihoodSupportChanged, label = "If others, Specify Others*", icon = Icons.Default.Edit)
                        }
                        
                        if (livelihoodSupportNeeded.any { it.contains("Entrepreneurship") || it.contains("Skill training") }) {
                            Spacer(Modifier.height(16.dp))
                            AnnotatedLabel("34.2 please select from the given choices* (Multi select)", MaterialTheme.typography.titleMedium.copy(color = SmileBlue, fontWeight = FontWeight.Bold))
                            if (showValidationError && skillTrainingChoices.isEmpty()) {
                                Text("Required when Entrepreneurship or Skill training is selected", color = SmileError, style = MaterialTheme.typography.labelMedium)
                            }
                            FlowRowChips(options = vocationalOptions, selected = skillTrainingChoices, onToggle = { t ->
                                viewModel.onSkillChoicesChanged(toggleExclusive(skillTrainingChoices, t))
                            })
                            if (skillTrainingChoices.any { it.lowercase().contains("others") }) {
                                Spacer(Modifier.height(12.dp))
                                SmileTextField(value = otherSkillTraining, onValueChange = viewModel::onOtherSkillChoicesChanged, label = "Specify Other Choice*", icon = Icons.Default.Edit)
                            }
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            Text("SECTION I: Social Entitlements", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("35. Are you covered under any of the following schemes? *", "🏛️") {
                if (showValidationError && socialEntitlements.isEmpty()) Text("Required", color = SmileError, style = MaterialTheme.typography.labelMedium)
                val onEntitlementToggle: (String) -> Unit = { t ->
                    viewModel.onSocialEntitlementsChanged(toggleExclusive(socialEntitlements, t))
                }
                Text("Housing Support", style = MaterialTheme.typography.titleSmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                FlowRowChips(options = listOf("a. Pradhan Mantri Awas Yojana"), selected = socialEntitlements, onToggle = onEntitlementToggle)
                Spacer(Modifier.height(8.dp))
                Text("Education Support", style = MaterialTheme.typography.titleSmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                FlowRowChips(options = listOf("b. Pre-Matric Scholarship (MoSJE)"), selected = socialEntitlements, onToggle = onEntitlementToggle)
                Spacer(Modifier.height(8.dp))
                Text("Healthcare Schemes", style = MaterialTheme.typography.titleSmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                FlowRowChips(options = listOf("c. Ayushman Bharat Pradhan Mantri Jan Arogya Yojana"), selected = socialEntitlements, onToggle = onEntitlementToggle)
                Spacer(Modifier.height(8.dp))
                Text("Social Security and Insurance Schemes", style = MaterialTheme.typography.titleSmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                FlowRowChips(options = listOf("d. e-SHRAM registration", "e. One Nation One Ration Card Scheme", "f. Sukanya Samriddhi Yojana", "g. Pradhan Mantri Suraksha Bima Yojana (PMSBY)", "h. Pradhan Mantri Jeevan Jyoti Bima Yojana (PMJJBY)"), selected = socialEntitlements, onToggle = onEntitlementToggle)
                Spacer(Modifier.height(8.dp))
                Text("Employment and Skill Development Schemes", style = MaterialTheme.typography.titleSmall, color = SmileBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                FlowRowChips(options = listOf("i. National Urban Livelihoods Mission", "j. Pradhan Mantri Kaushalya Vikas Yojana"), selected = socialEntitlements, onToggle = onEntitlementToggle)
                Spacer(Modifier.height(8.dp))
                FlowRowChips(options = listOf("k. None"), selected = socialEntitlements, onToggle = onEntitlementToggle)
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), color = SmileBlue.copy(0.3f), thickness = 2.dp)

            Text("SECTION J: Counselling / Custody", style = MaterialTheme.typography.headlineMedium, color = SmileBlue, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontWeight = FontWeight.ExtraBold)

            SurveySection("36 Have you ever been counselled or taken into custody by any authority in relation to begging?", "⚖️") {
                YesNoQuestion(null, counselledOrCustody) { viewModel.onCounselledOrCustodyChanged(it) }
                if (counselledOrCustody == true) {
                    Spacer(Modifier.height(16.dp))
                    Text("36.1 Authority / Organization:", style = MaterialTheme.typography.titleMedium, color = SmileBlue, fontWeight = FontWeight.Bold)
                    FlowRowChips(options = authorityOptions, selected = custodyAuthorities, onToggle = { t ->
                        viewModel.onCustodyAuthoritiesChanged(toggleExclusive(custodyAuthorities, t))
                    })
                    if (custodyAuthorities.any { it.contains("i. Any other") }) {
                        Spacer(Modifier.height(12.dp))
                        SmileTextField(value = otherCustodyAuthority, onValueChange = viewModel::onOtherCustodyAuthorityChanged, label = "Specify Authority/Organisation", icon = Icons.Default.Edit)
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            val isMandatoryComplete = yearsInBeggary.isNotEmpty()       // Q13 *
                && beggaryLocations.isNotEmpty()                          // Q14 *
                && hasOtherIncome != null                                  // Q16 *
                && dailyEarnings.isNotEmpty()                             // Q17 *
                && educationStatus.isNotEmpty()                           // Q22 *
                && religion.isNotEmpty()                                  // Q23 *
                && socialCategory.isNotEmpty()                            // Q24 *
                && (bankAvailability != "Yes" || (                        // Q25 sub-fields * (only if Yes)
                    nameOfAccountHolder.isNotBlank() &&
                    accountType.isNotEmpty() &&
                    bankAccountNo.isNotBlank() &&
                    bankName.isNotBlank() &&
                    branchName.isNotBlank() &&
                    ifscCode.isNotBlank() &&
                    bankPassbookUri != null
                ))
                // Q34.2 mandatory if Entrepreneurship or Skill training selected in Q34.1
                && (!(livelihoodSupportNeeded.any { it.contains("Entrepreneurship") || it.contains("Skill training") }) || skillTrainingChoices.isNotEmpty())
                && socialEntitlements.isNotEmpty()                        // Q35 *
                // Q8,Q9,Q12,Q15,Q18,Q19,Q20,Q21,Q25(itself),Q27,Q28,Q31,Q32,Q33,Q34,Q36 — NOT mandatory per BRD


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
                        Text("Photo of bank passbook is required since you selected 'Yes' for Bank Account.", color = SmileError, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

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
                    Text("Finish Info", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White)
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}
