package com.sonicai.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.sonicai.app.data.model.Track
import com.sonicai.app.ui.components.*
import com.sonicai.app.ui.theme.*
import com.sonicai.app.ui.viewmodel.PlayerUiState
import com.sonicai.app.ui.viewmodel.PlayerViewModel
import com.sonicai.app.ui.viewmodel.RepeatMode

/**
 * PlayerScreen — full-featured music player UI.
 *
 * Features:
 * - Album art with rotation animation during playback
 * - Song title, artist, duration display
 * - Animated seek bar with real-time progress
 * - Play/Pause/Next/Prev/Shuffle/Repeat controls
 * - Volume slider
 * - Mini track list at the bottom
 */
@Composable
fun PlayerScreen(
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    val state by playerViewModel.uiState.collectAsStateWithLifecycle()

    val infiniteTransition = rememberInfiniteTransition(label = "albumArt")
    val albumRotation by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep)
    ) {
        // Background glow based on playback
        Box(
            modifier = Modifier
                .size(350.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-50).dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            (if (state.isPlaying) NeonPurple else NeonCyan).copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    ), CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // ── Header ──────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Now Playing", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Icon(Icons.Default.QueueMusic, contentDescription = "Queue", tint = TextSecondary)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ── Album Art ──────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(CircleShape)
                    .background(BackgroundCard)
                    .neonGlow(NeonPurple, cornerRadius = 120.dp, glowRadius = 20.dp, glowAlpha = if (state.isPlaying) 0.5f else 0.2f),
                contentAlignment = Alignment.Center
            ) {
                // Album art ring animation
                if (state.isPlaying) {
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.sweepGradient(listOf(NeonCyan.copy(0.3f), NeonPurple.copy(0.3f), Color.Transparent))
                            )
                            .rotate(albumRotation)
                    )
                }

                // Album art image or placeholder
                if (state.currentTrack?.albumArtUri != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(state.currentTrack!!.albumArtUri)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Album art",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(220.dp)
                            .clip(CircleShape)
                    )
                } else {
                    // Placeholder visualization
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(NeonPurple.copy(0.3f), BackgroundCard))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.isPlaying) {
                            CircularAudioVisualizer(
                                modifier = Modifier.size(160.dp),
                                isPlaying = true,
                                color = NeonCyan
                            )
                        } else {
                            Icon(
                                Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = NeonPurple.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ── Track Info ─────────────────────────────────────────────
            Text(
                text = state.currentTrack?.title ?: "No Track Selected",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = state.currentTrack?.artist ?: "Unknown Artist",
                fontSize = 14.sp,
                color = TextSecondary,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ── Seek Bar ────────────────────────────────────────────────
            Slider(
                value = state.progress,
                onValueChange = { playerViewModel.seekTo(it) },
                colors = SliderDefaults.colors(
                    thumbColor = NeonCyan,
                    activeTrackColor = NeonCyan,
                    inactiveTrackColor = BackgroundCard
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatMs(state.positionMs), fontSize = 11.sp, color = TextSecondary)
                Text(formatMs(state.durationMs), fontSize = 11.sp, color = TextSecondary)
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Controls Row ────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Shuffle
                IconButton(onClick = { playerViewModel.toggleShuffle() }) {
                    Icon(
                        Icons.Default.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (state.isShuffleEnabled) NeonCyan else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Previous
                IconButton(onClick = { playerViewModel.prev() }) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Prev", tint = TextPrimary, modifier = Modifier.size(36.dp))
                }

                // Play / Pause (large center button)
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(NeonCyan, NeonPurple)))
                        .neonGlow(NeonCyan, cornerRadius = 36.dp, glowRadius = 16.dp, glowAlpha = 0.5f)
                        .clickable { playerViewModel.togglePlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pause" else "Play",
                        tint = BackgroundDeep,
                        modifier = Modifier.size(40.dp)
                    )
                }

                // Next
                IconButton(onClick = { playerViewModel.next() }) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = TextPrimary, modifier = Modifier.size(36.dp))
                }

                // Repeat
                IconButton(onClick = { playerViewModel.cycleRepeatMode() }) {
                    Icon(
                        imageVector = when (state.repeatMode) {
                            RepeatMode.ONE -> Icons.Default.RepeatOne
                            else -> Icons.Default.Repeat
                        },
                        contentDescription = "Repeat",
                        tint = if (state.repeatMode != RepeatMode.NONE) NeonCyan else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Volume ──────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.VolumeDown, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                VolumeSlider(
                    value = state.volume,
                    onValueChange = { playerViewModel.setVolume(it) },
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
                Icon(Icons.Default.VolumeUp, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Track List ──────────────────────────────────────────────
            if (state.tracks.isNotEmpty()) {
                Text("All Tracks", fontSize = 14.sp, color = TextSecondary, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(state.tracks.take(20), key = { it.id }) { track ->
                        TrackListItem(
                            track = track,
                            isCurrentTrack = state.currentTrack?.id == track.id,
                            isPlaying = state.isPlaying && state.currentTrack?.id == track.id,
                            onClick = { playerViewModel.playTrack(track) }
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.LibraryMusic, null, tint = TextTertiary, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No music found on device", fontSize = 13.sp, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackListItem(
    track: Track,
    isCurrentTrack: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isCurrentTrack) NeonPurple.copy(alpha = 0.12f) else BackgroundCard)
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isCurrentTrack) NeonPurple.copy(0.2f) else BackgroundSurface),
            contentAlignment = Alignment.Center
        ) {
            if (isPlaying) {
                AudioVisualizer(modifier = Modifier.size(28.dp), isPlaying = true, barCount = 8)
            } else {
                Icon(Icons.Default.MusicNote, null, tint = if (isCurrentTrack) NeonCyan else TextSecondary, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                fontSize = 14.sp,
                fontWeight = if (isCurrentTrack) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isCurrentTrack) NeonCyan else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist,
                fontSize = 11.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(track.durationFormatted, fontSize = 11.sp, color = TextTertiary)
    }
}

private fun formatMs(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
