package com.sonicai.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BootReceiver — listens for BOOT_COMPLETED to trigger auto-connect
 * to the last Bluetooth device after the phone restarts.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Launch AudioPlaybackService to trigger auto-connect
            // The service reads the last device address from UserPreferences
            val serviceIntent = Intent(context, AudioPlaybackService::class.java)
            context.startService(serviceIntent)
        }
    }
}
