package com.sonicai.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sonicai.app.data.model.Track
import com.sonicai.app.data.repository.MediaRepository
import com.sonicai.app.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** UI state for the music player screen */
data class PlayerUiState(
    val tracks: List<Track> = emptyList(),
    val currentTrack: Track? = null,
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Float = 0f,           // 0.0 to 1.0
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 0.7f,           // 0.0 to 1.0
    val isShuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.NONE,
    val permissionRequired: Boolean = false,
    val errorMessage: String? = null
)

enum class RepeatMode { NONE, ONE, ALL }

/**
 * PlayerViewModel manages music playback state and coordinates with
 * [AudioPlaybackService] (via MediaController in a production setup).
 *
 * Design note: In a full production implementation, this ViewModel would
 * connect to the MediaSession via MediaController. For now it manages
 * local track state and delegates playback to the service.
 */
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val mediaRepository: MediaRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        loadTracks()
    }

    fun loadTracks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val tracks = mediaRepository.loadTracks()
            if (tracks.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, permissionRequired = true) }
            } else {
                _uiState.update {
                    it.copy(
                        tracks = tracks,
                        currentTrack = tracks.firstOrNull(),
                        isLoading = false,
                        permissionRequired = false
                    )
                }
            }
        }
    }

    fun playTrack(track: Track) {
        val index = _uiState.value.tracks.indexOf(track)
        _uiState.update {
            it.copy(
                currentTrack = track,
                currentIndex = if (index >= 0) index else 0,
                isPlaying = true,
                progress = 0f,
                positionMs = 0L,
                durationMs = track.duration
            )
        }
        userPreferences.incrementSongsPlayed()
        // In full implementation: delegate to AudioPlaybackService via MediaController
    }

    fun togglePlayPause() {
        _uiState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    fun next() {
        val state = _uiState.value
        if (state.tracks.isEmpty()) return
        val nextIndex = when (state.repeatMode) {
            RepeatMode.ONE -> state.currentIndex
            else -> (state.currentIndex + 1) % state.tracks.size
        }
        val nextTrack = state.tracks[nextIndex]
        _uiState.update {
            it.copy(
                currentTrack = nextTrack,
                currentIndex = nextIndex,
                isPlaying = true,
                progress = 0f,
                positionMs = 0L
            )
        }
    }

    fun prev() {
        val state = _uiState.value
        if (state.tracks.isEmpty()) return
        val prevIndex = if (state.currentIndex > 0) state.currentIndex - 1
                        else state.tracks.size - 1
        val prevTrack = state.tracks[prevIndex]
        _uiState.update {
            it.copy(
                currentTrack = prevTrack,
                currentIndex = prevIndex,
                isPlaying = true,
                progress = 0f,
                positionMs = 0L
            )
        }
    }

    fun seekTo(progress: Float) {
        val state = _uiState.value
        val positionMs = (progress * state.durationMs).toLong()
        _uiState.update { it.copy(progress = progress, positionMs = positionMs) }
    }

    fun setVolume(volume: Float) {
        _uiState.update { it.copy(volume = volume.coerceIn(0f, 1f)) }
    }

    fun toggleShuffle() {
        _uiState.update { it.copy(isShuffleEnabled = !it.isShuffleEnabled) }
    }

    fun cycleRepeatMode() {
        val next = when (_uiState.value.repeatMode) {
            RepeatMode.NONE -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.NONE
        }
        _uiState.update { it.copy(repeatMode = next) }
    }

    /** Called by player progress timer to update seek bar */
    fun updateProgress(positionMs: Long, durationMs: Long) {
        if (durationMs <= 0) return
        _uiState.update {
            it.copy(
                positionMs = positionMs,
                durationMs = durationMs,
                progress = positionMs.toFloat() / durationMs
            )
        }
    }

    fun setPermissionGranted() = loadTracks()
}
