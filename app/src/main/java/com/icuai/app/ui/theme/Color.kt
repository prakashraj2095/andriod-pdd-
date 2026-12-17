package com.icuai.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core Clinical Palette (Light Mode Default)
val IcuaiPrimary = Color(0xFF173B67)
val IcuaiSecondary = Color(0xFF287C91)
val IcuaiBackground = Color(0xFFF5F8FC)
val IcuaiSurface = Color(0xFFFFFFFF)
val IcuaiSurfaceVariant = Color(0xFFEDF2F7)
val IcuaiTextPrimary = Color(0xFF172B43)
val IcuaiTextSecondary = Color(0xFF718096)
val IcuaiSuccess = Color(0xFF23865B)
val IcuaiWarning = Color(0xFFD9942B)
val IcuaiError = Color(0xFFC74747)
val IcuaiBorder = Color(0xFFE2E8F0)

// Supporting Light Container Tokens
val IcuaiPrimaryContainer = Color(0xFFD9E5F5)
val IcuaiOnPrimaryContainer = Color(0xFF0B2240)
val IcuaiSecondaryContainer = Color(0xFFD5EEF3)
val IcuaiOnSecondaryContainer = Color(0xFF0E3F4B)
val IcuaiSuccessContainer = Color(0xFFDDF3E9)
val IcuaiOnSuccessContainer = Color(0xFF0D442B)
val IcuaiWarningContainer = Color(0xFFFCF0DA)
val IcuaiOnWarningContainer = Color(0xFF5C3A05)
val IcuaiErrorContainer = Color(0xFFFBE6E6)
val IcuaiOnErrorContainer = Color(0xFF6B1818)

// Dark Mode Clinical Palette
val IcuaiDarkPrimary = Color(0xFF8BB8F0)
val IcuaiDarkOnPrimary = Color(0xFF0A2444)
val IcuaiDarkPrimaryContainer = Color(0xFF173B67)
val IcuaiDarkOnPrimaryContainer = Color(0xFFD9E5F5)
val IcuaiDarkSecondary = Color(0xFF6EC7DC)
val IcuaiDarkOnSecondary = Color(0xFF06343F)
val IcuaiDarkSecondaryContainer = Color(0xFF1C5C6C)
val IcuaiDarkOnSecondaryContainer = Color(0xFFD5EEF3)
val IcuaiDarkBackground = Color(0xFF0E1724)
val IcuaiDarkSurface = Color(0xFF152233)
val IcuaiDarkSurfaceVariant = Color(0xFF1E2F44)
val IcuaiDarkTextPrimary = Color(0xFFEAF0F7)
val IcuaiDarkTextSecondary = Color(0xFF9FB0C4)
val IcuaiDarkBorder = Color(0xFF2B3F59)
val IcuaiDarkSuccess = Color(0xFF6CD3A3)
val IcuaiDarkSuccessContainer = Color(0xFF195138)
val IcuaiDarkOnSuccessContainer = Color(0xFFDDF3E9)
val IcuaiDarkWarning = Color(0xFFF2B95E)
val IcuaiDarkWarningContainer = Color(0xFF4F3409)
val IcuaiDarkOnWarningContainer = Color(0xFFFCF0DA)
val IcuaiDarkError = Color(0xFFEB7A7A)
val IcuaiDarkOnError = Color(0xFF4F1111)
val IcuaiDarkErrorContainer = Color(0xFF7D2424)
val IcuaiDarkOnErrorContainer = Color(0xFFFBE6E6)

@Immutable
data class IcuaiExtendedColors(
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val onErrorContainer: Color
)

val LightIcuaiExtendedColors = IcuaiExtendedColors(
    textPrimary = IcuaiTextPrimary,
    textSecondary = IcuaiTextSecondary,
    border = IcuaiBorder,
    success = IcuaiSuccess,
    successContainer = IcuaiSuccessContainer,
    onSuccessContainer = IcuaiOnSuccessContainer,
    warning = IcuaiWarning,
    warningContainer = IcuaiWarningContainer,
    onWarningContainer = IcuaiOnWarningContainer,
    error = IcuaiError,
    errorContainer = IcuaiErrorContainer,
    onErrorContainer = IcuaiOnErrorContainer
)

val DarkIcuaiExtendedColors = IcuaiExtendedColors(
    textPrimary = IcuaiDarkTextPrimary,
    textSecondary = IcuaiDarkTextSecondary,
    border = IcuaiDarkBorder,
    success = IcuaiDarkSuccess,
    successContainer = IcuaiDarkSuccessContainer,
    onSuccessContainer = IcuaiDarkOnSuccessContainer,
    warning = IcuaiDarkWarning,
    warningContainer = IcuaiDarkWarningContainer,
    onWarningContainer = IcuaiDarkOnWarningContainer,
    error = IcuaiDarkError,
    errorContainer = IcuaiDarkErrorContainer,
    onErrorContainer = IcuaiDarkOnErrorContainer
)

val LocalIcuaiColors = staticCompositionLocalOf { LightIcuaiExtendedColors }
