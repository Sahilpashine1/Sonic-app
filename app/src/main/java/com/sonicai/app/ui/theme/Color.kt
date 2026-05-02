package com.sonicai.app.ui.theme

import androidx.compose.ui.graphics.Color

// ── Dark Background Palette ────────────────────────────────────────────────
val BackgroundDeep = Color(0xFF0A0A14)       // Deepest dark
val BackgroundSurface = Color(0xFF12121F)    // Elevated surfaces
val BackgroundCard = Color(0xFF1A1A2E)       // Card backgrounds

// ── Neon Primary: Electric Cyan ────────────────────────────────────────────
val NeonCyan = Color(0xFF00D4FF)
val NeonCyanDim = Color(0xFF0099BB)
val NeonCyanAlpha20 = Color(0x3300D4FF)
val NeonCyanAlpha10 = Color(0x1A00D4FF)

// ── Neon Secondary: Electric Purple ───────────────────────────────────────
val NeonPurple = Color(0xFF9B59FF)
val NeonPurpleDim = Color(0xFF6B3BBB)
val NeonPurpleAlpha20 = Color(0x339B59FF)
val NeonPurpleAlpha10 = Color(0x1A9B59FF)

// ── Accent Colors ──────────────────────────────────────────────────────────
val NeonPink = Color(0xFFFF6B9D)
val NeonGreen = Color(0xFF00FF94)
val NeonOrange = Color(0xFFFF9500)

// ── Text ───────────────────────────────────────────────────────────────────
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF8892A4)
val TextTertiary = Color(0xFF4A5568)
val TextDisabled = Color(0xFF2D3748)

// ── Glass / Overlay ────────────────────────────────────────────────────────
val GlassFill = Color(0x0DFFFFFF)         // 5% white overlay
val GlassBorder = Color(0x1AFFFFFF)       // 10% white border
val GlassBorderNeon = Color(0x3300D4FF)   // 20% cyan border for active cards
val OverlayDark = Color(0xCC000000)       // Scrim/overlay

// ── Battery Level Colors ───────────────────────────────────────────────────
val BatteryHigh = NeonGreen
val BatteryMedium = NeonOrange
val BatteryLow = NeonPink

// ── Gradient Stops ─────────────────────────────────────────────────────────
val GradientStart = NeonCyan
val GradientEnd = NeonPurple
