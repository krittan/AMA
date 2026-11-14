package com.aei.academicapp.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalAppDark = staticCompositionLocalOf { false }

@Composable
private fun pick(light: Long, dark: Long): Color =
    Color(if (LocalAppDark.current) dark else light)

val AppBg: Color
    @Composable get() = pick(0xFFFFFFFF, 0xFF0F1115)
val AppSurface: Color
    @Composable get() = pick(0xFFFFFFFF, 0xFF1A1D24)
val SoftBg: Color
    @Composable get() = pick(0xFFF5F6F8, 0xFF232730)
val BorderGray: Color
    @Composable get() = pick(0xFFE5E7EB, 0xFF2E333D)
val AppBlue: Color
    @Composable get() = pick(0xFF2563EB, 0xFF5B8CF5)
val AppLightBlue: Color
    @Composable get() = pick(0xFFEFF4FF, 0xFF1E2B4D)
val DarkText: Color
    @Composable get() = pick(0xFF14171C, 0xFFECEEF2)
val BodyText: Color
    @Composable get() = pick(0xFF434B58, 0xFFC3C8D2)
val MutedText: Color
    @Composable get() = pick(0xFF757B86, 0xFF8D94A3)
val AppGray: Color
    @Composable get() = pick(0xFF6B7280, 0xFF9AA1AE)
val AlertRed: Color
    @Composable get() = pick(0xFFB3261E, 0xFFF2877F)
val AlertRedBg: Color
    @Composable get() = pick(0xFFFDECEC, 0xFF3D1F1D)
val UrgentBg: Color
    @Composable get() = pick(0xFFFFF4E5, 0xFF3D2E14)
val UrgentFg: Color
    @Composable get() = pick(0xFF9A5B00, 0xFFF0B85A)