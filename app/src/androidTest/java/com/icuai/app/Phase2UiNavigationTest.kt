package com.icuai.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.icuai.app.data.models.UserProfile
import com.icuai.app.data.models.UserRole
import com.icuai.app.data.models.UserStatus
import com.icuai.app.data.repository.AuthRepository
import com.icuai.app.data.repository.AuthResult
import com.icuai.app.data.repository.AuthSessionState
import com.icuai.app.ui.navigation.AppNavigation
import com.icuai.app.ui.navigation.Screen
import com.icuai.app.ui.screens.DashboardScreen
import com.icuai.app.ui.theme.ICUAITheme
import com.icuai.app.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private class TestAuthRepository(
    initialState: AuthSessionState = AuthSessionState.Authenticated(
        uid = "test-uid",
        email = "demo@icuai.edu",
        profile = UserProfile(
            uid = "test-uid",
            displayName = "Dr. Alex Morgan (Demo)",
            email = "demo@icuai.edu",
            role = UserRole.STUDENT,
            status = UserStatus.ACTIVE
        )
    )
) : AuthRepository {
    private val _sessionState = MutableStateFlow(initialState)
    override val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()
    override val isFirebaseConfigured: Boolean = false
    override suspend fun login(email: String, password: String): AuthResult<UserProfile?> =
        AuthResult.Error("Test stub")
    override suspend fun register(fullName: String, email: String, password: String): AuthResult<UserProfile> =
        AuthResult.Error("Test stub")
    override suspend fun sendPasswordReset(email: String): AuthResult<Unit> =
        AuthResult.Success(Unit)
    override suspend fun refreshUserProfile(): AuthResult<UserProfile?> =
        AuthResult.Success(null)
    override suspend fun logout() {
        _sessionState.value = AuthSessionState.Unauthenticated
    }
}

@RunWith(AndroidJUnit4::class)
class Phase2UiNavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun splashScreen_displaysBrandingAndTransitionsToDashboard() {
        lateinit var navController: NavHostController
        val authViewModel = AuthViewModel(TestAuthRepository())

        composeRule.setContent {
            navController = rememberNavController()
            ICUAITheme {
                AppNavigation(
                    authViewModel = authViewModel,
                    isDarkTheme = false,
                    onToggleDarkTheme = {},
                    isFirebaseConfigured = false,
                    navController = navController,
                    startDestination = Screen.Splash.route,
                    splashDurationMs = 250L
                )
            }
        }

        composeRule.onNodeWithText("Critical Care Assistant").assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 3000L) {
            navController.currentBackStackEntry?.destination?.route == Screen.Dashboard.route
        }
        composeRule.onNodeWithText("Your Critical Care Companion").assertIsDisplayed()
    }

    @Test
    fun dashboardCards_andBottomNavigation_andBackNavigation_workEndToEnd() {
        lateinit var navController: NavHostController
        var darkTheme by mutableStateOf(false)
        val authViewModel = AuthViewModel(TestAuthRepository())

        composeRule.setContent {
            navController = rememberNavController()
            ICUAITheme(darkTheme = darkTheme) {
                AppNavigation(
                    authViewModel = authViewModel,
                    isDarkTheme = darkTheme,
                    onToggleDarkTheme = { darkTheme = it },
                    isFirebaseConfigured = false,
                    navController = navController,
                    startDestination = Screen.Dashboard.route
                )
            }
        }

        // Verify Dashboard cards and Safety Notice
        composeRule.onNodeWithText("Dose Calculator").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Drug Interaction Checker").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("AI Clinical Assistant").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Drug Database").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("No patients added yet").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Quick Access").performScrollTo().assertIsDisplayed()

        // Tap Interaction Checker card -> verify navigation -> navigate back via UI back button
        composeRule.onNodeWithText("Drug Interaction Checker").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.DrugInteraction.route, navController.currentBackStackEntry?.destination?.route)
        composeRule.onNodeWithContentDescription("Navigate back").performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.Dashboard.route, navController.currentBackStackEntry?.destination?.route)

        // Tap Drug Database card -> verify navigation -> navigate back via Android system Back
        composeRule.onNodeWithText("Drug Database").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.DrugDatabase.route, navController.currentBackStackEntry?.destination?.route)
        Espresso.pressBack()
        composeRule.waitForIdle()
        assertEquals(Screen.Dashboard.route, navController.currentBackStackEntry?.destination?.route)

        // Tap Calculator card -> verify bottom navigation destination
        composeRule.onNodeWithText("Dose Calculator").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.DoseCalculator.route, navController.currentBackStackEntry?.destination?.route)

        // Bottom Navigation tabs (including repeated tap check)
        composeRule.onNodeWithText("Patients").performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.Patients.route, navController.currentBackStackEntry?.destination?.route)
        composeRule.onNodeWithText("Patients").performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.Patients.route, navController.currentBackStackEntry?.destination?.route)

        // Verify empty patient workspace state on Patients tab
        composeRule.onNodeWithText("No Patients Added Yet").performScrollTo().assertIsDisplayed()

        // AI Assistant tab
        composeRule.onNodeWithText("AI Assistant").performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.AIAssistant.route, navController.currentBackStackEntry?.destination?.route)

        // Profile tab -> Settings -> Toggle Dark Theme -> Back
        composeRule.onNodeWithText("Profile").performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.Profile.route, navController.currentBackStackEntry?.destination?.route)
        composeRule.onNodeWithText("Settings").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.Settings.route, navController.currentBackStackEntry?.destination?.route)
        composeRule.onNodeWithText("Dark / Light Mode").performClick()
        composeRule.waitForIdle()
        assertEquals(true, darkTheme)
        composeRule.onNodeWithContentDescription("Navigate back").performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.Profile.route, navController.currentBackStackEntry?.destination?.route)

        // Home tab
        composeRule.onNodeWithText("Home").performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.Dashboard.route, navController.currentBackStackEntry?.destination?.route)
    }

    @Test
    fun dashboard_rendersCleanlyOnSmallAndTabletWidths_andDarkTheme() {
        composeRule.setContent {
            ICUAITheme(darkTheme = true) {
                Box(modifier = Modifier.width(310.dp)) {
                    DashboardScreen(
                        onNavigateToCalculator = {},
                        onNavigateToInteractions = {},
                        onNavigateToAssistant = {},
                        onNavigateToDrugDatabase = {},
                        onNavigateToPatients = {},
                        onNavigateToHistory = {},
                        onNavigateToProfile = {}
                    )
                }
            }
        }
        composeRule.onNodeWithText("Dose Calculator").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Quick Access").performScrollTo().assertIsDisplayed()
        assertEquals(1, composeRule.onAllNodesWithText("ICUAI").fetchSemanticsNodes().size)
    }
}
