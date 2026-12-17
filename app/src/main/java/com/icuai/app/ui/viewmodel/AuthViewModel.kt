package com.icuai.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.icuai.app.data.repository.AuthRepository
import com.icuai.app.data.repository.AuthResult
import com.icuai.app.data.repository.AuthSessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val sessionState: StateFlow<AuthSessionState> = authRepository.sessionState
    val isFirebaseConfigured: Boolean
        get() = authRepository.isFirebaseConfigured

    private val _loginUiState = MutableStateFlow(LoginUiState())
    val loginUiState: StateFlow<LoginUiState> = _loginUiState.asStateFlow()

    private val _registerUiState = MutableStateFlow(RegisterUiState())
    val registerUiState: StateFlow<RegisterUiState> = _registerUiState.asStateFlow()

    private val _forgotPasswordUiState = MutableStateFlow(ForgotPasswordUiState())
    val forgotPasswordUiState: StateFlow<ForgotPasswordUiState> = _forgotPasswordUiState.asStateFlow()

    // --- Login Actions ---

    fun onLoginEmailChanged(value: String) {
        _loginUiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onLoginPasswordChanged(value: String) {
        _loginUiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun toggleLoginPasswordVisibility() {
        _loginUiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun submitLogin() {
        val current = _loginUiState.value
        if (current.isLoading) return

        val emailError = AuthValidator.validateEmail(current.email)
        val passwordError = AuthValidator.validateLoginPassword(current.password)
        if (emailError != null || passwordError != null) {
            _loginUiState.update {
                it.copy(emailError = emailError, passwordError = passwordError)
            }
            return
        }

        viewModelScope.launch {
            _loginUiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.login(current.email, current.password)) {
                is AuthResult.Success -> {
                    _loginUiState.update { it.copy(isLoading = false, password = "") }
                }
                is AuthResult.Error -> {
                    _loginUiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    // --- Registration Actions ---

    fun onRegisterNameChanged(value: String) {
        _registerUiState.update {
            it.copy(fullName = value, fullNameError = null, errorMessage = null, successMessage = null)
        }
    }

    fun onRegisterEmailChanged(value: String) {
        _registerUiState.update {
            it.copy(email = value, emailError = null, errorMessage = null, successMessage = null)
        }
    }

    fun onRegisterPasswordChanged(value: String) {
        _registerUiState.update {
            it.copy(password = value, passwordError = null, errorMessage = null, successMessage = null)
        }
    }

    fun onRegisterConfirmPasswordChanged(value: String) {
        _registerUiState.update {
            it.copy(
                confirmPassword = value,
                confirmPasswordError = null,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun toggleRegisterPasswordVisibility() {
        _registerUiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleRegisterConfirmPasswordVisibility() {
        _registerUiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun submitRegistration() {
        val current = _registerUiState.value
        if (current.isLoading) return

        val nameError = AuthValidator.validateFullName(current.fullName)
        val emailError = AuthValidator.validateEmail(current.email)
        val passwordError = AuthValidator.validateRegistrationPassword(current.password)
        val confirmError = AuthValidator.validateConfirmPassword(current.password, current.confirmPassword)

        if (nameError != null || emailError != null || passwordError != null || confirmError != null) {
            _registerUiState.update {
                it.copy(
                    fullNameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError
                )
            }
            return
        }

        viewModelScope.launch {
            _registerUiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null)
            }
            when (
                val result = authRepository.register(
                    fullName = current.fullName,
                    email = current.email,
                    password = current.password
                )
            ) {
                is AuthResult.Success -> {
                    _registerUiState.update {
                        it.copy(
                            isLoading = false,
                            password = "",
                            confirmPassword = "",
                            successMessage = "Account created for ${result.data.displayName} (Role: ${result.data.role.value})."
                        )
                    }
                }
                is AuthResult.Error -> {
                    _registerUiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    // --- Forgot Password Actions ---

    fun onForgotPasswordEmailChanged(value: String) {
        _forgotPasswordUiState.update {
            it.copy(email = value, emailError = null, errorMessage = null, successMessage = null)
        }
    }

    fun submitPasswordReset() {
        val current = _forgotPasswordUiState.value
        if (current.isLoading) return

        val emailError = AuthValidator.validateEmail(current.email)
        if (emailError != null) {
            _forgotPasswordUiState.update { it.copy(emailError = emailError) }
            return
        }

        viewModelScope.launch {
            _forgotPasswordUiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null)
            }
            when (val result = authRepository.sendPasswordReset(current.email)) {
                is AuthResult.Success -> {
                    _forgotPasswordUiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Password reset instructions were sent to ${current.email.trim()}."
                        )
                    }
                }
                is AuthResult.Error -> {
                    _forgotPasswordUiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun resetAuthMessages() {
        _loginUiState.update { it.copy(errorMessage = null) }
        _registerUiState.update { it.copy(errorMessage = null, successMessage = null) }
        _forgotPasswordUiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            authRepository.refreshUserProfile()
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _loginUiState.value = LoginUiState()
            _registerUiState.value = RegisterUiState()
            _forgotPasswordUiState.value = ForgotPasswordUiState()
        }
    }

    companion object {
        fun factory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(authRepository) as T
                }
            }
    }
}
