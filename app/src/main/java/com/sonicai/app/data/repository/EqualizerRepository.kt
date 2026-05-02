package com.sonicai.app.data.repository

import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import com.sonicai.app.data.model.EqPreset
import com.sonicai.app.data.model.EqualizerState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * EqualizerRepository manages all Android AudioEffect instances:
 * - [Equalizer] for 5-band frequency control
 * - [BassBoost] for low-frequency enhancement
 * - [Virtualizer] for surround/spatial audio simulation
 * - [LoudnessEnhancer] for volume boosting
 *
 * Audio session ID must be passed when the ExoPlayer session is ready.
 * All state is persisted via SharedPreferences through [UserPreferences].
 */
@Singleton
class EqualizerRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null

    private val _eqState = MutableStateFlow(EqualizerState())
    val eqState: StateFlow<EqualizerState> = _eqState.asStateFlow()

    // Band frequency labels for display
    val bandLabels = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz")

    // Min/Max band level in milliBels (queried from device hardware)
    var bandLevelMin: Short = -1500
        private set
    var bandLevelMax: Short = 1500
        private set

    /**
     * Initialize all audio effects for the given [audioSessionId].
     * Call this when ExoPlayer starts a new audio session.
     */
    fun attachToSession(audioSessionId: Int) {
        releaseAll() // Clean up old effects first

        try {
            // ── Equalizer ─────────────────────────────
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = true
                bandLevelMin = bandLevelRange[0]
                bandLevelMax = bandLevelRange[1]
                // Apply saved band levels
                val saved = _eqState.value.bandLevels
                for (i in 0 until numberOfBands.coerceAtMost(5)) {
                    setBandLevel(i.toShort(), saved[i].toShort())
                }
            }

            // ── BassBoost ─────────────────────────────
            bassBoost = BassBoost(0, audioSessionId).apply {
                enabled = true
                setStrength(_eqState.value.bassBoostStrength)
            }

            // ── Virtualizer ───────────────────────────
            virtualizer = Virtualizer(0, audioSessionId).apply {
                enabled = true
                setStrength(_eqState.value.virtualizerStrength)
            }

            // ── LoudnessEnhancer ──────────────────────
            loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply {
                enabled = false // Off by default
            }

        } catch (e: Exception) {
            e.printStackTrace()
            // AudioEffect not supported on all devices — degrade gracefully
        }
    }

    /**
     * Set a specific EQ band level.
     * @param bandIndex 0-4 (60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz)
     * @param levelMilliBels Level in milliBels within `bandLevelMin..bandLevelMax`
     */
    fun setBandLevel(bandIndex: Int, levelMilliBels: Int) {
        equalizer?.setBandLevel(bandIndex.toShort(), levelMilliBels.toShort())
        _eqState.update { state ->
            val newLevels = state.bandLevels.copyOf()
            if (bandIndex in newLevels.indices) newLevels[bandIndex] = levelMilliBels
            state.copy(bandLevels = newLevels, preset = EqPreset.CUSTOM)
        }
    }

    /**
     * Apply a preset to the equalizer.
     * Sets all band levels, bassBoost, and virtualizer according to the preset's definition.
     */
    fun applyPreset(preset: EqPreset) {
        val levels = preset.bandLevels
        for (i in levels.indices) {
            equalizer?.setBandLevel(i.toShort(), levels[i].toShort())
        }
        bassBoost?.setStrength(preset.bassBoostStrength)
        virtualizer?.setStrength(preset.virtualizerStrength)

        _eqState.update {
            it.copy(
                bandLevels = levels.copyOf(),
                preset = preset,
                bassBoostStrength = preset.bassBoostStrength,
                virtualizerStrength = preset.virtualizerStrength
            )
        }
    }

    fun setBassBoostStrength(strength: Short) {
        bassBoost?.setStrength(strength)
        _eqState.update { it.copy(bassBoostStrength = strength) }
    }

    fun setVirtualizerStrength(strength: Short) {
        virtualizer?.setStrength(strength)
        _eqState.update { it.copy(virtualizerStrength = strength) }
    }

    fun resetToFlat() {
        applyPreset(EqPreset.FLAT)
    }

    fun setEnabled(enabled: Boolean) {
        equalizer?.enabled = enabled
        bassBoost?.enabled = enabled
        virtualizer?.enabled = enabled
        _eqState.update { it.copy(isEnabled = enabled) }
    }

    /** Release all audio effects — call when done or app exits */
    fun releaseAll() {
        try { equalizer?.release() } catch (_: Exception) {}
        try { bassBoost?.release() } catch (_: Exception) {}
        try { virtualizer?.release() } catch (_: Exception) {}
        try { loudnessEnhancer?.release() } catch (_: Exception) {}
        equalizer = null
        bassBoost = null
        virtualizer = null
        loudnessEnhancer = null
    }
}
