package com.sonicai.app.service

import android.app.PendingIntent
import android.content.Intent
import android.os.IBinder
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.sonicai.app.MainActivity
import com.sonicai.app.data.repository.EqualizerRepository
import com.sonicai.app.data.preferences.UserPreferences
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * AudioPlaybackService is a foreground [MediaSessionService] that manages
 * continuous audio playback using ExoPlayer with MediaSession integration.
 *
 * Key capabilities:
 * - Background audio playback (foreground service, survives app background)
 * - Lock screen media controls via MediaSession
 * - Notification with play/pause/next/prev controls
 * - Audio equalizer effects attached to ExoPlayer's audio session
 * - Properly handles audio focus (pauses on calls, ducks on notifications)
 */
@AndroidEntryPoint
class AudioPlaybackService : MediaSessionService() {

    @Inject
    lateinit var equalizerRepository: EqualizerRepository

    @Inject
    lateinit var userPreferences: UserPreferences

    private var mediaSession: MediaSession? = null
    private var player: ExoPlayer? = null

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    override fun onCreate() {
        super.onCreate()
        initPlayer()
    }

    override fun onDestroy() {
        equalizerRepository.releaseAll()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }

    // ── MediaSessionService ───────────────────────────────────────────────────

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    // ── Initialization ────────────────────────────────────────────────────────

    private fun initPlayer() {
        // Configure audio attributes for music playback with Bluetooth focus
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()

        player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus= */ true)
            .setHandleAudioBecomingNoisy(/* handleAudioBecomingNoisy= */ true) // Pause on headset removal
            .build()
            .also { exoPlayer ->
                // Attach equalizer effects when audio session is ready
                exoPlayer.addListener(object : Player.Listener {
                    override fun onAudioSessionIdChanged(audioSessionId: Int) {
                        equalizerRepository.attachToSession(audioSessionId)
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        if (isPlaying) {
                            // Track usage stats
                        }
                    }

                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                        if (reason != Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT) {
                            userPreferences.incrementSongsPlayed()
                        }
                    }
                })
            }

        // Session activity: clicking the notification opens MainActivity
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        mediaSession = MediaSession.Builder(this, player!!)
            .setSessionActivity(sessionActivityPendingIntent)
            .build()
    }

    // ── Public Playback API (called from ViewModel via bound service) ──────────────

    /** Set the track queue and optionally start playing from a given index */
    fun setQueue(mediaItems: List<MediaItem>, startIndex: Int = 0, startPosition: Long = 0L) {
        player?.run {
            setMediaItems(mediaItems, startIndex, startPosition)
            prepare()
            play()
        }
    }

    fun play() { player?.play() }
    fun pause() { player?.pause() }
    fun seekTo(positionMs: Long) { player?.seekTo(positionMs) }
    fun seekToNext() { player?.seekToNextMediaItem() }
    fun seekToPrev() { player?.seekToPreviousMediaItem() }

    fun setVolume(volume: Float) {
        player?.volume = volume.coerceIn(0f, 1f)
    }

    fun getPlayer(): ExoPlayer? = player
    fun getMediaSession(): MediaSession? = mediaSession

    override fun onBind(intent: Intent?): IBinder? = super.onBind(intent)
}
