package com.icuai.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = IcuaiPrimary,
    onPrimary = Color.White,
    primaryContainer = IcuaiPrimaryContainer,
    onPrimaryContainer = IcuaiOnPrimaryContainer,
    secondary = IcuaiSecondary,
    onSecondary = Color.White,
    secondaryContainer = IcuaiSecondaryContainer,
    onSecondaryContainer = IcuaiOnSecondaryContainer,
    tertiary = IcuaiSuccess,
    onTertiary = Color.White,
    tertiaryContainer = IcuaiSuccessContainer,
    onTertiaryContainer = IcuaiOnSuccessContainer,
    background = IcuaiBackground,
    onBackground = IcuaiTextPrimary,
    surface = IcuaiSurface,
    onSurface = IcuaiTextPrimary,
    surfaceVariant = IcuaiSurfaceVariant,
    onSurfaceVariant = IcuaiTextSecondary,
    outline = IcuaiBorder,
    outlineVariant = IcuaiBorder,
    error = IcuaiError,
    onError = Color.White,
    errorContainer = IcuaiErrorContainer,
    onErrorContainer = IcuaiOnErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = IcuaiDarkPrimary,
    onPrimary = IcuaiDarkOnPrimary,
    primaryContainer = IcuaiDarkPrimaryContainer,
    onPrimaryContainer = IcuaiDarkOnPrimaryContainer,
    secondary = IcuaiDarkSecondary,
    onSecondary = IcuaiDarkOnSecondary,
    secondaryContainer = IcuaiDarkSecondaryContainer,
    onSecondaryContainer = IcuaiDarkOnSecondaryContainer,
    tertiary = IcuaiDarkSuccess,
    onTertiary = Color(0xFF083922),
    tertiaryContainer = IcuaiDarkSuccessContainer,
    onTertiaryContainer = IcuaiDarkOnSuccessContainer,
    background = IcuaiDarkBackground,
    onBackground = IcuaiDarkTextPrimary,
    surface = IcuaiDarkSurface,
    onSurface = IcuaiDarkTextPrimary,
    surfaceVariant = IcuaiDarkSurfaceVariant,
    onSurfaceVariant = IcuaiDarkTextSecondary,
    outline = IcuaiDarkBorder,
    outlineVariant = IcuaiDarkBorder,
    error = IcuaiDarkError,
    onError = IcuaiDarkOnError,
    errorContainer = IcuaiDarkErrorContainer,
    onErrorContainer = IcuaiDarkOnErrorContainer
)

object ICUAITheme {
    val colors: IcuaiExtendedColors
        @Composable
        get() = LocalIcuaiColors.current
}

/**
 * Primary Material 3 theme for ICUAI.
 * Defaults to light mode and preserves the clinical brand palette unless dynamicColor is requested.
 */
@Composable
fun ICUAITheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extendedColors = if (darkTheme) DarkIcuaiExtendedColors else LightIcuaiExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalIcuaiColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = IcuaiTypography,
            shapes = IcuaiShapes,
            content = content
        )
    }
}
