package com.smile.beggary.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.smile.beggary.model.FamilyMember

/**
 * 🏛️ Survey Local Entity
 * Represents the full BRD-compliant survey record stored on-device.
 */
@Entity(tableName = "surveys")
data class SurveyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surveyUniqueId: String = "", // 🏛️ BRD MBR-01: Official SMILE ID
    val surveyorId: String = "",
    val surveyTime: String = "",
    val surveyLocation: String = "",
    val timeOfSurvey: String = "",
    val surveyPlaceDescription: String = "",
    val otherSurveyLocation: String = "", // Added for 'Other' survey location
    
    // Primary Identity
    val name: String = "",
    val age: String = "",
    val gender: String = "",
    val maritalStatus: String = "",
    val otherMaritalStatus: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val hasAadhaar: Boolean? = null,
    val aadhaar: String = "",
    val phoneNo: String = "",
    val altIdType: String = "",
    val altId: String = "",

    // Address
    val currentAddress: String = "",
    val permanentAddress: String = "",
    val district: String = "",
    val state: String = "",
    val block: String = "",
    val panchayat: String = "",
    val city: String = "",
    // Permanent Address Details (Q11)
    val permState: String = "",
    val permDistrict: String = "",
    val permCity: String = "",
    val permBlock: String = "",
    val permPanchayat: String = "",

    // Beggary Circumstances
    val yearsInBeggary: String = "",
    val averageDailyHours: String = "",
    val solicitationMethod: Set<String> = emptySet(),
    val otherSolicitationMethod: String = "",
    val dailyEarnings: String = "",
    val averageExpenditure: String = "",
    val expenditurePurpose: Set<String> = emptySet(),
    val otherExpenditurePurpose: String = "",
    val beggaryFactors: Set<String> = emptySet(),
    val otherBeggaryFactor: String = "",
    val beggaryLocations: Set<String> = emptySet(),
    val payForPlace: Boolean? = null,
    val hasOtherIncome: Boolean? = null,
    val alternateIncomeTypes: Set<String> = emptySet(),

    // Child Specifics
    val schoolEnrolled: Boolean? = null,
    val educationStatus: String = "",
    val dropoutReason: String = "",
    val otherEducationStatus: String = "",
    val childEducationSupport: Set<String> = emptySet(),
    val otherChildEducationSupport: String = "",
    val voluntaryBegging: Boolean? = null,
    val forcedByWhom: String = "",
    val requiresChildProtection: Boolean? = null,
    val sibilingCount: String = "",

    val stayWithType: String = "",
    val otherStayWithType: String = "",
    val separationReason: String = "",
    val otherSeparationReason: String = "",
    val controllerName: String = "",
    val guardianName: String = "", // Added for Child Q13.2
    val guardianMobile: String = "", // Added for Child Q13.2
    val guardianAddress: String = "", // Added for Child Q13.2

    val hasDisability: Boolean? = null,
    val disabilityType: String = "",
    val otherDisabilityType: String = "",

    // Financial & Rehab
    val hasBankAccount: Boolean? = null,
    val bankName: String = "",
    val bankAccountNo: String = "",
    val ifscCode: String = "",
    val accessedRehab: Boolean? = null,
    val rehabilitationSupport: Set<String> = emptySet(),
    val rehabFacilitator: String = "",
    val otherRehabFacilitator: String = "", // Added for 'Other' specify
    val otherRehabSupport: String = "", // Added for 'Other' specify
    val rehabExperience: String = "",
    val otherRehabExperience: String = "",
    val otherBeggaryLocation: String = "", // Added for Section C-14
    val wantToLeaveBegging: Boolean? = null,
    val leaveBeggingReason: String = "",
    val rehabilitationAspiration: String = "",
    val wishToTakeLivelihood: Boolean? = null,
    val livelihoodSupportNeeded: Set<String> = emptySet(),
    val counselledOrCustody: Boolean? = null,
    val custodyAuthorities: Set<String> = emptySet(),
    val otherCustodyAuthority: String = "", // Added for Adult Q36.1
    val skillTrainingChoices: Set<String> = emptySet(),
    val otherSkillTraining: String = "",
    val socialEntitlements: Set<String> = emptySet(),
    val otherSocialEntitlement: String = "",
    val socialCategory: String = "",
    val otherSocialCategory: String = "",
    val religion: String = "",
    val otherReligion: String = "",
    val familyMembersPresent: Set<String> = emptySet(), // Added for Child Q28.1
    val otherFamilyMembersPresent: String = "",
    val housingStatus: String = "",

    // Household Register
    val familyMembers: List<FamilyMember> = emptyList(),

    // Media & GPS
    val portraitUri: String? = null,
    val locationPhotoUri: String? = null,
    val idDocumentUri: String? = null,
    val idDocumentBackUri: String? = null,
    val bankPassbookUri: String? = null,
    val stayedMoreThanYear: Boolean? = null, // Q10
    val nameOfAccountHolder: String = "", // Q25.1
    val accountType: String = "", // Q25.2
    val branchName: String = "", // Q25.5
    val isAccountLinkedWithAadhaarMobile: Boolean? = null, // Q26
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val audioConsentUri: String? = null,
    val signatureUri: String? = null, // ✍️ BRD MFR-20: Digital Signature
    val checkboxConsent: Boolean = false,
    
    // Metadata for Sync
    val isSynced: Boolean = false,
    val status: String = "PENDING", // PENDING, SYNCED, APPROVED, REJECTED
    val createdAt: Long = System.currentTimeMillis()
)
