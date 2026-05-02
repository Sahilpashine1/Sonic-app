package com.sonicai.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonicai.app.ui.theme.*

/**
 * NeonButton — premium animated button with neon glow effect.
 *
 * Features:
 * - Gradient background (cyan → purple)
 * - Scale-down animation on press (haptic-like visual feedback)
 * - Neon glow shadow
 * - Pill/rounded shape
 */
@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    startColor: Color = NeonCyan,
    endColor: Color = NeonPurple,
    enabled: Boolean = true,
    isOutlined: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "button_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .then(
                if (enabled) Modifier.neonGlow(startColor, cornerRadius = 50.dp, glowRadius = 8.dp, glowAlpha = 0.35f)
                else Modifier
            )
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            shape = RoundedCornerShape(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent
            ),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = if (!isOutlined) Brush.horizontalGradient(
                            colors = listOf(
                                startColor.copy(alpha = if (enabled) 1f else 0.3f),
                                endColor.copy(alpha = if (enabled) 1f else 0.3f)
                            )
                        ) else Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color.Transparent)
                        ),
                        shape = RoundedCornerShape(50.dp)
                    )
                    .border(
                        width = if (isOutlined) 1.5.dp else 0.dp,
                        brush = Brush.horizontalGradient(colors = listOf(startColor, endColor)),
                        shape = RoundedCornerShape(50.dp)
                    )
                    .padding(vertical = 14.dp, horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isOutlined) startColor else BackgroundDeep
                )
            }
        }
    }
}
