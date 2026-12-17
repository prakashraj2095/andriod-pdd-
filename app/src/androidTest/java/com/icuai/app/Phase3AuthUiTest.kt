package com.icuai.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.icuai.app.data.models.UserProfile
import com.icuai.app.data.models.UserRole
import com.icuai.app.data.models.UserStatus
import com.icuai.app.data.repository.AuthRepository
import com.icuai.app.data.repository.AuthResult
import com.icuai.app.data.repository.AuthSessionState
import com.icuai.app.ui.navigation.AppNavigation
import com.icuai.app.ui.navigation.Screen
import com.icuai.app.ui.theme.ICUAITheme
import com.icuai.app.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private class FakeUiAuthRepository : AuthRepository {
    private val _sessionState = MutableStateFlow<AuthSessionState>(AuthSessionState.Unauthenticated)
    override val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()
    override val isFirebaseConfigured: Boolean = true

    override suspend fun login(email: String, password: String): AuthResult<UserProfile?> {
        val profile = UserProfile(
            uid = "ui-uid-1",
            displayName = "Priya Nair",
            email = email.trim(),
            role = UserRole.STUDENT,
            status = UserStatus.ACTIVE
        )
        _sessionState.value = AuthSessionState.Authenticated("ui-uid-1", email.trim(), profile)
        return AuthResult.Success(profile)
    }

    override suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): AuthResult<UserProfile> {
        val profile = UserProfile(
            uid = "ui-uid-2",
            displayName = fullName.trim(),
            email = email.trim(),
            role = UserRole.STUDENT,
            status = UserStatus.ACTIVE
        )
        _sessionState.value = AuthSessionState.Authenticated("ui-uid-2", email.trim(), profile)
        return AuthResult.Success(profile)
    }

    override suspend fun sendPasswordReset(email: String): AuthResult<Unit> =
        AuthResult.Success(Unit)

    override suspend fun refreshUserProfile(): AuthResult<UserProfile?> =
        AuthResult.Success(null)

    override suspend fun logout() {
        _sessionState.value = AuthSessionState.Unauthenticated
    }
}

@RunWith(AndroidJUnit4::class)
class Phase3AuthUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun unauthenticatedSplash_routesToLogin_thenRegister_ForgotPassword_andLogout() {
        lateinit var navController: NavHostController
        val authViewModel = AuthViewModel(FakeUiAuthRepository())

        composeRule.setContent {
            navController = rememberNavController()
            ICUAITheme {
                AppNavigation(
                    authViewModel = authViewModel,
                    isDarkTheme = false,
                    onToggleDarkTheme = {},
                    isFirebaseConfigured = true,
                    navController = navController,
                    startDestination = Screen.Splash.route,
                    splashDurationMs = 200L
                )
            }
        }

        // Splash -> Login (since unauthenticated)
        composeRule.waitUntil(timeoutMillis = 3000L) {
            navController.currentBackStackEntry?.destination?.route == Screen.Login.route
        }
        composeRule.onNodeWithText("Welcome back").assertIsDisplayed()

        // Navigate to Forgot Password and back
        composeRule.onNodeWithText("Forgot password?").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.ForgotPassword.route, navController.currentBackStackEntry?.destination?.route)
        composeRule.onNodeWithContentDescription("Navigate back").performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.Login.route, navController.currentBackStackEntry?.destination?.route)

        // Navigate to Register and back
        composeRule.onNodeWithText("Create account").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(Screen.Register.route, navController.currentBackStackEntry?.destination?.route)
        composeRule.onNodeWithText("Student").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Navigate back").performClick()
        composeRule.waitForIdle()

        // Sign in -> Dashboard
        composeRule.onNodeWithText("dr.ananya.rao@icuai.edu").performTextInput("priya@icuai.edu")
        composeRule.onNodeWithText("Enter your password").performTextInput("StrongPass1")
        composeRule.onNodeWithText("Login").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 3000L) {
            navController.currentBackStackEntry?.destination?.route == Screen.Dashboard.route
        }
        composeRule.onNodeWithText("Good morning, Priya Nair").assertIsDisplayed()

        // Profile -> Logout -> Confirm -> returns to Login
        composeRule.onNodeWithText("Profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Logout").performScrollTo().performClick()
        composeRule.onNodeWithText("Sign Out of ICUAI?").assertIsDisplayed()
        composeRule.onNodeWithText("Sign Out").performClick()

        composeRule.waitUntil(timeoutMillis = 3000L) {
            navController.currentBackStackEntry?.destination?.route == Screen.Login.route
        }
    }
}
