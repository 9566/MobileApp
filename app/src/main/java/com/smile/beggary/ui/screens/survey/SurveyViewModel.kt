package com.smile.beggary.ui.screens.survey

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smile.beggary.navigation.SurveyNavEvent
import com.smile.beggary.model.FamilyMember
import com.smile.beggary.utils.LocationHelper
import com.smile.beggary.utils.ImageUtils
import com.smile.beggary.utils.AadhaarUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.smile.beggary.data.local.SurveyDao
import com.smile.beggary.data.local.SurveyEntity
import com.smile.beggary.utils.NetworkHelper
import javax.inject.Inject

/**
 * 🏛️ SMILE Survey Central Command (Master Standard)
 * Hardened ViewModel with Error Handling and Hardware Management.
 */
@HiltViewModel
class SurveyViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val surveyDao: SurveyDao
) : ViewModel() {
    
    // 🧬 Registry Control
    private var currentSurveyId: Long = 0
    private var currentUniqueId: String = "" 

    private val locationHelper = LocationHelper(context)

    // --- 🔐 1. Header & Assignment (Audit) ---
    private val _surveyorId = MutableStateFlow("")
    val surveyorId = _surveyorId.asStateFlow()
    
    private val _surveyTime = MutableStateFlow("") // System generated or manually selected per A-IV
    val surveyTime = _surveyTime.asStateFlow()

    private val _surveyLocation = MutableStateFlow("") // Traffic Signal, Railway, etc. (A-II)
    val surveyLocation = _surveyLocation.asStateFlow()

    private val _timeOfSurvey = MutableStateFlow("") // Morning/Afternoon/Night (A-IV)
    val timeOfSurvey = _timeOfSurvey.asStateFlow()

    private val _otherSurveyLocation = MutableStateFlow("") // A-II Other
    val otherSurveyLocation = _otherSurveyLocation.asStateFlow()

    private val _surveyPlaceDescription = MutableStateFlow("") // e.g., "Market Gate 2"
    val surveyPlaceDescription = _surveyPlaceDescription.asStateFlow()

    // --- 👤 2. Primary Identity ---
    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()

    private val _age = MutableStateFlow("")
    val age = _age.asStateFlow()

    private val _gender = MutableStateFlow("")
    val gender = _gender.asStateFlow()

    private val _maritalStatus = MutableStateFlow("") // F-27
    val maritalStatus = _maritalStatus.asStateFlow()

    private val _otherMaritalStatus = MutableStateFlow("")
    val otherMaritalStatus = _otherMaritalStatus.asStateFlow()

    private val _fatherName = MutableStateFlow("") // Added per BRD 9.2
    val fatherName = _fatherName.asStateFlow()
    
    private val _motherName = MutableStateFlow("") // Added per BRD 9.2
    val motherName = _motherName.asStateFlow()

    private val _hasAadhaar = MutableStateFlow<Boolean?>(null)
    val hasAadhaar = _hasAadhaar.asStateFlow()

    private val _aadhaar = MutableStateFlow("")
    val aadhaar = _aadhaar.asStateFlow()
    
    private val _isAadhaarValid = MutableStateFlow(true)
    val isAadhaarValid = _isAadhaarValid.asStateFlow()

    private val _phoneNo = MutableStateFlow("") // Added per BRD 9.2
    val phoneNo = _phoneNo.asStateFlow()

    private val _alternatePhoneNo = MutableStateFlow("") // Q8
    val alternatePhoneNo = _alternatePhoneNo.asStateFlow()

    private val _alternateContactName = MutableStateFlow("") // Q8.1
    val alternateContactName = _alternateContactName.asStateFlow()

    private val _dob = MutableStateFlow("") // Q5
    val dob = _dob.asStateFlow()

    private val _altIdType = MutableStateFlow("")
    val altIdType = _altIdType.asStateFlow()

    private val _altId = MutableStateFlow("")
    val altId = _altId.asStateFlow()

    // --- 📍 3. Address Matrix ---
    private val _currentAddress = MutableStateFlow("")
    val currentAddress = _currentAddress.asStateFlow()

    private val _permanentAddress = MutableStateFlow("")
    val permanentAddress = _permanentAddress.asStateFlow()
    
    private val _district = MutableStateFlow("")
    val district = _district.asStateFlow()
    
    private val _state = MutableStateFlow("")
    val state = _state.asStateFlow()

    private val _block = MutableStateFlow("")
    val block = _block.asStateFlow()

    private val _panchayat = MutableStateFlow("")
    val panchayat = _panchayat.asStateFlow()

    private val _city = MutableStateFlow("")
    val city = _city.asStateFlow()

    // --- 📍 3. Permanent Address Matrix (Q11) ---
    private val _permState = MutableStateFlow("")
    val permState = _permState.asStateFlow()

    private val _permDistrict = MutableStateFlow("")
    val permDistrict = _permDistrict.asStateFlow()

    private val _permCity = MutableStateFlow("")
    val permCity = _permCity.asStateFlow()

    private val _permBlock = MutableStateFlow("")
    val permBlock = _permBlock.asStateFlow()

    private val _permPanchayat = MutableStateFlow("")
    val permPanchayat = _permPanchayat.asStateFlow()

    // --- 🏚️ 4. Beggary Deep-Dive (Section 9.2) ---
    private val _yearsInBeggary = MutableStateFlow("")
    val yearsInBeggary = _yearsInBeggary.asStateFlow()
    
    private val _averageDailyHours = MutableStateFlow("")
    val averageDailyHours = _averageDailyHours.asStateFlow()
    
    private val _solicitationMethod = MutableStateFlow<Set<String>>(emptySet()) // B-14
    val solicitationMethod = _solicitationMethod.asStateFlow()

    private val _dailyEarnings = MutableStateFlow("")
    val dailyEarnings = _dailyEarnings.asStateFlow()

    private val _averageExpenditure = MutableStateFlow("") // Added per BRD 9.2
    val averageExpenditure = _averageExpenditure.asStateFlow()

    private val _expenditurePurpose = MutableStateFlow<Set<String>>(emptySet()) // C-20
    val expenditurePurpose = _expenditurePurpose.asStateFlow()

    private val _otherExpenditurePurpose = MutableStateFlow("")
    val otherExpenditurePurpose = _otherExpenditurePurpose.asStateFlow()

    private val _beggaryFactors = MutableStateFlow<Set<String>>(emptySet())
    val beggaryFactors = _beggaryFactors.asStateFlow()

    private val _otherBeggaryFactor = MutableStateFlow("")
    val otherBeggaryFactor = _otherBeggaryFactor.asStateFlow()
    
    private val _otherSolicitationMethod = MutableStateFlow("")
    val otherSolicitationMethod = _otherSolicitationMethod.asStateFlow()

    private val _beggaryLocations = MutableStateFlow<Set<String>>(emptySet())
    val beggaryLocations = _beggaryLocations.asStateFlow()

    private val _otherBeggaryLocation = MutableStateFlow("")
    val otherBeggaryLocation = _otherBeggaryLocation.asStateFlow()

    private val _payForPlace = MutableStateFlow<Boolean?>(null)
    val payForPlace = _payForPlace.asStateFlow()

    private val _hasOtherIncome = MutableStateFlow<Boolean?>(null)
    val hasOtherIncome = _hasOtherIncome.asStateFlow()

    private val _alternateIncomeTypes = MutableStateFlow<Set<String>>(emptySet())
    val alternateIncomeTypes = _alternateIncomeTypes.asStateFlow()

    private val _otherAlternateIncome = MutableStateFlow("")
    val otherAlternateIncome = _otherAlternateIncome.asStateFlow()

    private val _otherDropoutReason = MutableStateFlow("")
    val otherDropoutReason = _otherDropoutReason.asStateFlow()

    private val _otherLivelihoodSupport = MutableStateFlow("")
    val otherLivelihoodSupport = _otherLivelihoodSupport.asStateFlow()

    // --- 🎒 5. Child CNCP Specifics ---
    private val _schoolEnrolled = MutableStateFlow<Boolean?>(null)
    val schoolEnrolled = _schoolEnrolled.asStateFlow()
    
    private val _educationStatus = MutableStateFlow("")
    val educationStatus = _educationStatus.asStateFlow()

    private val _dropoutReason = MutableStateFlow("")
    val dropoutReason = _dropoutReason.asStateFlow()

    private val _otherEducationStatus = MutableStateFlow("")
    val otherEducationStatus = _otherEducationStatus.asStateFlow()

    private val _childEducationSupport = MutableStateFlow<Set<String>>(emptySet()) // CG-33.1
    val childEducationSupport = _childEducationSupport.asStateFlow()

    private val _otherChildEducationSupport = MutableStateFlow("")
    val otherChildEducationSupport = _otherChildEducationSupport.asStateFlow()

    private val _voluntaryBegging = MutableStateFlow<Boolean?>(null)
    val voluntaryBegging = _voluntaryBegging.asStateFlow()
    
    private val _forcedByWhom = MutableStateFlow("")
    val forcedByWhom = _forcedByWhom.asStateFlow()

    private val _stayWithType = MutableStateFlow("") // Parents/Alone/Controller
    val stayWithType = _stayWithType.asStateFlow()

    private val _separationReason = MutableStateFlow("") // Lost/Trafficked/Runaway
    val separationReason = _separationReason.asStateFlow()
    private val _otherSeparationReason = MutableStateFlow("")
    val otherSeparationReason = _otherSeparationReason.asStateFlow()

    private val _controllerName = MutableStateFlow("") // Name of person controlling child
    val controllerName = _controllerName.asStateFlow()

    private val _guardianName = MutableStateFlow("")
    val guardianName = _guardianName.asStateFlow()

    private val _guardianMobile = MutableStateFlow("")
    val guardianMobile = _guardianMobile.asStateFlow()

    private val _guardianAddress = MutableStateFlow("")
    val guardianAddress = _guardianAddress.asStateFlow()
    
    private val _requiresChildProtection = MutableStateFlow<Boolean?>(null)
    val requiresChildProtection = _requiresChildProtection.asStateFlow()

    private val _sibilingCount = MutableStateFlow("")
    val sibilingCount = _sibilingCount.asStateFlow()

    private val _hasDisability = MutableStateFlow<Boolean?>(null)
    val hasDisability = _hasDisability.asStateFlow()

    private val _disabilityType = MutableStateFlow("")
    val disabilityType = _disabilityType.asStateFlow()

    private val _otherDisabilityType = MutableStateFlow("")
    val otherDisabilityType = _otherDisabilityType.asStateFlow()

    // --- 🏦 6. Financial & Rehab History ---
    private val _hasBankAccount = MutableStateFlow<Boolean?>(null) // To replace local screen state
    val hasBankAccount = _hasBankAccount.asStateFlow()

    private val _bankName = MutableStateFlow("")
    val bankName = _bankName.asStateFlow()
    
    private val _bankAccountNo = MutableStateFlow("")
    val bankAccountNo = _bankAccountNo.asStateFlow()
    
    private val _ifscCode = MutableStateFlow("")
    val ifscCode = _ifscCode.asStateFlow()
    
    private val _bankPassbookUri = MutableStateFlow<Uri?>(null)
    val bankPassbookUri = _bankPassbookUri.asStateFlow()

    private val _stayedMoreThanYear = MutableStateFlow<Boolean?>(null) // Q10
    val stayedMoreThanYear = _stayedMoreThanYear.asStateFlow()

    private val _nameOfAccountHolder = MutableStateFlow("") // Q25.1
    val nameOfAccountHolder = _nameOfAccountHolder.asStateFlow()

    private val _accountType = MutableStateFlow("") // Q25.2
    val accountType = _accountType.asStateFlow()

    private val _branchName = MutableStateFlow("") // Q25.5
    val branchName = _branchName.asStateFlow()

    private val _isAccountLinkedWithAadhaarMobile = MutableStateFlow<Boolean?>(null) // Q26
    val isAccountLinkedWithAadhaarMobile = _isAccountLinkedWithAadhaarMobile.asStateFlow()

    private val _prevRehabHistory = MutableStateFlow("") // Added per BRD 9.2
    val prevRehabHistory = _prevRehabHistory.asStateFlow()

    private val _rehabilitationAspiration = MutableStateFlow("")
    val rehabilitationAspiration = _rehabilitationAspiration.asStateFlow()

    private val _rehabilitationSupport = MutableStateFlow<Set<String>>(emptySet())
    val rehabilitationSupport = _rehabilitationSupport.asStateFlow()

    private val _accessedRehab = MutableStateFlow<Boolean?>(null)
    val accessedRehab = _accessedRehab.asStateFlow()

    private val _rehabFacilitator = MutableStateFlow("")
    val rehabFacilitator = _rehabFacilitator.asStateFlow()

    private val _otherRehabFacilitator = MutableStateFlow("")
    val otherRehabFacilitator = _otherRehabFacilitator.asStateFlow()

    private val _rehabExperience = MutableStateFlow("")
    val rehabExperience = _rehabExperience.asStateFlow()

    private val _rehabExperienceFeedback = MutableStateFlow("")
    val rehabExperienceFeedback = _rehabExperienceFeedback.asStateFlow()

    private val _otherRehabSupport = MutableStateFlow("")
    val otherRehabSupport = _otherRehabSupport.asStateFlow()

    private val _wantToLeaveBegging = MutableStateFlow<Boolean?>(null)
    val wantToLeaveBegging = _wantToLeaveBegging.asStateFlow()

    private val _leaveBeggingReason = MutableStateFlow("")
    val leaveBeggingReason = _leaveBeggingReason.asStateFlow()

    private val _wishToTakeLivelihood = MutableStateFlow<Boolean?>(null)
    val wishToTakeLivelihood = _wishToTakeLivelihood.asStateFlow()

    private val _livelihoodSupportNeeded = MutableStateFlow<Set<String>>(emptySet())
    val livelihoodSupportNeeded = _livelihoodSupportNeeded.asStateFlow()

    private val _counselledOrCustody = MutableStateFlow<Boolean?>(null)
    val counselledOrCustody = _counselledOrCustody.asStateFlow()

    private val _custodyAuthorities = MutableStateFlow<Set<String>>(emptySet())
    val custodyAuthorities = _custodyAuthorities.asStateFlow()

    private val _otherCustodyAuthority = MutableStateFlow("")
    val otherCustodyAuthority = _otherCustodyAuthority.asStateFlow()

    private val _skillTrainingChoices = MutableStateFlow<Set<String>>(emptySet()) // H-34.2
    val skillTrainingChoices = _skillTrainingChoices.asStateFlow()

    private val _otherSkillTraining = MutableStateFlow("")
    val otherSkillTraining = _otherSkillTraining.asStateFlow()

    private val _socialEntitlements = MutableStateFlow<Set<String>>(emptySet()) // E-26 Checklist
    val socialEntitlements = _socialEntitlements.asStateFlow()

    private val _otherSocialEntitlement = MutableStateFlow("")
    val otherSocialEntitlement = _otherSocialEntitlement.asStateFlow()

    private val _socialCategory = MutableStateFlow("") // SC/ST/OBC
    val socialCategory = _socialCategory.asStateFlow()

    private val _otherSocialCategory = MutableStateFlow("")
    val otherSocialCategory = _otherSocialCategory.asStateFlow()

    private val _religion = MutableStateFlow("")
    val religion = _religion.asStateFlow()

    private val _otherReligion = MutableStateFlow("")
    val otherReligion = _otherReligion.asStateFlow()

    private val _housingStatus = MutableStateFlow("") // Lives with family/Homeless
    val housingStatus = _housingStatus.asStateFlow()
    
    private val _userRole = MutableStateFlow("SURVEYOR") 

    // --- 👪 7. Household Register ---
    private val _familyMembers = MutableStateFlow<List<FamilyMember>>(listOf(FamilyMember()))
    val familyMembers = _familyMembers.asStateFlow()
    
    private val _hasFamilyMembers = MutableStateFlow<Boolean?>(null)
    val hasFamilyMembers = _hasFamilyMembers.asStateFlow()

    private val _familyMembersPresent = MutableStateFlow<Set<String>>(emptySet())
    val familyMembersPresent = _familyMembersPresent.asStateFlow()

    private val _otherFamilyMembersPresent = MutableStateFlow("")
    val otherFamilyMembersPresent = _otherFamilyMembersPresent.asStateFlow()

    private val _otherStayWithType = MutableStateFlow("")
    val otherStayWithType = _otherStayWithType.asStateFlow()

    private val _otherRehabExperience = MutableStateFlow("")
    val otherRehabExperience = _otherRehabExperience.asStateFlow()

    // --- 📸 8. Media & GPS ---
    private val _portraitUri = MutableStateFlow<Uri?>(null)
    val portraitUri = _portraitUri.asStateFlow()
    private val _locationPhotoUri = MutableStateFlow<Uri?>(null)
    val locationPhotoUri = _locationPhotoUri.asStateFlow()
    private val _idDocumentUri = MutableStateFlow<Uri?>(null)
    val idDocumentUri = _idDocumentUri.asStateFlow()
    private val _idDocumentBackUri = MutableStateFlow<Uri?>(null)
    val idDocumentBackUri = _idDocumentBackUri.asStateFlow()
    private val _latitude = MutableStateFlow(0.0)
    val latitude = _latitude.asStateFlow()
    private val _longitude = MutableStateFlow(0.0)
    val longitude = _longitude.asStateFlow()
    private val _isGeotagged = MutableStateFlow(false)
    val isGeotagged = _isGeotagged.asStateFlow()
    private val _isCapturingLocation = MutableStateFlow(false)
    val isCapturingLocation = _isCapturingLocation.asStateFlow()
    
    private val _isRecording = MutableStateFlow(false)
    val isRecording = _isRecording.asStateFlow()

    private val _signatureUri = MutableStateFlow<Uri?>(null)
    val signatureUri = _signatureUri.asStateFlow()
    
    // ⏱️ Countdown Timer (Remaining Seconds)
    private val _recordingTimeRemaining = MutableStateFlow(30)
    val recordingTimeRemaining = _recordingTimeRemaining.asStateFlow()
    
    private val _checkboxConsent = MutableStateFlow(false)
    val checkboxConsent = _checkboxConsent.asStateFlow()

    // --- 🏗️ Setters (Optimized for BRD Lifecycle) ---
    fun onSurveyorIdChanged(v: String) { _surveyorId.value = v }
    fun onSurveyPlaceDescriptionChanged(v: String) { _surveyPlaceDescription.value = v }
    fun onNameChanged(v: String) { _name.value = v }
    fun onAgeChanged(v: String) { if (v.isEmpty() || v.all { it.isDigit() }) _age.value = v }
    fun onGenderChanged(v: String) { _gender.value = v }
    fun onMaritalStatusChanged(v: String) { _maritalStatus.value = v }
    fun onOtherMaritalStatusChanged(v: String) { _otherMaritalStatus.value = v }
    fun onSurveyLocationChanged(v: String) { _surveyLocation.value = v }
    fun onTimeOfSurveyChanged(v: String) { _timeOfSurvey.value = v }
    fun onFatherNameChanged(v: String) { _fatherName.value = v }
    fun onMotherNameChanged(v: String) { _motherName.value = v }
    fun onHasAadhaarChanged(v: Boolean?) { _hasAadhaar.value = v }
    fun onAadhaarChanged(v: String) { 
        if (v.length <= 12 && v.all { it.isDigit() }) {
            _aadhaar.value = v
            _isAadhaarValid.value = true // BRD: No algorithm check on respondent Aadhaar; only length check
        }
    }
    fun onAltIdTypeChanged(v: String) { _altIdType.value = v }
    fun onAltIdChanged(v: String) { _altId.value = v }
    fun onPhoneNoChanged(v: String) { if (v.length <= 10 && v.all { it.isDigit() }) _phoneNo.value = v }
    fun onCurrentAddressChanged(v: String) { _currentAddress.value = v }
    fun onPermanentAddressChanged(v: String) { _permanentAddress.value = v }

    fun onDistrictChanged(v: String) { _district.value = v }
    fun onStateChanged(v: String) { _state.value = v }
    fun onBlockChanged(v: String) { _block.value = v }
    fun onPanchayatChanged(v: String) { _panchayat.value = v }
    fun onCityChanged(v: String) { _city.value = v }
    fun onDobChanged(v: String) { _dob.value = v }
    fun onAlternatePhoneNoChanged(v: String) { if (v.length <= 10 && v.all { it.isDigit() }) _alternatePhoneNo.value = v }
    fun onAlternateContactNameChanged(v: String) { _alternateContactName.value = v }
    fun onOtherAlternateIncomeChanged(v: String) { _otherAlternateIncome.value = v }
    fun onOtherDropoutReasonChanged(v: String) { _otherDropoutReason.value = v }
    fun onOtherLivelihoodSupportChanged(v: String) { _otherLivelihoodSupport.value = v }
    fun onYearsInBeggaryChanged(v: String) { _yearsInBeggary.value = v }
    fun onBeggaryLocationsChanged(v: Set<String>) { _beggaryLocations.value = v }
    fun onOtherBeggaryLocationChanged(v: String) { _otherBeggaryLocation.value = v }
    fun onAverageDailyHoursChanged(v: String) { _averageDailyHours.value = v }
    fun onSolicitationMethodChanged(v: Set<String>) { _solicitationMethod.value = v }
    fun onOtherSolicitationMethodChanged(v: String) { _otherSolicitationMethod.value = v }
    fun onDailyEarningsChanged(v: String) { _dailyEarnings.value = v }
    fun onAverageExpenditureChanged(v: String) { _averageExpenditure.value = v }
    fun onExpenditurePurposeChanged(v: Set<String>) { _expenditurePurpose.value = v }
    fun onOtherExpenditurePurposeChanged(v: String) { _otherExpenditurePurpose.value = v }
    fun onBeggaryFactorsChanged(v: Set<String>) { _beggaryFactors.value = v }
    fun onOtherBeggaryFactorChanged(v: String) { _otherBeggaryFactor.value = v }
    fun onSchoolEnrolledChanged(v: Boolean?) { _schoolEnrolled.value = v }
    fun onEducationStatusChanged(v: String) { _educationStatus.value = v }
    fun onOtherEducationStatusChanged(v: String) { _otherEducationStatus.value = v }
    fun onEducationSupportChanged(v: Set<String>) { _childEducationSupport.value = v }
    fun onOtherEducationSupportChanged(v: String) { _otherChildEducationSupport.value = v }
    fun onDropoutReasonChanged(v: String) { _dropoutReason.value = v }
    fun onVoluntaryBeggingChanged(v: Boolean?) { _voluntaryBegging.value = v }
    fun onForcedByWhomChanged(v: String) { _forcedByWhom.value = v }
    fun onRequiresChildProtectionChanged(v: Boolean?) { _requiresChildProtection.value = v }
    fun onSibilingCountChanged(v: String) { _sibilingCount.value = v }
    fun onHasDisabilityChanged(v: Boolean?) { _hasDisability.value = v }
    fun onDisabilityTypeChanged(v: String) { _disabilityType.value = v }
    fun onOtherDisabilityTypeChanged(v: String) { _otherDisabilityType.value = v }
    fun onHasBankAccountChanged(v: Boolean?) { _hasBankAccount.value = v }
    fun onBankNameChanged(v: String) { _bankName.value = v }
    fun onBankAccountNoChanged(v: String) { _bankAccountNo.value = v }
    fun onIfscCodeChanged(v: String) { _ifscCode.value = v }
    fun onIsAccountLinkedWithAadhaarMobileChanged(v: Boolean?) { _isAccountLinkedWithAadhaarMobile.value = v }
    fun onNameOfAccountHolderChanged(v: String) { _nameOfAccountHolder.value = v }
    fun onAccountTypeChanged(v: String) { _accountType.value = v }
    fun onBranchNameChanged(v: String) { _branchName.value = v }
    fun onStayedMoreThanYearChanged(v: Boolean?) { _stayedMoreThanYear.value = v }
    fun onPrevRehabHistoryChanged(v: String) { _prevRehabHistory.value = v }
    fun onAspirationChanged(v: String) { _rehabilitationAspiration.value = v }
    fun onRehabilitationChoicesChanged(v: Set<String>) { _rehabilitationSupport.value = v }
    fun onSkillChoicesChanged(v: Set<String>) { _skillTrainingChoices.value = v }
    fun onOtherSkillChoicesChanged(v: String) { _otherSkillTraining.value = v }
    fun onSocialEntitlementsChanged(v: Set<String>) { _socialEntitlements.value = v }
    fun onOtherSocialEntitlementChanged(v: String) { _otherSocialEntitlement.value = v }
    fun onReligionChanged(v: String) { _religion.value = v }
    fun onOtherReligionChanged(v: String) { _otherReligion.value = v }
    fun onSocialCategoryChanged(v: String) { _socialCategory.value = v }
    fun onOtherSocialCategoryChanged(v: String) { _otherSocialCategory.value = v }
    fun onHousingStatusChanged(v: String) { _housingStatus.value = v }
    fun onFamilyMembersPresentChanged(v: Set<String>) { _familyMembersPresent.value = v }
    fun onOtherFamilyMembersPresentChanged(v: String) { _otherFamilyMembersPresent.value = v }
    fun onRoleSelected(v: String) { _userRole.value = v }
    
    fun onHasFamilyMembersChanged(v: Boolean?) { 
        _hasFamilyMembers.value = v 
        if (v == false) {
            _familyMembers.value = listOf(FamilyMember()) // Reset but keep one empty structure
        }
    }
    
    // --- 🛣️ Conditional Flow Setters ---
    fun onPayForPlaceChanged(v: Boolean?) { _payForPlace.value = v }
    fun onHasOtherIncomeChanged(v: Boolean?) { _hasOtherIncome.value = v }
    fun onAlternateIncomeTypesChanged(v: Set<String>) { _alternateIncomeTypes.value = v }
    
    fun onAccessedRehabChanged(v: Boolean?) { _accessedRehab.value = v }
    fun onRehabFacilitatorChanged(v: String) { _rehabFacilitator.value = v }
    fun onOtherRehabFacilitatorChanged(v: String) { _otherRehabFacilitator.value = v }
    fun onRehabExperienceChanged(v: String) { _rehabExperience.value = v }
    fun onOtherRehabExperienceChanged(v: String) { _otherRehabExperience.value = v }
    fun onRehabExperienceFeedbackChanged(v: String) { _rehabExperienceFeedback.value = v }
    fun onOtherRehabSupportChanged(v: String) { _otherRehabSupport.value = v }
    
    fun onWantToLeaveBeggingChanged(v: Boolean?) { _wantToLeaveBegging.value = v }
    fun onLeaveBeggingReasonChanged(v: String) { _leaveBeggingReason.value = v }
    fun onWishToTakeLivelihoodChanged(v: Boolean?) { _wishToTakeLivelihood.value = v }
    fun onLivelihoodSupportNeededChanged(v: Set<String>) { _livelihoodSupportNeeded.value = v }
    
    fun onCounselledOrCustodyChanged(v: Boolean?) { _counselledOrCustody.value = v }
    fun onCustodyAuthoritiesChanged(v: Set<String>) { _custodyAuthorities.value = v }
    fun onOtherCustodyAuthorityChanged(v: String) { _otherCustodyAuthority.value = v }
    fun onOtherSurveyLocationChanged(v: String) { _otherSurveyLocation.value = v }

    // Permanent Address Setters (Renumbered per UI check)
    fun onPermStateChanged(v: String) { _permState.value = v }
    fun onPermDistrictChanged(v: String) { _permDistrict.value = v }
    fun onPermCityChanged(v: String) { _permCity.value = v }
    fun onPermBlockChanged(v: String) { _permBlock.value = v }
    fun onPermPanchayatChanged(v: String) { _permPanchayat.value = v }


    // --- 🏗️ Advanced Helpers ---
    fun addFamilyMember() { _familyMembers.value += FamilyMember() }
    fun updateFamilyMember(index: Int, m: FamilyMember) {
        val list = _familyMembers.value.toMutableList()
        if (index in list.indices) { list[index] = m; _familyMembers.value = list }
    }
    fun removeFamilyMember(i: Int) {
        val list = _familyMembers.value.toMutableList()
        if (list.size > 1 && i in list.indices) { list.removeAt(i); _familyMembers.value = list }
    }

    fun onCheckboxConsentChanged(v: Boolean) { _checkboxConsent.value = v }

    fun onSignatureCaptured(bitmap: Bitmap) {
        viewModelScope.launch {
            val file = java.io.File(context.cacheDir, "SIGNATURE_${System.currentTimeMillis()}.png")
            val out = java.io.FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.flush()
            out.close()
            _signatureUri.value = Uri.fromFile(file)
        }
    }

    fun onSignatureCleared() { _signatureUri.value = null }
    
    fun onPortraitCaptured(u: Uri?) { 
        u?.let { _portraitUri.value = ImageUtils.compressImage(context, it) } 
    }
    fun onLocationPhotoCaptured(u: Uri?) { 
        u?.let { _locationPhotoUri.value = ImageUtils.compressImage(context, it) } 
    }
    fun onIdDocumentCaptured(u: Uri?) { 
        u?.let { _idDocumentUri.value = ImageUtils.compressImage(context, it) } 
    }
    fun onIdDocumentFrontCaptured(u: Uri?) { 
        u?.let { 
            _idDocumentUri.value = ImageUtils.compressImage(context, it)
            saveSurvey()
        } 
    }
    fun onIdDocumentBackCaptured(u: Uri?) { 
        u?.let { 
            _idDocumentBackUri.value = ImageUtils.compressImage(context, it)
            saveSurvey()
        } 
    }
    fun onBankPassbookCaptured(u: Uri?) { 
        u?.let { _bankPassbookUri.value = ImageUtils.compressImage(context, it) } 
    }
    
    fun onStayWithTypeChanged(v: String) { _stayWithType.value = v }
    fun onOtherStayWithTypeChanged(v: String) { _otherStayWithType.value = v }
    fun onSeparationReasonChanged(v: String) { _separationReason.value = v }
    fun onOtherSeparationReasonChanged(v: String) { _otherSeparationReason.value = v }
    fun onControllerNameChanged(v: String) { _controllerName.value = v }
    fun onGuardianNameChanged(v: String) { _guardianName.value = v }
    fun onGuardianMobileChanged(v: String) { _guardianMobile.value = v }
    fun onGuardianAddressChanged(v: String) { _guardianAddress.value = v }
    
    fun captureLocation() {
        _isCapturingLocation.value = true
        _isGeotagged.value = false // reset for a fresh lock
        locationHelper.getCurrentLocation { r ->
            _isCapturingLocation.value = false
            if (r != null) {
                _latitude.value = r.latitude
                _longitude.value = r.longitude
                _isGeotagged.value = true
                Log.d("SurveyViewModel", "Geotagged successfully to: ${r.latitude}, ${r.longitude}")
            } else {
                Log.e("SurveyViewModel", "Geotagging failed. Using fallback or asking user to retry.")
                // To do: Show Toast/Snackbar if context available here or via events
            }
        }
    }

    private val _navigationEvent = MutableSharedFlow<SurveyNavEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()
    fun onNextClicked() {
        val ageInt = _age.value.toIntOrNull() ?: 0
        viewModelScope.launch { if (ageInt < 18) _navigationEvent.emit(SurveyNavEvent.NavigateToChildForm) else _navigationEvent.emit(SurveyNavEvent.NavigateToAdultForm) }
    }
    fun navigateToBasicInfo() { viewModelScope.launch { _navigationEvent.emit(SurveyNavEvent.NavigateToBasicInfo) } }

    /**
     * 🧬 Draft Recovery Engine
     * Pulls an existing record from the vault and populates all flows.
     */
    fun loadSurvey(id: Long) {
        viewModelScope.launch {
            val s = surveyDao.getSurveyById(id) ?: return@launch
            currentSurveyId = s.id
            currentUniqueId = s.surveyUniqueId

            // Section A: Survey Meta
            _surveyorId.value = s.surveyorId
            _surveyTime.value = s.surveyTime
            _surveyLocation.value = s.surveyLocation
            _timeOfSurvey.value = s.timeOfSurvey
            _surveyPlaceDescription.value = s.surveyPlaceDescription
            _otherSurveyLocation.value = s.otherSurveyLocation
            _checkboxConsent.value = s.checkboxConsent

            // Section B: Primary Identity
            _name.value = s.name
            _age.value = s.age
            _gender.value = s.gender
            _maritalStatus.value = s.maritalStatus
            _otherMaritalStatus.value = s.otherMaritalStatus
            _fatherName.value = s.fatherName
            _motherName.value = s.motherName
            _hasAadhaar.value = s.hasAadhaar
            _aadhaar.value = s.aadhaar
            _phoneNo.value = s.phoneNo
            _altIdType.value = s.altIdType
            _altId.value = s.altId

            // Section B: Address
            _currentAddress.value = s.currentAddress
            _permanentAddress.value = s.permanentAddress
            _district.value = s.district
            _state.value = s.state
            _block.value = s.block
            _panchayat.value = s.panchayat
            _city.value = s.city
            _permState.value = s.permState
            _permDistrict.value = s.permDistrict
            _permCity.value = s.permCity
            _permBlock.value = s.permBlock
            _permPanchayat.value = s.permPanchayat
            _stayedMoreThanYear.value = s.stayedMoreThanYear
            _housingStatus.value = s.housingStatus

            // Section C: Beggary Details
            _yearsInBeggary.value = s.yearsInBeggary
            _averageDailyHours.value = s.averageDailyHours
            _solicitationMethod.value = s.solicitationMethod
            _otherSolicitationMethod.value = s.otherSolicitationMethod
            _dailyEarnings.value = s.dailyEarnings
            _averageExpenditure.value = s.averageExpenditure
            _expenditurePurpose.value = s.expenditurePurpose
            _otherExpenditurePurpose.value = s.otherExpenditurePurpose
            _beggaryFactors.value = s.beggaryFactors
            _otherBeggaryFactor.value = s.otherBeggaryFactor
            _beggaryLocations.value = s.beggaryLocations
            _otherBeggaryLocation.value = s.otherBeggaryLocation
            _payForPlace.value = s.payForPlace
            _hasOtherIncome.value = s.hasOtherIncome
            _alternateIncomeTypes.value = s.alternateIncomeTypes

            // Section D: Education (Child)
            _schoolEnrolled.value = s.schoolEnrolled
            _educationStatus.value = s.educationStatus
            _dropoutReason.value = s.dropoutReason
            _otherEducationStatus.value = s.otherEducationStatus
            _childEducationSupport.value = s.childEducationSupport
            _otherChildEducationSupport.value = s.otherChildEducationSupport

            // Section E: Child Protection
            _voluntaryBegging.value = s.voluntaryBegging
            _forcedByWhom.value = s.forcedByWhom
            _requiresChildProtection.value = s.requiresChildProtection
            _sibilingCount.value = s.sibilingCount
            _stayWithType.value = s.stayWithType
            _otherStayWithType.value = s.otherStayWithType
            _separationReason.value = s.separationReason
            _otherSeparationReason.value = s.otherSeparationReason
            _controllerName.value = s.controllerName
            _guardianName.value = s.guardianName
            _guardianMobile.value = s.guardianMobile
            _guardianAddress.value = s.guardianAddress
            _familyMembersPresent.value = s.familyMembersPresent
            _otherFamilyMembersPresent.value = s.otherFamilyMembersPresent

            // Section E: Health & Disability
            _hasDisability.value = s.hasDisability
            _disabilityType.value = s.disabilityType
            _otherDisabilityType.value = s.otherDisabilityType

            // Section F: Financial
            _hasBankAccount.value = s.hasBankAccount
            _bankName.value = s.bankName
            _bankAccountNo.value = s.bankAccountNo
            _ifscCode.value = s.ifscCode
            _nameOfAccountHolder.value = s.nameOfAccountHolder
            _accountType.value = s.accountType
            _branchName.value = s.branchName
            _isAccountLinkedWithAadhaarMobile.value = s.isAccountLinkedWithAadhaarMobile
            _socialCategory.value = s.socialCategory
            _otherSocialCategory.value = s.otherSocialCategory
            _religion.value = s.religion
            _otherReligion.value = s.otherReligion

            // Section G: Rehabilitation
            _accessedRehab.value = s.accessedRehab
            _rehabilitationSupport.value = s.rehabilitationSupport
            _otherRehabSupport.value = s.otherRehabSupport
            _rehabFacilitator.value = s.rehabFacilitator
            _otherRehabFacilitator.value = s.otherRehabFacilitator
            _rehabExperience.value = s.rehabExperience
            _otherRehabExperience.value = s.otherRehabExperience

            // Section H: Aspiration
            _wantToLeaveBegging.value = s.wantToLeaveBegging
            _leaveBeggingReason.value = s.leaveBeggingReason
            _rehabilitationAspiration.value = s.rehabilitationAspiration
            _wishToTakeLivelihood.value = s.wishToTakeLivelihood
            _livelihoodSupportNeeded.value = s.livelihoodSupportNeeded
            _skillTrainingChoices.value = s.skillTrainingChoices
            _otherSkillTraining.value = s.otherSkillTraining

            // Section I: Entitlements
            _socialEntitlements.value = s.socialEntitlements
            _otherSocialEntitlement.value = s.otherSocialEntitlement

            // Section J: Legal
            _counselledOrCustody.value = s.counselledOrCustody
            _custodyAuthorities.value = s.custodyAuthorities
            _otherCustodyAuthority.value = s.otherCustodyAuthority

            // Family Members
            _familyMembers.value = s.familyMembers

            // Media & GPS
            s.portraitUri?.let { _portraitUri.value = Uri.parse(it) }
            s.locationPhotoUri?.let { _locationPhotoUri.value = Uri.parse(it) }
            s.idDocumentUri?.let { _idDocumentUri.value = Uri.parse(it) }
            s.idDocumentBackUri?.let { _idDocumentBackUri.value = Uri.parse(it) }
            s.bankPassbookUri?.let { _bankPassbookUri.value = Uri.parse(it) }
            s.signatureUri?.let { _signatureUri.value = Uri.parse(it) }
            s.audioConsentUri?.let { /* audioConsentUri not exposed as StateFlow yet */ }
            _latitude.value = s.latitude
            _longitude.value = s.longitude
            _isGeotagged.value = s.latitude != 0.0
        }
    }

    /**
     * 💾 Official Draft Save
     * Burns all current screen data into the local vault (MFR-04).
     */
    fun saveSurvey() {
        if (currentUniqueId.isEmpty()) {
            val date = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.ENGLISH).format(java.util.Date())
            currentUniqueId = "SMILE-SUR-$date-${java.util.UUID.randomUUID().toString().takeLast(6).uppercase()}"
        }
        
        val survey = SurveyEntity(
            id = currentSurveyId,
            surveyUniqueId = currentUniqueId,
            surveyorId = _surveyorId.value,
            status = if (currentSurveyId > 0) "PENDING" else "DRAFT",
            surveyTime = _surveyTime.value,
            surveyLocation = _surveyLocation.value,
            timeOfSurvey = _timeOfSurvey.value,
            surveyPlaceDescription = _surveyPlaceDescription.value,
            otherSurveyLocation = _otherSurveyLocation.value,
            name = _name.value,
            age = _age.value,
            gender = _gender.value,
            maritalStatus = _maritalStatus.value,
            otherMaritalStatus = _otherMaritalStatus.value,
            fatherName = _fatherName.value,
            motherName = _motherName.value,
            hasAadhaar = _hasAadhaar.value,
            aadhaar = _aadhaar.value,
            phoneNo = _phoneNo.value,
            altIdType = _altIdType.value,
            altId = _altId.value,
            currentAddress = _currentAddress.value,
            permanentAddress = _permanentAddress.value,
            district = _district.value,
            state = _state.value,
            block = _block.value,
            panchayat = _panchayat.value,
            city = _city.value,
            permState = _permState.value,
            permDistrict = _permDistrict.value,
            permCity = _permCity.value,
            permBlock = _permBlock.value,
            permPanchayat = _permPanchayat.value,
            yearsInBeggary = _yearsInBeggary.value,
            averageDailyHours = _averageDailyHours.value,
            solicitationMethod = _solicitationMethod.value,
            otherSolicitationMethod = _otherSolicitationMethod.value,
            dailyEarnings = _dailyEarnings.value,
            averageExpenditure = _averageExpenditure.value,
            expenditurePurpose = _expenditurePurpose.value,
            otherExpenditurePurpose = _otherExpenditurePurpose.value,
            beggaryFactors = _beggaryFactors.value,
            otherBeggaryFactor = _otherBeggaryFactor.value,
            beggaryLocations = _beggaryLocations.value,
            payForPlace = _payForPlace.value,
            hasOtherIncome = _hasOtherIncome.value,
            alternateIncomeTypes = _alternateIncomeTypes.value,
            schoolEnrolled = _schoolEnrolled.value,
            educationStatus = _educationStatus.value,
            dropoutReason = _dropoutReason.value,
            otherEducationStatus = _otherEducationStatus.value,
            childEducationSupport = _childEducationSupport.value,
            otherChildEducationSupport = _otherChildEducationSupport.value,
            voluntaryBegging = _voluntaryBegging.value,
            forcedByWhom = _forcedByWhom.value,
            stayWithType = _stayWithType.value,
            otherStayWithType = _otherStayWithType.value,
            separationReason = _separationReason.value,
            otherSeparationReason = _otherSeparationReason.value,
            controllerName = _controllerName.value,
            guardianName = _guardianName.value,
            guardianMobile = _guardianMobile.value,
            guardianAddress = _guardianAddress.value,
            requiresChildProtection = _requiresChildProtection.value,
            sibilingCount = _sibilingCount.value,
            hasDisability = _hasDisability.value,
            disabilityType = _disabilityType.value,
            otherDisabilityType = _otherDisabilityType.value,
            hasBankAccount = _hasBankAccount.value,
            bankName = _bankName.value,
            bankAccountNo = _bankAccountNo.value,
            ifscCode = _ifscCode.value,
            nameOfAccountHolder = _nameOfAccountHolder.value,
            accountType = _accountType.value,
            branchName = _branchName.value,
            isAccountLinkedWithAadhaarMobile = _isAccountLinkedWithAadhaarMobile.value,
            stayedMoreThanYear = _stayedMoreThanYear.value,
            accessedRehab = _accessedRehab.value,
            rehabilitationSupport = _rehabilitationSupport.value,
            rehabilitationAspiration = _rehabilitationAspiration.value,
            rehabFacilitator = _rehabFacilitator.value,
            otherRehabFacilitator = _otherRehabFacilitator.value,
            otherRehabSupport = _otherRehabSupport.value,
            rehabExperience = _rehabExperience.value,
            otherRehabExperience = _otherRehabExperience.value,
            otherBeggaryLocation = _otherBeggaryLocation.value,
            wantToLeaveBegging = _wantToLeaveBegging.value,
            leaveBeggingReason = _leaveBeggingReason.value,
            wishToTakeLivelihood = _wishToTakeLivelihood.value,
            livelihoodSupportNeeded = _livelihoodSupportNeeded.value,
            counselledOrCustody = _counselledOrCustody.value,
            custodyAuthorities = _custodyAuthorities.value,
            otherCustodyAuthority = _otherCustodyAuthority.value,
            skillTrainingChoices = _skillTrainingChoices.value,
            otherSkillTraining = _otherSkillTraining.value,
            socialEntitlements = _socialEntitlements.value,
            otherSocialEntitlement = _otherSocialEntitlement.value,
            socialCategory = _socialCategory.value,
            otherSocialCategory = _otherSocialCategory.value,
            religion = _religion.value,
            otherReligion = _otherReligion.value,
            familyMembersPresent = _familyMembersPresent.value,
            otherFamilyMembersPresent = _otherFamilyMembersPresent.value,
            housingStatus = _housingStatus.value,
            familyMembers = _familyMembers.value,
            portraitUri = _portraitUri.value?.toString(),
            locationPhotoUri = _locationPhotoUri.value?.toString(),
            idDocumentUri = _idDocumentUri.value?.toString(),
            idDocumentBackUri = _idDocumentBackUri.value?.toString(),
            bankPassbookUri = _bankPassbookUri.value?.toString(),
            latitude = _latitude.value,
            longitude = _longitude.value,
            audioConsentUri = null,
            signatureUri = _signatureUri.value?.toString(),
            checkboxConsent = _checkboxConsent.value,
            isSynced = false
        )
        viewModelScope.launch {
            try {
                val newId = surveyDao.saveSurvey(survey)
                if (currentSurveyId == 0L) {
                    currentSurveyId = newId
                }

                val isOnline = NetworkHelper.isOnline(context)
                if (isOnline) {
                    Log.d("SurveyViewModel", "Online — Survey saved (ID=$newId). SyncManager will auto-upload.")
                } else {
                    Log.d("SurveyViewModel", "Offline — Survey saved locally (ID=$newId). Will sync when internet returns.")
                }
            } catch (e: Exception) {
                Log.e("SurveyViewModel", "Save failed", e)
            }
        }
    }
}

