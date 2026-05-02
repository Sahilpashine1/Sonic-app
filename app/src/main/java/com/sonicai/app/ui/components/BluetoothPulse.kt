package com.sonicai.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sonicai.app.data.model.ConnectionStatus
import com.sonicai.app.ui.theme.NeonCyan
import com.sonicai.app.ui.theme.NeonGreen
import com.sonicai.app.ui.theme.NeonPink

/**
 * BluetoothPulse — animated Bluetooth connection state indicator.
 *
 * - DISCONNECTED: Static dim circle
 * - CONNECTING: Expanding pulsing rings (blue/cyan)
 * - CONNECTED: Solid neon green glow
 * - FAILED: Brief pink flash
 *
 * @param status        Current connection status
 * @param size          Width/height of the animation canvas
 */
@Composable
fun BluetoothPulse(
    status: ConnectionStatus,
    modifier: Modifier = Modifier
) {
    val color = when (status) {
        ConnectionStatus.CONNECTED -> NeonGreen
        ConnectionStatus.CONNECTING -> NeonCyan
        ConnectionStatus.FAILED -> NeonPink
        ConnectionStatus.DISCONNECTED -> Color.Gray
    }

    val isAnimating = status == ConnectionStatus.CONNECTING

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")

    val ring1Scale by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring1"
    )

    val ring2Scale by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, 400, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring2"
    )

    val ring3Scale by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, 800, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring3"
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = minOf(size.width, size.height) / 2f

        if (isAnimating) {
            // Expanding rings for connecting state
            listOf(ring1Scale to 0.3f, ring2Scale to 0.2f, ring3Scale to 0.1f).forEach { (scale, alpha) ->
                drawCircle(
                    color = color.copy(alpha = alpha * (1f - scale + 0.4f)),
                    center = center,
                    radius = maxRadius * scale,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        // Core dot
        val coreAlpha = when (status) {
            ConnectionStatus.CONNECTED -> 1.0f
            ConnectionStatus.DISCONNECTED -> 0.25f
            else -> 0.7f
        }
        val coreRadius = when (status) {
            ConnectionStatus.CONNECTED -> maxRadius * 0.5f
            else -> maxRadius * 0.3f
        }

        // Glow halo for connected state
        if (status == ConnectionStatus.CONNECTED) {
            drawCircle(
                color = color.copy(alpha = 0.2f),
                center = center,
                radius = coreRadius * 1.8f
            )
        }

        drawCircle(
            color = color.copy(alpha = coreAlpha),
            center = center,
            radius = coreRadius
        )
    }
}
