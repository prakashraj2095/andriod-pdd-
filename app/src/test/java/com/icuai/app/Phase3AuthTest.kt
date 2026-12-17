package com.icuai.app

import com.icuai.app.data.models.UserProfile
import com.icuai.app.data.models.UserRole
import com.icuai.app.data.models.UserStatus
import com.icuai.app.data.repository.AuthRepository
import com.icuai.app.data.repository.AuthResult
import com.icuai.app.data.repository.AuthSessionState
import com.icuai.app.ui.viewmodel.AuthValidator
import com.icuai.app.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeAuthRepository(
    override val isFirebaseConfigured: Boolean = true
) : AuthRepository {
    private val _sessionState = MutableStateFlow<AuthSessionState>(AuthSessionState.Unauthenticated)
    override val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    var loginCalls = 0
    var registerCalls = 0
    var resetCalls = 0
    var registeredEmails = mutableSetOf("existing@icuai.edu")

    override suspend fun login(email: String, password: String): AuthResult<UserProfile?> {
        loginCalls++
        return if (email.trim() == "student@icuai.edu" && password == "ValidPass1") {
            val profile = UserProfile(
                uid = "uid-123",
                displayName = "Test Student",
                email = "student@icuai.edu",
                role = UserRole.STUDENT,
                status = UserStatus.ACTIVE
            )
            _sessionState.value = AuthSessionState.Authenticated("uid-123", "student@icuai.edu", profile)
            AuthResult.Success(profile)
        } else {
            AuthResult.Error("Invalid email address or password.")
        }
    }

    override suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): AuthResult<UserProfile> {
        registerCalls++
        val normalized = email.trim()
        if (normalized in registeredEmails) {
            return AuthResult.Error("An account with this email address already exists.")
        }
        registeredEmails.add(normalized)
        val profile = UserProfile(
            uid = "uid-new",
            displayName = fullName.trim(),
            email = normalized,
            role = UserRole.STUDENT,
            status = UserStatus.ACTIVE
        )
        _sessionState.value = AuthSessionState.Authenticated("uid-new", normalized, profile)
        return AuthResult.Success(profile)
    }

    override suspend fun sendPasswordReset(email: String): AuthResult<Unit> {
        resetCalls++
        return if (email.trim() in registeredEmails) {
            AuthResult.Success(Unit)
        } else {
            AuthResult.Error("No active account found for this email address.")
        }
    }

    override suspend fun refreshUserProfile(): AuthResult<UserProfile?> = AuthResult.Success(null)

    override suspend fun logout() {
        _sessionState.value = AuthSessionState.Unauthenticated
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class Phase3AuthTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun authValidator_enforcesRegistrationRules() {
        assertNotNull(AuthValidator.validateFullName(""))
        assertNotNull(AuthValidator.validateFullName("A"))
        assertNull(AuthValidator.validateFullName("Priya Sharma"))

        assertNotNull(AuthValidator.validateEmail("bad-email"))
        assertNull(AuthValidator.validateEmail("priya@icuai.edu"))

        assertNotNull(AuthValidator.validateRegistrationPassword("short1A"))
        assertNotNull(AuthValidator.validateRegistrationPassword("alllowercase1"))
        assertNotNull(AuthValidator.validateRegistrationPassword("ALLUPPERCASE1"))
        assertNotNull(AuthValidator.validateRegistrationPassword("NoDigitsHere"))
        assertNull(AuthValidator.validateRegistrationPassword("StrongPass1"))

        assertNotNull(AuthValidator.validateConfirmPassword("StrongPass1", "Mismatch1"))
        assertNull(AuthValidator.validateConfirmPassword("StrongPass1", "StrongPass1"))
    }

    @Test
    fun userProfile_registrationMap_enforcesStudentRoleAndNoPassword() {
        val map = UserProfile.newStudentRegistrationMap(
            uid = "uid-999",
            displayName = "  Asha Rao  ",
            email = "  asha@icuai.edu  "
        )
        assertEquals("uid-999", map[UserProfile.FIELD_UID])
        assertEquals("Asha Rao", map[UserProfile.FIELD_DISPLAY_NAME])
        assertEquals("asha@icuai.edu", map[UserProfile.FIELD_EMAIL])
        assertEquals("STUDENT", map[UserProfile.FIELD_ROLE])
        assertEquals("ACTIVE", map[UserProfile.FIELD_STATUS])
        assertFalse(map.containsKey("password"))
    }

    @Test
    fun authViewModel_loginRegisterResetAndLogout_flowCorrectly() = runTest(testDispatcher) {
        val repo = FakeAuthRepository()
        val viewModel = AuthViewModel(repo)

        // Invalid login blocked before calling repository
        viewModel.onLoginEmailChanged("invalid")
        viewModel.onLoginPasswordChanged("")
        viewModel.submitLogin()
        advanceUntilIdle()
        assertEquals(0, repo.loginCalls)
        assertNotNull(viewModel.loginUiState.value.emailError)
        assertNotNull(viewModel.loginUiState.value.passwordError)

        // Invalid credentials show error
        viewModel.onLoginEmailChanged("student@icuai.edu")
        viewModel.onLoginPasswordChanged("WrongPass1")
        viewModel.submitLogin()
        advanceUntilIdle()
        assertEquals(1, repo.loginCalls)
        assertNotNull(viewModel.loginUiState.value.errorMessage)
        assertEquals(AuthSessionState.Unauthenticated, viewModel.sessionState.value)

        // Valid login transitions session to Authenticated
        viewModel.onLoginPasswordChanged("ValidPass1")
        viewModel.submitLogin()
        advanceUntilIdle()
        assertTrue(viewModel.sessionState.value is AuthSessionState.Authenticated)
        assertEquals("", viewModel.loginUiState.value.password)

        // Logout transitions back to Unauthenticated
        viewModel.logout()
        advanceUntilIdle()
        assertEquals(AuthSessionState.Unauthenticated, viewModel.sessionState.value)

        // Duplicate email registration returns error
        viewModel.onRegisterNameChanged("Test User")
        viewModel.onRegisterEmailChanged("existing@icuai.edu")
        viewModel.onRegisterPasswordChanged("ValidPass1")
        viewModel.onRegisterConfirmPasswordChanged("ValidPass1")
        viewModel.submitRegistration()
        advanceUntilIdle()
        assertNotNull(viewModel.registerUiState.value.errorMessage)

        // New registration creates STUDENT session
        viewModel.onRegisterEmailChanged("newstudent@icuai.edu")
        viewModel.submitRegistration()
        advanceUntilIdle()
        val authState = viewModel.sessionState.value as AuthSessionState.Authenticated
        assertEquals(UserRole.STUDENT, authState.profile?.role)
        assertNotNull(viewModel.registerUiState.value.successMessage)

        // Forgot password success
        viewModel.onForgotPasswordEmailChanged("newstudent@icuai.edu")
        viewModel.submitPasswordReset()
        advanceUntilIdle()
        assertNotNull(viewModel.forgotPasswordUiState.value.successMessage)
        assertNull(viewModel.forgotPasswordUiState.value.errorMessage)
    }
}
