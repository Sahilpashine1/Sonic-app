package com.sonicai.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.sonicai.app.ui.navigation.SonicAINavGraph
import com.sonicai.app.ui.theme.SonicAITheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * MainActivity — the single Activity for SonicAI.
 *
 * Responsibilities:
 * - Requests all required runtime permissions at launch
 * - Sets up edge-to-edge display (transparent status + nav bars)
 * - Hosts the Compose navigation graph via [SonicAINavGraph]
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // ── Permission Launcher ────────────────────────────────────────────────

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        // Permission results are handled by individual features gracefully
        // (Repository checks permissions before each operation)
    }

    // ── Lifecycle ──────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Edge-to-edge: Compose handles insets
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Request all needed permissions up front
        requestPermissions()

        setContent {
            SonicAITheme {
                SonicAINavGraph()
            }
        }
    }

    // ── Permissions ────────────────────────────────────────────────────────

    private fun requestPermissions() {
        val permissions = buildList {
            // Bluetooth permissions
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_SCAN)
                add(Manifest.permission.BLUETOOTH_CONNECT)
            } else {
                add(Manifest.permission.BLUETOOTH)
                add(Manifest.permission.BLUETOOTH_ADMIN)
                add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }

            // Storage / Media permissions
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.READ_MEDIA_AUDIO)
            } else {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }

            // Audio recording (voice commands)
            add(Manifest.permission.RECORD_AUDIO)
        }

        val deniedPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (deniedPermissions.isNotEmpty()) {
            permissionLauncher.launch(deniedPermissions.toTypedArray())
        }
    }
}
