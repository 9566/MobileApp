package com.smile.beggary.model

/**
 * 🏛️ Household Data Model
 * Per BRD Section F (Q29): Survey Questionnaire
 * Captures identity, relation, begging involvement, and education for each family member.
 */
data class FamilyMember(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String = "",                     // Q29.1
    val dateOfBirth: String = "",              // Q29.2
    val age: String = "",                      // Q29.2 (alternative)
    val gender: String = "",
    val aadhaar: String = "",                  // Q29.3
    val relation: String = "",                 // Q29.4
    val involvedInBegging: Boolean? = null,    // Q29.5
    val goingToSchool: Boolean? = null,        // Q29.6 (for Son/Daughter)
    val educationLevel: String = "",           // Q29.6.1
    val highestEducation: String = "",         // Q29.6.2
    val occupation: String = "",
    val educationStatus: String = ""
)
