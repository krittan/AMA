package com.aei.academicapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightScheme = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEFF4FF),
    onPrimaryContainer = Color(0xFF1A3C8F),
    secondary = Color(0xFF2563EB),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF14171C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF14171C),
    surfaceVariant = Color(0xFFF5F6F8),
    onSurfaceVariant = Color(0xFF5B6270),
    outline = Color(0xFF8C93A1),
    outlineVariant = Color(0xFFE5E7EB),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDECEC),
    onErrorContainer = Color(0xFF5C0F0B),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFF5F6F8)
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF5B8CF5),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF1E2B4D),
    onPrimaryContainer = Color(0xFFDCE6FF),
    secondary = Color(0xFF5B8CF5),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFF0F1115),
    onBackground = Color(0xFFECEEF2),
    surface = Color(0xFF1A1D24),
    onSurface = Color(0xFFECEEF2),
    surfaceVariant = Color(0xFF232730),
    onSurfaceVariant = Color(0xFFA9AFBC),
    outline = Color(0xFF5A6070),
    outlineVariant = Color(0xFF2E333D),
    error = Color(0xFFF2877F),
    onError = Color(0xFF3A0B07),
    errorContainer = Color(0xFF3D1F1D),
    onErrorContainer = Color(0xFFF9DEDC),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color(0xFF0F1115),
    surfaceContainerLow = Color(0xFF16191F),
    surfaceContainer = Color(0xFF1A1D24),
    surfaceContainerHigh = Color(0xFF232730),
    surfaceContainerHighest = Color(0xFF2B303A)
)

@Composable
fun AcademicManagementAppTheme(content: @Composable () -> Unit) {
    val system = isSystemInDarkTheme()
    val dark = when (AppPrefs.themeMode) {
        "dark" -> true
        "light" -> false
        else -> system
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    CompositionLocalProvider(LocalAppDark provides dark) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            typography = Typography,
            content = content
        )
    }
}