package com.sonicai.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sonicai.app.ui.theme.NeonCyan
import com.sonicai.app.ui.theme.NeonPurple
import kotlin.math.abs
import kotlin.math.sin

/**
 * AudioVisualizer — animated equalizer bars that react to audio playback.
 *
 * When [isPlaying] is true, bars animate at different speeds to simulate
 * a real frequency spectrum. When paused, bars slowly fall to rest.
 *
 * @param isPlaying     Whether audio is currently playing
 * @param barCount      Number of vertical bars (default 24)
 * @param primaryColor  Bar color (defaults to NeonCyan)
 * @param accentColor   Secondary bar color for alternating bars
 */
@Composable
fun AudioVisualizer(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    barCount: Int = 24,
    primaryColor: Color = NeonCyan,
    accentColor: Color = NeonPurple
) {
    // Animate an infinite time value for the wave
    val infiniteTransition = rememberInfiniteTransition(label = "visualizer")
    val animTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )

    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val barWidth = (canvasWidth / barCount) * 0.6f
        val spaceBetween = (canvasWidth / barCount) * 0.4f
        val maxBarHeight = canvasHeight * 0.9f
        val minBarHeight = canvasHeight * 0.08f
        val cornerRadius = barWidth / 2f

        for (i in 0 until barCount) {
            val x = i * (barWidth + spaceBetween) + spaceBetween / 2

            // Create a pseudo-random wave per bar using sin with phase shift
            val phase = i.toFloat() / barCount * 2 * Math.PI.toFloat()
            val wave1 = sin(animTime + phase)
            val wave2 = sin(animTime * 1.7f + phase * 0.8f)
            val wave = (wave1 * 0.6f + wave2 * 0.4f + 1f) / 2f

            val barHeight = if (isPlaying) {
                (minBarHeight + wave * (maxBarHeight - minBarHeight))
                    .coerceIn(minBarHeight, maxBarHeight)
            } else {
                minBarHeight + (maxBarHeight - minBarHeight) * 0.1f
            }

            // Alternate between primary and accent color
            val color = if (i % 3 == 0) accentColor else primaryColor
            val alpha = if (isPlaying) 0.9f else 0.3f

            drawRoundRect(
                color = color.copy(alpha = alpha),
                topLeft = Offset(x, canvasHeight - barHeight),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius)
            )
        }
    }
}

/**
 * CircularAudioVisualizer — concentric pulsing rings for the device card.
 * When playing, the rings pulse outward. When paused/idle, they stay still.
 */
@Composable
fun CircularAudioVisualizer(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    color: Color = NeonCyan,
    ringCount: Int = 3
) {
    val infiniteTransition = rememberInfiniteTransition(label = "rings")

    val scales = (0 until ringCount).map { i ->
        infiniteTransition.animateFloat(
            initialValue = 0.7f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1200 + i * 300,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ring_$i"
        )
    }

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = minOf(size.width, size.height) / 2f

        for (i in 0 until ringCount) {
            val scale = if (isPlaying) scales[i].value else 0.7f
            val radius = maxRadius * (0.5f + i * 0.15f) * scale
            val alpha = (1f - i * 0.25f) * if (isPlaying) 0.6f else 0.2f

            drawCircle(
                color = color.copy(alpha = alpha),
                center = center,
                radius = radius,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Center filled dot
        drawCircle(
            color = color.copy(alpha = if (isPlaying) 0.9f else 0.3f),
            center = center,
            radius = maxRadius * 0.2f
        )
    }
}
