package com.icuai.app.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.icuai.app.ui.components.ICUAIAppBar
import com.icuai.app.ui.components.InfoCard
import com.icuai.app.ui.components.InputField
import com.icuai.app.ui.components.PrimaryButton
import com.icuai.app.ui.components.ResponsiveContentBox
import com.icuai.app.ui.components.SecondaryButton
import com.icuai.app.ui.components.WarningCard
import com.icuai.app.ui.theme.ICUAITheme
import com.icuai.app.ui.theme.IcuaiSpacing
import com.icuai.app.ui.viewmodel.ForgotPasswordUiState

@Composable
fun ForgotPasswordScreen(
    uiState: ForgotPasswordUiState,
    onEmailChange: (String) -> Unit,
    onSendResetClick: () -> Unit,
    onBackToLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        ICUAIAppBar(
            title = "Reset Password",
            subtitle = "Account Recovery",
            onBackClick = onBackToLoginClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(vertical = IcuaiSpacing.lg)
        ) {
            ResponsiveContentBox {
                Column(verticalArrangement = Arrangement.spacedBy(IcuaiSpacing.lg)) {
                    if (!uiState.errorMessage.isNullOrBlank()) {
                        WarningCard(
                            title = "Reset Request Failed",
                            message = uiState.errorMessage,
                            isError = true
                        )
                    }

                    if (!uiState.successMessage.isNullOrBlank()) {
                        InfoCard(
                            title = "Reset Email Sent",
                            icon = Icons.Rounded.MarkEmailRead,
                            containerColor = ICUAITheme.colors.successContainer
                        ) {
                            Text(
                                text = uiState.successMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ICUAITheme.colors.onSuccessContainer
                            )
                        }
                    }

                    InfoCard(title = "Recover Your Account") {
                        Text(
                            text = "Enter the email address registered with ICUAI. Firebase Authentication will send a password reset link if the account exists.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(IcuaiSpacing.md))

                        InputField(
                            label = "Email Address",
                            value = uiState.email,
                            onValueChange = onEmailChange,
                            placeholder = "name@institution.edu",
                            errorText = uiState.emailError,
                            leadingIcon = Icons.Outlined.Email,
                            enabled = !uiState.isLoading,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { onSendResetClick() })
                        )

                        Spacer(modifier = Modifier.height(IcuaiSpacing.md))

                        PrimaryButton(
                            text = if (uiState.isLoading) "Sending Email..." else "Send Password Reset Email",
                            onClick = onSendResetClick,
                            isLoading = uiState.isLoading,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    SecondaryButton(
                        text = "Back to Login",
                        onClick = onBackToLoginClick,
                        enabled = !uiState.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
