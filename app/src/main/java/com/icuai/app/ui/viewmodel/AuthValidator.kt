package com.icuai.app.ui.viewmodel

/**
 * Pure Kotlin validation rules for authentication forms.
 */
object AuthValidator {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateFullName(fullName: String): String? {
        val trimmed = fullName.trim()
        return when {
            trimmed.isEmpty() -> "Full name is required."
            trimmed.length < 2 -> "Enter at least 2 characters."
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email address is required."
            !EMAIL_REGEX.matches(trimmed) -> "Enter a valid email address."
            else -> null
        }
    }

    fun validateLoginPassword(password: String): String? {
        return when {
            password.isEmpty() -> "Password is required."
            password.length < 6 -> "Password must be at least 6 characters."
            else -> null
        }
    }

    fun validateRegistrationPassword(password: String): String? {
        return when {
            password.isEmpty() -> "Password is required."
            password.length < 8 -> "Password must be at least 8 characters."
            password.none { it.isUpperCase() } -> "Include at least one uppercase letter."
            password.none { it.isLowerCase() } -> "Include at least one lowercase letter."
            password.none { it.isDigit() } -> "Include at least one number."
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isEmpty() -> "Confirm your password."
            password != confirmPassword -> "Passwords do not match."
            else -> null
        }
    }
}
