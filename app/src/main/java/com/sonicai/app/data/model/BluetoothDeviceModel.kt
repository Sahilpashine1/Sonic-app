package com.sonicai.app.data.model

/**
 * Represents the type of a connected Bluetooth audio device.
 * Used to show the appropriate icon and category in the UI.
 */
enum class DeviceType {
    SPEAKER,
    HEADPHONES,
    EARBUDS,
    UNKNOWN
}

/**
 * Represents the current connection state of a Bluetooth device.
 */
enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    FAILED
}

/**
 * Data model for a Bluetooth audio device discovered by the scan or stored from past connections.
 *
 * @param address   The unique MAC address (e.g. "AA:BB:CC:DD:EE:FF")
 * @param name      Display name (e.g. "Portronics SoundDrum P")
 * @param type      Inferred device type based on device class
 * @param isConnected Whether the device is currently connected via A2DP
 * @param batteryLevel Battery percentage 0-100, null if unsupported
 * @param signalStrength RSSI in dBm, null if not scanned recently
 * @param isPaired  Whether the device is already bonded/paired
 * @param isLastUsed Whether this was the last connected device (auto-connect candidate)
 */
data class BluetoothDeviceModel(
    val address: String,
    val name: String,
    val type: DeviceType = DeviceType.UNKNOWN,
    val isConnected: Boolean = false,
    val batteryLevel: Int? = null,
    val signalStrength: Int? = null,
    val isPaired: Boolean = false,
    val isLastUsed: Boolean = false
) {
    /** Returns a user-friendly name with fallback for unnamed devices */
    val displayName: String get() = name.ifBlank { "Unknown Device ($address)" }

    /** Returns true if battery info is available and not critically low */
    val hasBatteryInfo: Boolean get() = batteryLevel != null

    /** Returns battery level icon description */
    val batteryDescription: String get() = when (batteryLevel) {
        null -> "N/A"
        in 0..20 -> "Low ($batteryLevel%)"
        in 21..60 -> "Medium ($batteryLevel%)"
        else -> "Good ($batteryLevel%)"
    }
}
