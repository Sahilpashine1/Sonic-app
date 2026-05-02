package com.sonicai.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sonicai.app.data.model.EqPreset
import com.sonicai.app.ui.components.*
import com.sonicai.app.ui.theme.*
import com.sonicai.app.ui.viewmodel.EqualizerViewModel

/**
 * EqualizerScreen — 5-band equalizer with presets and audio effects.
 *
 * Features:
 * - 5 band sliders (60Hz → 14kHz) with animated equalizer bars
 * - Preset chip selector row: Bass Boost, Party, Gaming, Movie, Vocal
 * - BassBoost strength slider
 * - Virtualizer (surround) strength slider
 * - Reset to flat button
 * - Enable/disable equalizer toggle
 */
@Composable
fun EqualizerScreen(
    equalizerViewModel: EqualizerViewModel = hiltViewModel()
) {
    val state by equalizerViewModel.eqState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep)
    ) {
        // Ambient glow
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopEnd)
                .offset(x = 80.dp, y = (-40).dp)
                .background(Brush.radialGradient(listOf(NeonPurple.copy(0.08f), Color.Transparent)), CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // ── Header ──────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Equalizer", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Switch(
                    checked = state.isEnabled,
                    onCheckedChange = { equalizerViewModel.setEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = BackgroundDeep,
                        checkedTrackColor = NeonPurple,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = BackgroundCard
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Preset Chips ────────────────────────────────────────────
            Text("Presets", fontSize = 13.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(equalizerViewModel.presets) { preset ->
                    PresetChip(
                        preset = preset,
                        isSelected = state.preset == preset,
                        onClick = { equalizerViewModel.applyPreset(preset) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── 5-Band EQ ──────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Mini animated EQ bars at top of card
                    AudioVisualizer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        isPlaying = state.isEnabled,
                        barCount = 32,
                        primaryColor = NeonPurple,
                        accentColor = NeonCyan
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Band sliders with frequency labels
                    val bandColors = listOf(NeonCyan, NeonCyan, NeonPurple, NeonPurple, NeonPink)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        state.bandLevels.forEachIndexed { index, level ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (level >= 0) "+${level / 100}" else "${level / 100}",
                                    fontSize = 10.sp,
                                    color = bandColors[index],
                                    fontWeight = FontWeight.Medium
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                // Vertical slider — note: Material3 Slider is horizontal
                                // We rotate it to make it vertical
                                Box(
                                    modifier = Modifier
                                        .height(140.dp)
                                        .width(36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    EqBandSlider(
                                        value = level,
                                        minValue = equalizerViewModel.bandLevelMin.toInt(),
                                        maxValue = equalizerViewModel.bandLevelMax.toInt(),
                                        onValueChange = { equalizerViewModel.setBandLevel(index, it) },
                                        color = bandColors[index],
                                        modifier = Modifier
                                            .width(140.dp)
                                            .wrapContentSize(Alignment.Center)
                                            .then(
                                                Modifier.graphicsLayer {
                                                    rotationZ = -90f
                                                }
                                            )
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = equalizerViewModel.bandLabels.getOrNull(index) ?: "",
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Bass Boost ─────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Bass Boost", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text("${state.bassBoostStrength / 10}%", fontSize = 14.sp, color = NeonCyan)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Slider(
                        value = state.bassBoostStrength.toFloat(),
                        onValueChange = { equalizerViewModel.setBassBoost(it.toInt().toShort()) },
                        valueRange = 0f..1000f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan, inactiveTrackColor = BackgroundSurface),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Virtualizer ────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Virtualizer", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text("Surround sound effect", fontSize = 11.sp, color = TextSecondary)
                        }
                        Text("${state.virtualizerStrength / 10}%", fontSize = 14.sp, color = NeonPurple)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Slider(
                        value = state.virtualizerStrength.toFloat(),
                        onValueChange = { equalizerViewModel.setVirtualizer(it.toInt().toShort()) },
                        valueRange = 0f..1000f,
                        colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple, inactiveTrackColor = BackgroundSurface),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Reset Button ───────────────────────────────────────────
            NeonButton(
                text = "Reset to Flat",
                onClick = { equalizerViewModel.resetToFlat() },
                modifier = Modifier.fillMaxWidth(),
                isOutlined = true,
                startColor = TextSecondary,
                endColor = TextSecondary
            )

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

@Composable
private fun PresetChip(
    preset: EqPreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected)
        Brush.horizontalGradient(listOf(NeonCyan, NeonPurple))
    else
        Brush.horizontalGradient(listOf(BackgroundCard, BackgroundCard))

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(bgColor)
            .border(
                width = 1.dp,
                brush = if (isSelected) Brush.horizontalGradient(listOf(NeonCyan, NeonPurple))
                        else Brush.horizontalGradient(listOf(GlassBorder, GlassBorder)),
                shape = RoundedCornerShape(50.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = preset.displayName,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) BackgroundDeep else TextSecondary
        )
    }
}
