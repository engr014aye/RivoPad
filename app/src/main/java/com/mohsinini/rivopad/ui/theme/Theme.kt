package com.mohsinini.rivopad.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object RivoColors {
    val Background = Color(0xFFF8F9FA)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceElevated = Color(0xFFF1F5F9)
    val Navy = Color(0xFF0F172A)
    val Slate = Color(0xFF475569)
    val Muted = Color(0xFF64748B)
    val Blue = Color(0xFF2563EB)
    val BlueSoft = Color(0xFFDBEAFE)
    val Outline = Color(0xFFE2E8F0)
    val Danger = Color(0xFFDC2626)
    val DangerSoft = Color(0xFFFEE2E2)
    val GlassWhite = Color(0xD9FFFFFF)
    val GlassBorder = Color(0xE6FFFFFF)
}

private val RivoLightColorScheme = lightColorScheme(
    primary = RivoColors.Blue,
    onPrimary = Color.White,
    primaryContainer = RivoColors.BlueSoft,
    onPrimaryContainer = RivoColors.Navy,
    secondary = RivoColors.Navy,
    onSecondary = Color.White,
    secondaryContainer = RivoColors.SurfaceElevated,
    onSecondaryContainer = RivoColors.Navy,
    background = RivoColors.Background,
    onBackground = RivoColors.Navy,
    surface = RivoColors.Surface,
    onSurface = RivoColors.Navy,
    surfaceVariant = RivoColors.SurfaceElevated,
    onSurfaceVariant = RivoColors.Slate,
    outline = RivoColors.Outline,
    error = RivoColors.Danger,
    onError = Color.White
)

private val RivoTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp,
        color = RivoColors.Navy
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = RivoColors.Navy
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = RivoColors.Navy
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = RivoColors.Navy
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = RivoColors.Slate
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = RivoColors.Muted
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = RivoColors.Muted
    )
)

@Composable
fun RivoPadTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RivoLightColorScheme,
        typography = RivoTypography,
        content = content
    )
}
