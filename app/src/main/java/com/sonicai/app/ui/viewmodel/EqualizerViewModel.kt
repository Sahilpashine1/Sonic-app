package com.sonicai.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sonicai.app.data.model.EqPreset
import com.sonicai.app.data.model.EqualizerState
import com.sonicai.app.data.repository.EqualizerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * EqualizerViewModel exposes the current equalizer state and provides
 * actions for adjusting bands, applying presets, and toggling effects.
 */
@HiltViewModel
class EqualizerViewModel @Inject constructor(
    private val equalizerRepository: EqualizerRepository
) : ViewModel() {

    val eqState: StateFlow<EqualizerState> = equalizerRepository.eqState

    val bandLabels: List<String> = equalizerRepository.bandLabels
    val bandLevelMin: Short get() = equalizerRepository.bandLevelMin
    val bandLevelMax: Short get() = equalizerRepository.bandLevelMax

    val presets: List<EqPreset> = EqPreset.values().filter { it != EqPreset.CUSTOM }

    fun setBandLevel(bandIndex: Int, levelMilliBels: Int) {
        equalizerRepository.setBandLevel(bandIndex, levelMilliBels)
    }

    fun applyPreset(preset: EqPreset) {
        equalizerRepository.applyPreset(preset)
    }

    fun setBassBoost(strength: Short) {
        equalizerRepository.setBassBoostStrength(strength)
    }

    fun setVirtualizer(strength: Short) {
        equalizerRepository.setVirtualizerStrength(strength)
    }

    fun resetToFlat() {
        equalizerRepository.resetToFlat()
    }

    fun setEnabled(enabled: Boolean) {
        equalizerRepository.setEnabled(enabled)
    }
}
