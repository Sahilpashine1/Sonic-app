package com.sonicai.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── Dark Color Scheme ──────────────────────────────────────────────────────
val SonicAIColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = BackgroundDeep,
    primaryContainer = NeonCyanAlpha20,
    onPrimaryContainer = NeonCyan,

    secondary = NeonPurple,
    onSecondary = BackgroundDeep,
    secondaryContainer = NeonPurpleAlpha20,
    onSecondaryContainer = NeonPurple,

    tertiary = NeonPink,
    onTertiary = BackgroundDeep,

    background = BackgroundDeep,
    onBackground = TextPrimary,

    surface = BackgroundSurface,
    onSurface = TextPrimary,
    surfaceVariant = BackgroundCard,
    onSurfaceVariant = TextSecondary,

    outline = GlassBorder,
    outlineVariant = GlassFill,

    error = NeonPink,
    onError = BackgroundDeep
)

// ── Typography ─────────────────────────────────────────────────────────────
// Using system default sans-serif as fallback (Inter requires bundled font file)
val SonicAITypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        letterSpacing = (-1).sp,
        color = TextPrimary
    ),
    displayMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        letterSpacing = (-0.5).sp,
        color = TextPrimary
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        color = TextPrimary
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        color = TextPrimary
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        letterSpacing = 0.15.sp,
        color = TextPrimary
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        letterSpacing = 0.5.sp,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 0.25.sp,
        color = TextSecondary
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        letterSpacing = 0.4.sp,
        color = TextTertiary
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 0.1.sp,
        color = NeonCyan
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.5.sp,
        color = TextSecondary
    )
)

// ── Theme Composable ───────────────────────────────────────────────────────
@Composable
fun SonicAITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SonicAIColorScheme,
        typography = SonicAITypography,
        content = content
    )
}
