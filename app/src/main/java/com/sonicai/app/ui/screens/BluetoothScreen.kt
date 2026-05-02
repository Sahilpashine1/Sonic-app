package com.sonicai.app.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sonicai.app.data.model.BluetoothDeviceModel
import com.sonicai.app.data.model.ConnectionStatus
import com.sonicai.app.data.model.DeviceType
import com.sonicai.app.ui.components.*
import com.sonicai.app.ui.theme.*
import com.sonicai.app.ui.viewmodel.BluetoothViewModel

/**
 * BluetoothScreen — device discovery and connection management.
 *
 * Features:
 * - Animated scanning with pulse rings
 * - Paired and discovered device list
 * - Connect/disconnect with animated state chips
 * - Neon status indicators per device
 */
@Composable
fun BluetoothScreen(
    bluetoothViewModel: BluetoothViewModel = hiltViewModel()
) {
    val state by bluetoothViewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep)
    ) {
        // Ambient glow
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-40).dp)
                .background(
                    Brush.radialGradient(listOf(NeonCyan.copy(0.07f), Color.Transparent)),
                    CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // ── Header ──────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Bluetooth", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Switch(
                    checked = state.isBluetoothEnabled,
                    onCheckedChange = { /* Open system Bluetooth settings */ },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = BackgroundDeep,
                        checkedTrackColor = NeonCyan,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = BackgroundCard
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Scanning Animation Card ────────────────────────────────
            GlassCard(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                isActive = state.isScanning,
                glowColor = NeonCyan
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    BluetoothPulse(
                        status = when {
                            state.isScanning -> ConnectionStatus.CONNECTING
                            state.connectionStatus == ConnectionStatus.CONNECTED -> ConnectionStatus.CONNECTED
                            else -> ConnectionStatus.DISCONNECTED
                        },
                        modifier = Modifier.size(120.dp)
                    )

                    Column(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = when {
                                state.isScanning -> "Scanning for devices..."
                                state.connectionStatus == ConnectionStatus.CONNECTED ->
                                    "Connected to ${state.connectedDevice?.displayName}"
                                else -> "Ready to scan"
                            },
                            fontSize = 13.sp,
                            color = when {
                                state.connectionStatus == ConnectionStatus.CONNECTED -> NeonGreen
                                state.isScanning -> NeonCyan
                                else -> TextSecondary
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Scan Button ────────────────────────────────────────────
            if (state.isScanning) {
                NeonButton(
                    text = "Stop Scanning",
                    onClick = { bluetoothViewModel.stopScan() },
                    modifier = Modifier.fillMaxWidth(),
                    startColor = NeonPink,
                    endColor = NeonPurple,
                    isOutlined = true
                )
            } else {
                NeonButton(
                    text = "Scan for Devices",
                    onClick = { bluetoothViewModel.startScan() },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Error Message ──────────────────────────────────────────
            AnimatedVisibility(visible = state.errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = NeonPink.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = NeonPink, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(state.errorMessage ?: "", fontSize = 13.sp, color = NeonPink, modifier = Modifier.weight(1f))
                        IconButton(onClick = { bluetoothViewModel.dismissError() }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = NeonPink, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // ── Device List ────────────────────────────────────────────
            Text(
                text = if (state.devices.isEmpty()) "No devices found" else "Available Devices (${state.devices.size})",
                fontSize = 13.sp,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(state.devices, key = { it.address }) { device ->
                    DeviceCard(
                        device = device,
                        isConnecting = state.connectionStatus == ConnectionStatus.CONNECTING &&
                                state.connectedDevice?.address == device.address,
                        onConnect = { bluetoothViewModel.connectDevice(device) },
                        onDisconnect = { bluetoothViewModel.disconnectDevice() }
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceCard(
    device: BluetoothDeviceModel,
    isConnecting: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        isActive = device.isConnected,
        glowColor = if (device.isConnected) NeonGreen else NeonCyan
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Device type icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (device.isConnected) NeonGreen.copy(alpha = 0.15f)
                        else NeonCyan.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (device.type) {
                        DeviceType.SPEAKER -> Icons.Default.Speaker
                        DeviceType.HEADPHONES -> Icons.Default.Headphones
                        DeviceType.EARBUDS -> Icons.Default.Headset
                        DeviceType.UNKNOWN -> Icons.Default.Bluetooth
                    },
                    contentDescription = null,
                    tint = if (device.isConnected) NeonGreen else NeonCyan,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.displayName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 3.dp)
                ) {
                    // Status badge
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    device.isConnected -> NeonGreen
                                    device.isPaired -> NeonCyan
                                    else -> TextTertiary
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            device.isConnected -> "Connected"
                            device.isPaired -> "Paired"
                            else -> "Available"
                        },
                        fontSize = 11.sp,
                        color = when {
                            device.isConnected -> NeonGreen
                            device.isPaired -> NeonCyan
                            else -> TextSecondary
                        }
                    )

                    // Battery
                    device.batteryLevel?.let { battery ->
                        Text(
                            text = " · $battery%",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Connect/Disconnect Button
            if (isConnecting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = NeonCyan,
                    strokeWidth = 2.dp
                )
            } else if (device.isConnected) {
                TextButton(onClick = onDisconnect) {
                    Text("Disconnect", color = NeonPink, fontSize = 13.sp)
                }
            } else {
                TextButton(onClick = onConnect) {
                    Text("Connect", color = NeonCyan, fontSize = 13.sp)
                }
            }
        }
    }
}
