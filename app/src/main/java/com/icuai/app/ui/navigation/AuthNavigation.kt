package com.icuai.app.ui.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.icuai.app.ui.screens.auth.ForgotPasswordScreen
import com.icuai.app.ui.screens.auth.LoginScreen
import com.icuai.app.ui.screens.auth.RegisterScreen
import com.icuai.app.ui.viewmodel.AuthViewModel

/**
 * Navigation graph for authentication screens (Login, Register, Forgot Password).
 */
fun NavGraphBuilder.authGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    composable(Screen.Login.route) {
        val loginState by authViewModel.loginUiState.collectAsStateWithLifecycle()
        LoginScreen(
            uiState = loginState,
            isFirebaseConfigured = authViewModel.isFirebaseConfigured,
            onEmailChange = authViewModel::onLoginEmailChanged,
            onPasswordChange = authViewModel::onLoginPasswordChanged,
            onTogglePasswordVisibility = authViewModel::toggleLoginPasswordVisibility,
            onLoginClick = authViewModel::submitLogin,
            onForgotPasswordClick = {
                authViewModel.resetAuthMessages()
                navController.navigate(Screen.ForgotPassword.route)
            },
            onCreateAccountClick = {
                authViewModel.resetAuthMessages()
                navController.navigate(Screen.Register.route)
            }
        )
    }

    composable(Screen.Register.route) {
        val registerState by authViewModel.registerUiState.collectAsStateWithLifecycle()
        RegisterScreen(
            uiState = registerState,
            onFullNameChange = authViewModel::onRegisterNameChanged,
            onEmailChange = authViewModel::onRegisterEmailChanged,
            onPasswordChange = authViewModel::onRegisterPasswordChanged,
            onConfirmPasswordChange = authViewModel::onRegisterConfirmPasswordChanged,
            onTogglePasswordVisibility = authViewModel::toggleRegisterPasswordVisibility,
            onToggleConfirmPasswordVisibility = authViewModel::toggleRegisterConfirmPasswordVisibility,
            onRegisterClick = authViewModel::submitRegistration,
            onBackToLoginClick = {
                authViewModel.resetAuthMessages()
                navController.popBackStack()
            }
        )
    }

    composable(Screen.ForgotPassword.route) {
        val forgotState by authViewModel.forgotPasswordUiState.collectAsStateWithLifecycle()
        ForgotPasswordScreen(
            uiState = forgotState,
            onEmailChange = authViewModel::onForgotPasswordEmailChanged,
            onSendResetClick = authViewModel::submitPasswordReset,
            onBackToLoginClick = {
                authViewModel.resetAuthMessages()
                navController.popBackStack()
            }
        )
    }
}
