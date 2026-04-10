package com.smile.beggary.navigation

object Routes {
    // Auth
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val OTP_VERIFY = "otp_verify/{mobile}/{role}"
    const val IA_REGISTRATION = "ia_registration"

    // IA (Implementing Agency) Flow
    const val IA_DASHBOARD = "ia_dashboard"
    const val IA_SUBMISSIONS = "ia_submissions/{filter}"
    const val IA_SURVEY_REVIEW = "ia_survey_review/{surveyId}"
    const val IA_REPORTS = "ia_reports"
    const val IA_ADD_SURVEYOR = "ia_add_surveyor"
    const val IA_ADD_SURVEY = "ia_add_survey"
    const val IA_MAP_SURVEYOR = "ia_map_surveyor"

    // Surveyor Flow
    const val SURVEYOR_DASHBOARD = "surveyor_dashboard"
    const val NEW_SURVEY = "new_survey"
    const val SURVEY_CONSENT = "survey_consent"
    const val SURVEY_BASIC_INFO = "survey_basic_info"
    const val SURVEY_ADULT_FORM = "survey_adult_form"
    const val SURVEY_CHILD_FORM = "survey_child_form"
    const val SURVEY_FAMILY = "survey_family"
    const val SURVEY_PHOTO_CAPTURE = "survey_photo_capture"
    const val SURVEY_REVIEW = "survey_review"
    const val SURVEY_SUCCESS = "survey_success"

    // Survey Parent Flow
    const val SURVEY_FLOW = "survey_flow/{surveyId}"
    fun surveyFlow(id: Long = -1L) = "survey_flow/$id"

    // Profile
    const val PROFILE = "profile"
    const val NOTIFICATIONS = "notifications/{role}"

    // New Screens
    const val IA_REG_STATUS = "ia_reg_status"
    const val SURVEYOR_REJECTION_ACK = "surveyor_rejection_ack/{surveyId}"
    const val SURVEYOR_ASSIGNMENT_DETAIL = "surveyor_assignment_detail/{assignmentId}"

    // Helpers
    fun otpVerify(mobile: String, role: String) = "otp_verify/$mobile/$role"
    fun iaSurveyReview(surveyId: String) = "ia_survey_review/$surveyId"
    fun notifications(role: String) = "notifications/$role"
    fun iaSubmissions(filter: String = "ALL") = "ia_submissions/$filter"
    fun surveyorRejectionAck(surveyId: String) = "surveyor_rejection_ack/$surveyId"
    fun surveyorAssignmentDetail(assignmentId: String) = "surveyor_assignment_detail/$assignmentId"
}

sealed class SurveyNavEvent {
    object NavigateToBasicInfo : SurveyNavEvent()
    object NavigateToAdultForm : SurveyNavEvent()
    object NavigateToChildForm : SurveyNavEvent()
}
