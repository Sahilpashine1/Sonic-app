package com.sonicai.app.data.preferences

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * UserPreferences manages persistent key-value storage for:
 * - Last connected Bluetooth device MAC address
 * - Auto-connect toggle
 * - Usage statistics (connection time, songs played)
 * - Voice command toggle
 *
 * Uses SharedPreferences for lightweight synchronous access.
 * (DataStore would be preferred for async, but SharedPrefs is simpler here
 *  since values are read inline at startup.)
 */
@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ── Bluetooth ─────────────────────────────────────────────────────────

    fun saveLastDeviceAddress(address: String) {
        prefs.edit().putString(KEY_LAST_DEVICE, address).apply()
    }

    fun getLastDeviceAddress(): String? = prefs.getString(KEY_LAST_DEVICE, null)

    fun setAutoConnectEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_CONNECT, enabled).apply()
    }

    fun isAutoConnectEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_CONNECT, true)

    // ── Voice Commands ────────────────────────────────────────────────────

    fun setVoiceCommandEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VOICE_COMMANDS, enabled).apply()
    }

    fun isVoiceCommandEnabled(): Boolean = prefs.getBoolean(KEY_VOICE_COMMANDS, false)

    // ── Usage Analytics ───────────────────────────────────────────────────

    /** Increment songs played counter */
    fun incrementSongsPlayed() {
        val current = prefs.getInt(KEY_SONGS_PLAYED, 0)
        prefs.edit().putInt(KEY_SONGS_PLAYED, current + 1).apply()
    }

    fun getSongsPlayed(): Int = prefs.getInt(KEY_SONGS_PLAYED, 0)

    /** Add connected time in minutes */
    fun addConnectedTime(minutes: Int) {
        val current = prefs.getLong(KEY_CONNECTED_TIME_MINUTES, 0)
        prefs.edit().putLong(KEY_CONNECTED_TIME_MINUTES, current + minutes).apply()
    }

    fun getConnectedTimeMinutes(): Long = prefs.getLong(KEY_CONNECTED_TIME_MINUTES, 0)

    /** Returns formatted connected time string, e.g. "3h 24m" */
    fun getConnectedTimeFormatted(): String {
        val total = getConnectedTimeMinutes()
        val hours = total / 60
        val mins = total % 60
        return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
    }

    fun resetUsageStats() {
        prefs.edit()
            .putInt(KEY_SONGS_PLAYED, 0)
            .putLong(KEY_CONNECTED_TIME_MINUTES, 0)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "sonicai_prefs"
        private const val KEY_LAST_DEVICE = "last_device_address"
        private const val KEY_AUTO_CONNECT = "auto_connect"
        private const val KEY_VOICE_COMMANDS = "voice_commands"
        private const val KEY_SONGS_PLAYED = "songs_played"
        private const val KEY_CONNECTED_TIME_MINUTES = "connected_time_minutes"
    }
}
