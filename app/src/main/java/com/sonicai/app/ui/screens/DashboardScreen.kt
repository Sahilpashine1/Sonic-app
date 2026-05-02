package com.sonicai.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sonicai.app.data.model.ConnectionStatus
import com.sonicai.app.data.model.DeviceType
import com.sonicai.app.ui.components.*
import com.sonicai.app.ui.theme.*
import com.sonicai.app.ui.viewmodel.BluetoothViewModel
import com.sonicai.app.ui.viewmodel.PlayerViewModel

/**
 * DashboardScreen — the main home screen of SonicAI.
 *
 * Shows:
 * - Connected device information with animated indicator
 * - Audio visualizer (reacts to playback state)
 * - Volume control slider
 * - Quick action buttons to navigate to other screens
 * - Usage statistics strip
 */
@Composable
fun DashboardScreen(
    onNavigateToBluetooth: () -> Unit,
    onNavigateToPlayer: () -> Unit,
    onNavigateToEqualizer: () -> Unit,
    onNavigateToSettings: () -> Unit,
    bluetoothViewModel: BluetoothViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    val btState by bluetoothViewModel.uiState.collectAsStateWithLifecycle()
    val playerState by playerViewModel.uiState.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()

    // Animated background gradient rotation
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val bgAngle by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)),
        label = "bgAngle"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep)
    ) {
        // Ambient background glow blobs
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-60).dp, y = (-40).dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.08f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 60.dp, y = 60.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonPurple.copy(alpha = 0.08f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // ── Top Bar ────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SonicAI",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonCyan
                    )
                    Text(
                        text = "Smart Speaker Companion",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = onNavigateToSettings,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GlassFill)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Connected Device Card ──────────────────────────────────────
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                isActive = btState.connectionStatus == ConnectionStatus.CONNECTED,
                glowColor = if (btState.connectionStatus == ConnectionStatus.CONNECTED) NeonGreen else NeonCyan
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Bluetooth pulse indicator
                    BluetoothPulse(
                        status = btState.connectionStatus,
                        modifier = Modifier.size(56.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (btState.connectionStatus) {
                                ConnectionStatus.CONNECTED -> "Connected to"
                                ConnectionStatus.CONNECTING -> "Connecting..."
                                ConnectionStatus.FAILED -> "Connection Failed"
                                else -> "Not Connected"
                            },
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = btState.connectedDevice?.displayName ?: "No Device",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Device type badge
                        btState.connectedDevice?.let { device ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(
                                    imageVector = device.type.icon(),
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = device.type.displayName(),
                                    fontSize = 11.sp,
                                    color = NeonCyan
                                )
                            }
                        }
                    }

                    // Battery level
                    btState.connectedDevice?.batteryLevel?.let { battery ->
                        Column(horizontalAlignment = Alignment.End) {
                            Icon(
                                imageVector = batteryIcon(battery),
                                contentDescription = "Battery",
                                tint = batteryColor(battery),
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "$battery%",
                                fontSize = 11.sp,
                                color = batteryColor(battery)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Audio Visualizer ──────────────────────────────────────────
            GlassCard(
                modifier = Modifier.fillMaxWidth().height(160.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AudioVisualizer(
                        modifier = Modifier.fillMaxSize(),
                        isPlaying = playerState.isPlaying
                    )

                    if (!playerState.isPlaying) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = NeonCyan.copy(alpha = 0.5f),
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = if (btState.connectionStatus == ConnectionStatus.CONNECTED)
                                    "Tap Player to start music"
                                else
                                    "Connect a device to begin",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Volume Control ─────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Volume", fontSize = 14.sp, color = TextSecondary)
                        Text(
                            text = "${(playerState.volume * 100).toInt()}%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NeonCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.VolumeDown, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        VolumeSlider(
                            value = playerState.volume,
                            onValueChange = { playerViewModel.setVolume(it) },
                            modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                        )
                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Quick Actions ─────────────────────────────────────────────
            Text(
                text = "Quick Access",
                fontSize = 14.sp,
                color = TextSecondary,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    icon = Icons.Default.Bluetooth,
                    label = "Bluetooth",
                    color = NeonCyan,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToBluetooth
                )
                QuickActionCard(
                    icon = Icons.Default.PlayCircle,
                    label = "Player",
                    color = NeonPurple,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToPlayer
                )
                QuickActionCard(
                    icon = Icons.Default.GraphicEq,
                    label = "Equalizer",
                    color = NeonPink,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToEqualizer
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Usage Stats ───────────────────────────────────────────────
            GradientGlassCard(
                modifier = Modifier.fillMaxWidth(),
                startColor = NeonCyan,
                endColor = NeonPurple
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem(
                        label = "Today's Session",
                        value = "0h 0m",
                        icon = Icons.Default.Timer
                    )
                    Divider(
                        modifier = Modifier.width(1.dp).height(40.dp),
                        color = GlassBorder
                    )
                    StatItem(
                        label = "Songs Played",
                        value = "${playerState.tracks.size}",
                        icon = Icons.Default.MusicNote
                    )
                }
            }

            Spacer(modifier = Modifier.height(90.dp)) // Bottom nav space
        }
    }
}

// ── Helper Composables ─────────────────────────────────────────────────────

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier
            .aspectRatio(1f)
            .clickable { onClick() },
        glowColor = color
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = label, fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(text = label, fontSize = 10.sp, color = TextSecondary)
    }
}

// ── Extension Functions ────────────────────────────────────────────────────

private fun DeviceType.icon(): ImageVector = when (this) {
    DeviceType.SPEAKER -> Icons.Default.Speaker
    DeviceType.HEADPHONES -> Icons.Default.Headphones
    DeviceType.EARBUDS -> Icons.Default.Headset
    DeviceType.UNKNOWN -> Icons.Default.Bluetooth
}

private fun DeviceType.displayName(): String = when (this) {
    DeviceType.SPEAKER -> "Speaker"
    DeviceType.HEADPHONES -> "Headphones"
    DeviceType.EARBUDS -> "Earbuds"
    DeviceType.UNKNOWN -> "Audio Device"
}

private fun batteryIcon(level: Int): ImageVector = when {
    level >= 75 -> Icons.Default.BatteryFull
    level >= 50 -> Icons.Default.Battery5Bar
    level >= 25 -> Icons.Default.Battery3Bar
    else -> Icons.Default.Battery1Bar
}

private fun batteryColor(level: Int): Color = when {
    level >= 50 -> NeonGreen
    level >= 20 -> NeonOrange
    else -> NeonPink
}
