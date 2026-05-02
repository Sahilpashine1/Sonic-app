package com.sonicai.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import android.graphics.BlurMaskFilter
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sonicai.app.ui.theme.*

/**
 * GlassCard — the signature glassmorphism card for SonicAI.
 *
 * Features:
 * - Translucent dark background
 * - Subtle neon border (cyan or purple depending on [isActive])
 * - Optional neon glow shadow effect
 * - Smooth rounded corners (24dp default)
 *
 * @param modifier      Standard modifier for sizing/placement
 * @param isActive      When true, highlights border with neon cyan color
 * @param glowColor     Custom glow color (defaults to NeonCyan)
 * @param cornerRadius  Card corner radius in dp
 * @param content       Card content composable lambda
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    glowColor: Color = NeonCyan,
    cornerRadius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderColor = if (isActive) glowColor.copy(alpha = 0.5f) else GlassBorder

    Box(
        modifier = modifier
            .then(
                if (isActive) Modifier.neonGlow(glowColor, cornerRadius) else Modifier
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.07f),
                        Color.White.copy(alpha = 0.03f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        borderColor,
                        borderColor.copy(alpha = 0.2f)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}

/**
 * Adds a neon glow shadow behind the composable.
 * Implemented as a custom drawBehind that renders a blurred colored rectangle.
 */
fun Modifier.neonGlow(
    glowColor: Color,
    cornerRadius: Dp = 24.dp,
    glowRadius: Dp = 12.dp,
    glowAlpha: Float = 0.4f
): Modifier = this.drawBehind {
    drawIntoCanvas { canvas ->
        val paint = Paint().apply {
            asFrameworkPaint().apply {
                isAntiAlias = true
                color = android.graphics.Color.TRANSPARENT
                setShadowLayer(
                    glowRadius.toPx(),
                    0f, 0f,
                    android.graphics.Color.argb(
                        (glowAlpha * 255).toInt(),
                        android.graphics.Color.red(glowColor.toArgb()),
                        android.graphics.Color.green(glowColor.toArgb()),
                        android.graphics.Color.blue(glowColor.toArgb())
                    )
                )
            }
        }
        canvas.drawRoundRect(
            left = 0f, top = 0f,
            right = size.width, bottom = size.height,
            radiusX = cornerRadius.toPx(),
            radiusY = cornerRadius.toPx(),
            paint = paint
        )
    }
}

/**
 * A simple gradient glass card variant with a two-color neon gradient border.
 */
@Composable
fun GradientGlassCard(
    modifier: Modifier = Modifier,
    startColor: Color = NeonCyan,
    endColor: Color = NeonPurple,
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                color = BackgroundCard,
                shape = shape
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(startColor.copy(alpha = 0.6f), endColor.copy(alpha = 0.4f))
                ),
                shape = shape
            ),
        content = content
    )
}
