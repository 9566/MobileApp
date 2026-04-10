package com.smile.beggary.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.hilt.navigation.compose.hiltViewModel
import com.smile.beggary.ui.screens.auth.*
import com.smile.beggary.ui.screens.dashboard.*
import com.smile.beggary.ui.screens.notifications.NotificationsScreen
import com.smile.beggary.ui.screens.profile.ProfileScreen
import com.smile.beggary.ui.screens.survey.*
import androidx.navigation.compose.navigation
import androidx.compose.runtime.remember

/**
 * SMILE Navigation Authority (BRD-Compliant Flow)
 *
 * ADULT FLOW:
 *   Consent (A) -> BasicInfo (B) -> AdultForm (C-J) -> Family (F) -> PhotoCapture -> Review -> Success
 *
 * CHILD FLOW:
 *   Consent (A) -> BasicInfo (B+Q12) -> ChildForm (B-I) -> PhotoCapture -> Review -> Success
 *   (Children skip the separate Family screen because their family info is in the ChildForm)
 */
@Composable
fun SmileNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        // -- Auth ---------------------------------------------------------------
        composable(Routes.SPLASH) {
            SplashScreen(
                onNavigateToLogin = { navController.navigate(Routes.LOGIN) { popUpTo(Routes.SPLASH) { inclusive = true } } },
                onNavigateToDashboard = { role ->
                    val dest = if (role == "IA") Routes.IA_DASHBOARD else Routes.SURVEYOR_DASHBOARD
                    navController.navigate(dest) { popUpTo(Routes.SPLASH) { inclusive = true } }
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onOtpSent = { mobile, role -> navController.navigate(Routes.otpVerify(mobile, role)) },
                onNavigateToIARegistration = { navController.navigate(Routes.IA_REGISTRATION) }
            )
        }
        composable(Routes.IA_REGISTRATION) {
            IARegistrationScreen(
                onBack = { navController.popBackStack() },
                onSubmitSuccess = {
                    navController.navigate(Routes.IA_REG_STATUS) {
                        popUpTo(Routes.IA_REGISTRATION) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Routes.OTP_VERIFY,
            arguments = listOf(
                navArgument("mobile") { type = NavType.StringType },
                navArgument("role") { type = NavType.StringType }
            )
        ) { backStack ->
            val mobile = backStack.arguments?.getString("mobile") ?: ""
            val role = backStack.arguments?.getString("role") ?: "SURVEYOR"
            OtpVerifyScreen(
                mobile = mobile,
                onVerified = {
                    val dest = if (role == "IA") Routes.IA_DASHBOARD else Routes.SURVEYOR_DASHBOARD
                    navController.navigate(dest) { popUpTo(Routes.LOGIN) { inclusive = true } }
                }
            )
        }

        // -- Dashboards ---------------------------------------------------------
        composable(Routes.IA_DASHBOARD) {
            IADashboardScreen(
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                onNavigateToAddSurveyor = { navController.navigate(Routes.IA_ADD_SURVEYOR) },
                onNavigateToAddSurvey = { navController.navigate(Routes.IA_ADD_SURVEY) },
                onNavigateToNotifications = { navController.navigate(Routes.notifications("IA")) },
                onNavigateToSubmissions = { filter -> navController.navigate(Routes.iaSubmissions(filter)) }
            )
        }
        composable(Routes.SURVEYOR_DASHBOARD) {
            SurveyorDashboardScreen(
                onStartNewSurvey = { navController.navigate(Routes.surveyFlow(-1L)) },
                onResumeSurvey = { id -> navController.navigate(Routes.surveyFlow(id)) },
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                onNavigateToNotifications = { navController.navigate(Routes.notifications("SURVEYOR")) },
                onNavigateToRejectionAck = { surveyId -> navController.navigate(Routes.surveyorRejectionAck(surveyId)) },
                onNavigateToAssignmentDetail = { id -> navController.navigate(Routes.surveyorAssignmentDetail(id)) }
            )
        }

        // -- IA Sub-screens -----------------------------------------------------
        composable(Routes.IA_ADD_SURVEYOR) {
            AddSurveyorScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.IA_ADD_SURVEY) {
            AddSurveyScreen(
                onBack = { navController.popBackStack() },
                onNavigateToMapSurveyor = { navController.navigate(Routes.IA_MAP_SURVEYOR) }
            )
        }
        composable(Routes.IA_MAP_SURVEYOR) {
            MapSurveyorScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // -- Survey Flow (Shared ViewModel via nested navigation) ---------------
        navigation(Routes.SURVEY_CONSENT, Routes.SURVEY_FLOW) {

            // STEP 1: Section A - Consent & Survey Location
            composable(Routes.SURVEY_CONSENT) { entry ->
                val parentEntry = remember(entry) { navController.getBackStackEntry(Routes.SURVEY_FLOW) }
                val viewModel: SurveyViewModel = hiltViewModel(parentEntry)
                val id = entry.arguments?.getLong("surveyId") ?: -1L

                LaunchedEffect(id) {
                    if (id != -1L) viewModel.loadSurvey(id)
                }

                SurveyConsentScreen(
                    viewModel = viewModel,
                    onNext = { navController.navigate(Routes.SURVEY_BASIC_INFO) },
                    onBack = { navController.popBackStack() }
                )
            }

            // STEP 2: Section B - Demographic Profile & Identity
            composable(Routes.SURVEY_BASIC_INFO) { entry ->
                val parentEntry = remember(entry) { navController.getBackStackEntry(Routes.SURVEY_FLOW) }
                val viewModel: SurveyViewModel = hiltViewModel(parentEntry)

                LaunchedEffect(Unit) {
                    viewModel.navigationEvent.collect { event ->
                        when (event) {
                            is SurveyNavEvent.NavigateToAdultForm -> navController.navigate(Routes.SURVEY_ADULT_FORM)
                            is SurveyNavEvent.NavigateToChildForm -> navController.navigate(Routes.SURVEY_CHILD_FORM)
                            else -> {}
                        }
                    }
                }

                SurveyBasicInfoScreen(
                    viewModel = viewModel,
                    onNext = { /* Navigation handled by ViewModel events based on age */ },
                    onBack = { navController.popBackStack() }
                )
            }

            // STEP 3a: Adult Sections C-J
            composable(Routes.SURVEY_ADULT_FORM) { entry ->
                val parentEntry = remember(entry) { navController.getBackStackEntry(Routes.SURVEY_FLOW) }
                val viewModel: SurveyViewModel = hiltViewModel(parentEntry)
                SurveyAdultFormScreen(
                    viewModel = viewModel,
                    onNext = { navController.navigate(Routes.SURVEY_PHOTO_CAPTURE) },
                    onBack = { navController.popBackStack() }
                )
            }

            // STEP 3b: Child (CNCP) Sections B-I
            composable(Routes.SURVEY_CHILD_FORM) { entry ->
                val parentEntry = remember(entry) { navController.getBackStackEntry(Routes.SURVEY_FLOW) }
                val viewModel: SurveyViewModel = hiltViewModel(parentEntry)
                SurveyChildFormScreen(
                    viewModel = viewModel,
                    onNext = { navController.navigate(Routes.SURVEY_PHOTO_CAPTURE) },
                    onBack = { navController.popBackStack() }
                )
            }

            // STEP 4 (Adult only): Section F - Family Information
            composable(Routes.SURVEY_FAMILY) { entry ->
                val parentEntry = remember(entry) { navController.getBackStackEntry(Routes.SURVEY_FLOW) }
                val viewModel: SurveyViewModel = hiltViewModel(parentEntry)
                SurveyFamilyScreen(
                    viewModel = viewModel,
                    onNext = { navController.navigate(Routes.SURVEY_PHOTO_CAPTURE) },
                    onBack = { navController.popBackStack() }
                )
            }

            // STEP 5: Photo & Document Capture
            composable(Routes.SURVEY_PHOTO_CAPTURE) { entry ->
                val parentEntry = remember(entry) { navController.getBackStackEntry(Routes.SURVEY_FLOW) }
                val viewModel: SurveyViewModel = hiltViewModel(parentEntry)
                SurveyPhotoCaptureScreen(
                    viewModel = viewModel,
                    onNext = { navController.navigate(Routes.SURVEY_REVIEW) },
                    onBack = { navController.popBackStack() }
                )
            }

            // STEP 6: Audit & Submission
            composable(Routes.SURVEY_REVIEW) { entry ->
                val parentEntry = remember(entry) { navController.getBackStackEntry(Routes.SURVEY_FLOW) }
                val viewModel: SurveyViewModel = hiltViewModel(parentEntry)
                SurveyReviewScreen(
                    viewModel = viewModel,
                    onSubmit = {
                        navController.navigate(Routes.SURVEY_SUCCESS) {
                            popUpTo(Routes.SURVEYOR_DASHBOARD) { inclusive = false }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // STEP 7: Success
            composable(Routes.SURVEY_SUCCESS) {
                SurveySuccessScreen(
                    onGoToDashboard = {
                        navController.navigate(Routes.SURVEYOR_DASHBOARD) {
                            popUpTo(Routes.SURVEYOR_DASHBOARD) { inclusive = true }
                        }
                    }
                )
            }
        }

        // -- Notifications ------------------------------------------------------
        composable(
            route = Routes.NOTIFICATIONS,
            arguments = listOf(navArgument("role") { type = NavType.StringType; defaultValue = "IA" })
        ) { backStack ->
            val role = backStack.arguments?.getString("role") ?: "IA"
            NotificationsScreen(
                onBack = { navController.popBackStack() },
                role = role,
                onNavigateToRegStatus = { navController.navigate(Routes.IA_REG_STATUS) },
                onNavigateToSurveyReview = { surveyId -> navController.navigate(Routes.iaSurveyReview(surveyId)) },
                onNavigateToAssignmentDetail = { id -> navController.navigate(Routes.surveyorAssignmentDetail(id)) },
                onNavigateToRejectionAck = { surveyId -> navController.navigate(Routes.surveyorRejectionAck(surveyId)) }
            )
        }

        // -- IA Registration Status ---------------------------------------------
        composable(Routes.IA_REG_STATUS) {
            IARegStatusScreen(
                onBack = { navController.popBackStack() },
                onProceedToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.IA_REG_STATUS) { inclusive = true }
                    }
                },
                onReRegister = {
                    navController.navigate(Routes.IA_REGISTRATION) {
                        popUpTo(Routes.IA_REG_STATUS) { inclusive = true }
                    }
                }
            )
        }

        // -- IA Survey Review List (Submissions) --------------------------------
        composable(
            route = Routes.IA_SUBMISSIONS,
            arguments = listOf(navArgument("filter") { type = NavType.StringType; defaultValue = "ALL" })
        ) { backStack ->
            val filter = backStack.arguments?.getString("filter") ?: "ALL"
            IASurveyReviewListScreen(
                onBack = { navController.popBackStack() },
                onNavigateToDetail = { surveyId -> navController.navigate(Routes.iaSurveyReview(surveyId)) },
                initialFilter = filter
            )
        }

        // -- IA Survey Detail Review --------------------------------------------
        composable(
            route = Routes.IA_SURVEY_REVIEW,
            arguments = listOf(navArgument("surveyId") { type = NavType.StringType })
        ) { backStack ->
            val surveyId = backStack.arguments?.getString("surveyId") ?: ""
            IASurveyDetailReviewScreen(
                surveyId = surveyId,
                onBack = { navController.popBackStack() },
                onActionComplete = { navController.popBackStack() }
            )
        }

        // -- Surveyor Rejection Acknowledgement ---------------------------------
        composable(
            route = Routes.SURVEYOR_REJECTION_ACK,
            arguments = listOf(navArgument("surveyId") { type = NavType.StringType })
        ) { backStack ->
            val surveyId = backStack.arguments?.getString("surveyId") ?: ""
            RejectionAckScreen(
                surveyId = surveyId,
                onBack = { navController.popBackStack() },
                onAcknowledge = { navController.popBackStack() },
                onResubmit = { id -> navController.navigate(Routes.surveyFlow(-1L)) }
            )
        }

        // -- Surveyor Assignment Detail -----------------------------------------
        composable(
            route = Routes.SURVEYOR_ASSIGNMENT_DETAIL,
            arguments = listOf(navArgument("assignmentId") { type = NavType.StringType })
        ) { backStack ->
            val assignmentId = backStack.arguments?.getString("assignmentId") ?: ""
            AssignmentDetailScreen(
                assignmentId = assignmentId,
                onBack = { navController.popBackStack() },
                onStartSurvey = { navController.navigate(Routes.surveyFlow(-1L)) }
            )
        }

        // -- Profile ------------------------------------------------------------
        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
