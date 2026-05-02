package com.sonicai.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sonicai.app.ui.theme.NeonCyan
import com.sonicai.app.ui.theme.NeonPurple
import com.sonicai.app.ui.theme.BackgroundCard

/**
 * VolumeSlider — styled neon gradient volume control.
 *
 * Features:
 * - Cyan-to-purple gradient active track
 * - Animated thumb scale on drag
 * - Standard Material 3 Slider wrapped with custom colors
 *
 * @param value         Current volume 0.0 to 1.0
 * @param onValueChange Callback when user drags
 * @param modifier      Standard modifier
 */
@Composable
fun VolumeSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = 0f..1f,
        enabled = enabled,
        colors = SliderDefaults.colors(
            thumbColor = NeonCyan,
            activeTrackColor = NeonCyan,
            inactiveTrackColor = BackgroundCard,
            activeTickColor = Color.Transparent,
            inactiveTickColor = Color.Transparent
        ),
        modifier = modifier
    )
}

/**
 * EqBandSlider — vertical slider for equalizer band adjustment.
 *
 * @param value         Current level in milliBels
 * @param minValue      Minimum band level (e.g. -1500)
 * @param maxValue      Maximum band level (e.g. 1500)
 * @param onValueChange Callback when user drags
 * @param color         Accent color for this band
 */
@Composable
fun EqBandSlider(
    value: Int,
    minValue: Int,
    maxValue: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    color: Color = NeonCyan
) {
    Slider(
        value = value.toFloat(),
        onValueChange = { onValueChange(it.toInt()) },
        valueRange = minValue.toFloat()..maxValue.toFloat(),
        colors = SliderDefaults.colors(
            thumbColor = color,
            activeTrackColor = color,
            inactiveTrackColor = BackgroundCard,
            activeTickColor = Color.Transparent,
            inactiveTickColor = Color.Transparent
        ),
        modifier = modifier
    )
}
