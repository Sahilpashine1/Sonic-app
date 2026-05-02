package com.sonicai.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonicai.app.ui.components.GlassCard
import com.sonicai.app.ui.components.GradientGlassCard
import com.sonicai.app.ui.theme.*

/**
 * SettingsScreen — user preferences and usage statistics.
 *
 * Sections:
 * - Connection: Auto-connect toggle
 * - Audio: Voice command toggle
 * - About: App version, device info
 * - Usage Stats: Time connected, songs played
 */
@Composable
fun SettingsScreen() {
    val scrollState = rememberScrollState()

    var autoConnect by remember { mutableStateOf(true) }
    var voiceCommands by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep)
    ) {
        // Ambient glow
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-60).dp, y = 60.dp)
                .background(Brush.radialGradient(listOf(NeonCyan.copy(0.06f), Color.Transparent)), CircleShape)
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
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(NeonCyan.copy(0.3f), NeonPurple.copy(0.2f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text("SonicAI", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Smart Speaker Companion", fontSize = 12.sp, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Connection Settings ────────────────────────────────────
            SettingsSection(title = "Connection") {
                SettingsToggleRow(
                    icon = Icons.Default.Bluetooth,
                    title = "Auto-Connect",
                    subtitle = "Connect to last device on startup",
                    checked = autoConnect,
                    onCheckedChange = { autoConnect = it },
                    accentColor = NeonCyan
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Audio Settings ─────────────────────────────────────────
            SettingsSection(title = "Audio") {
                SettingsToggleRow(
                    icon = Icons.Default.Mic,
                    title = "Voice Commands",
                    subtitle = "\"Play\", \"Pause\", \"Next song\"",
                    checked = voiceCommands,
                    onCheckedChange = { voiceCommands = it },
                    accentColor = NeonPurple
                )
                Divider(color = GlassBorder, modifier = Modifier.padding(vertical = 4.dp))
                SettingsInfoRow(
                    icon = Icons.Default.GraphicEq,
                    title = "Equalizer",
                    subtitle = "Configure in Equalizer tab",
                    accentColor = NeonPink
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Usage Stats ────────────────────────────────────────────
            GradientGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Usage Today", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        UsageStat(label = "Time Connected", value = "0h 0m", icon = Icons.Default.Timer, color = NeonCyan)
                        UsageStat(label = "Songs Played", value = "0", icon = Icons.Default.MusicNote, color = NeonPurple)
                        UsageStat(label = "Devices Used", value = "0", icon = Icons.Default.Devices, color = NeonPink)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── About ──────────────────────────────────────────────────
            SettingsSection(title = "About") {
                SettingsInfoRow(
                    icon = Icons.Default.Info,
                    title = "Version",
                    subtitle = "SonicAI v1.0.0",
                    accentColor = TextSecondary
                )
                Divider(color = GlassBorder, modifier = Modifier.padding(vertical = 4.dp))
                SettingsInfoRow(
                    icon = Icons.Default.Shield,
                    title = "Compatibility",
                    subtitle = "All Bluetooth A2DP audio devices",
                    accentColor = NeonGreen
                )
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

// ── Reusable Setting Components ────────────────────────────────────────────

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Text(
            text = title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = TextTertiary,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = BackgroundDeep,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = BackgroundCard
            )
        )
    }
}

@Composable
private fun SettingsInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun UsageStat(label: String, value: String, icon: ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(label, fontSize = 10.sp, color = TextSecondary)
    }
}
