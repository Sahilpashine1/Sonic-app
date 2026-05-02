package com.sonicai.app.data.repository

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.sonicai.app.data.model.BluetoothDeviceModel
import com.sonicai.app.data.model.ConnectionStatus
import com.sonicai.app.data.model.DeviceType
import com.sonicai.app.data.preferences.UserPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.lang.reflect.Method
import javax.inject.Inject
import javax.inject.Singleton

/**
 * BluetoothRepository manages all Bluetooth device discovery and A2DP connection logic.
 *
 * Key responsibilities:
 * - Scan for nearby Bluetooth devices (classic BR/EDR for audio)
 * - Connect/disconnect via A2DP profile using reflection for the hidden connect() API
 * - Track bonded (paired) devices and emit state changes
 * - Auto-connect to the last used device
 * - Read battery level from Bluetooth extras where supported
 */
@Singleton
class BluetoothRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferences: UserPreferences
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter

    // ── State Flows ──────────────────────────────────────────────────────────

    private val _devices = MutableStateFlow<List<BluetoothDeviceModel>>(emptyList())
    val devices: StateFlow<List<BluetoothDeviceModel>> = _devices.asStateFlow()

    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _connectedDevice = MutableStateFlow<BluetoothDeviceModel?>(null)
    val connectedDevice: StateFlow<BluetoothDeviceModel?> = _connectedDevice.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    // A2DP Profile proxy
    private var a2dpProxy: BluetoothA2dp? = null

    init {
        registerBluetoothReceivers()
        initA2dpProfile()
        loadPairedDevices()
    }

    // ── Bluetooth Profile ─────────────────────────────────────────────────────

    private fun initA2dpProfile() {
        bluetoothAdapter?.getProfileProxy(context, object : BluetoothProfile.ServiceListener {
            override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
                if (profile == BluetoothProfile.A2DP) {
                    a2dpProxy = proxy as BluetoothA2dp
                    updateConnectedDeviceFromProfile()
                }
            }

            override fun onServiceDisconnected(profile: Int) {
                if (profile == BluetoothProfile.A2DP) {
                    a2dpProxy = null
                }
            }
        }, BluetoothProfile.A2DP)
    }

    // ── Paired Devices ────────────────────────────────────────────────────────

    /**
     * Loads all currently bonded (paired) Bluetooth devices and populates
     * the device list. Called at init and after scan completion.
     */
    private fun loadPairedDevices() {
        if (!hasBluetoothPermission()) return
        val bonded = bluetoothAdapter?.bondedDevices ?: return
        val lastAddress = userPreferences.getLastDeviceAddress()

        val pairedModels = bonded
            .filter { it.isAudioDevice() }
            .map { device ->
                device.toModel(
                    isPaired = true,
                    isLastUsed = device.address == lastAddress
                )
            }
        _devices.update { pairedModels }
    }

    // ── Scanning ──────────────────────────────────────────────────────────────

    /** Start Bluetooth discovery for nearby devices */
    fun startScan() {
        if (!hasBluetoothPermission() || bluetoothAdapter?.isEnabled != true) return
        _isScanning.value = true
        bluetoothAdapter?.startDiscovery()
    }

    /** Stop Bluetooth discovery */
    fun stopScan() {
        bluetoothAdapter?.cancelDiscovery()
        _isScanning.value = false
    }

    // ── Connection ────────────────────────────────────────────────────────────

    /**
     * Connect to a Bluetooth A2DP device.
     * Uses reflection to call the hidden BluetoothA2dp.connect() method
     * since it is not part of the public Android SDK.
     */
    fun connect(device: BluetoothDeviceModel) {
        if (!hasBluetoothPermission()) return
        val btDevice = bluetoothAdapter?.getRemoteDevice(device.address) ?: return

        _connectionStatus.value = ConnectionStatus.CONNECTING
        stopScan() // Cancel discovery before connecting

        scope.launch {
            try {
                // Use reflection to call hidden BluetoothA2dp.connect()
                val a2dp = a2dpProxy ?: run {
                    _connectionStatus.value = ConnectionStatus.FAILED
                    return@launch
                }
                val connectMethod: Method = BluetoothA2dp::class.java
                    .getDeclaredMethod("connect", BluetoothDevice::class.java)
                connectMethod.isAccessible = true
                connectMethod.invoke(a2dp, btDevice)

                // The actual connection outcome is received via BroadcastReceiver
                // (BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
            } catch (e: Exception) {
                // Reflection may fail on newer Android versions; log and inform user
                e.printStackTrace()
                _connectionStatus.value = ConnectionStatus.FAILED
            }
        }
    }

    /** Disconnect the currently connected A2DP device */
    fun disconnect() {
        if (!hasBluetoothPermission()) return
        val currentDevice = _connectedDevice.value ?: return
        val btDevice = bluetoothAdapter?.getRemoteDevice(currentDevice.address) ?: return

        scope.launch {
            try {
                val a2dp = a2dpProxy ?: return@launch
                val disconnectMethod: Method = BluetoothA2dp::class.java
                    .getDeclaredMethod("disconnect", BluetoothDevice::class.java)
                disconnectMethod.isAccessible = true
                disconnectMethod.invoke(a2dp, btDevice)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /** Auto-connect to the last used device if available and Bluetooth is on */
    fun autoConnectLastDevice() {
        val lastAddress = userPreferences.getLastDeviceAddress() ?: return
        val device = _devices.value.find { it.address == lastAddress } ?: return
        connect(device)
    }

    // ── BroadcastReceivers ────────────────────────────────────────────────────

    private fun registerBluetoothReceivers() {
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
            // Battery level (supported on some Android versions)
            addAction("android.bluetooth.device.action.BATTERY_LEVEL_CHANGED")
        }
        context.registerReceiver(bluetoothReceiver, filter)
    }

    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {

                // A new device was found during scan
                BluetoothDevice.ACTION_FOUND -> {
                    if (!hasBluetoothPermission()) return
                    val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    } ?: return

                    if (!device.isAudioDevice()) return

                    val rssi = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, Short.MIN_VALUE).toInt()
                    val model = device.toModel(signalStrength = rssi)

                    _devices.update { existing ->
                        if (existing.any { it.address == model.address }) existing
                        else existing + model
                    }
                }

                // Discovery finished — reload paired list
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    _isScanning.value = false
                    loadPairedDevices()
                }

                // A2DP connection state changed
                BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED -> {
                    if (!hasBluetoothPermission()) return
                    val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    } ?: return
                    val state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTED)

                    when (state) {
                        BluetoothProfile.STATE_CONNECTED -> {
                            val model = device.toModel(isConnected = true, isPaired = true)
                            _connectedDevice.value = model
                            _connectionStatus.value = ConnectionStatus.CONNECTED
                            userPreferences.saveLastDeviceAddress(device.address)
                            // Update device in overall list
                            _devices.update { list ->
                                list.map { if (it.address == device.address) model else it.copy(isConnected = false) }
                            }
                        }
                        BluetoothProfile.STATE_DISCONNECTED -> {
                            if (_connectedDevice.value?.address == device.address) {
                                _connectedDevice.value = null
                                _connectionStatus.value = ConnectionStatus.DISCONNECTED
                            }
                            _devices.update { list ->
                                list.map { if (it.address == device.address) it.copy(isConnected = false) else it }
                            }
                        }
                        BluetoothProfile.STATE_CONNECTING -> {
                            _connectionStatus.value = ConnectionStatus.CONNECTING
                        }
                    }
                }

                // Battery level update (device-specific extra)
                "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED" -> {
                    if (!hasBluetoothPermission()) return
                    val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    } ?: return
                    val battery = intent.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL", -1)
                    if (battery in 0..100) {
                        _devices.update { list ->
                            list.map { if (it.address == device.address) it.copy(batteryLevel = battery) else it }
                        }
                        if (_connectedDevice.value?.address == device.address) {
                            _connectedDevice.update { it?.copy(batteryLevel = battery) }
                        }
                    }
                }
            }
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun updateConnectedDeviceFromProfile() {
        if (!hasBluetoothPermission()) return
        val connectedDevices = a2dpProxy?.connectedDevices ?: return
        connectedDevices.firstOrNull()?.let { device ->
            val model = device.toModel(isConnected = true, isPaired = true)
            _connectedDevice.value = model
            _connectionStatus.value = ConnectionStatus.CONNECTED
        }
    }

    /**
     * Checks if the device's Bluetooth class indicates an audio-capable device.
     * Filters for audio devices (speakers, headphones, earbuds).
     */
    private fun BluetoothDevice.isAudioDevice(): Boolean {
        if (!hasBluetoothPermission()) return false
        val deviceClass = bluetoothClass?.deviceClass ?: return false
        return deviceClass in listOf(
            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_WEARABLE_HEADSET,
            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_HANDSFREE,
            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_HEADPHONES,
            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_PORTABLE_AUDIO,
            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_LOUDSPEAKER,
            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_HIFI_AUDIO
        )
    }

    /**
     * Infers the device type from its Bluetooth device class.
     */
    private fun BluetoothDevice.inferDeviceType(): DeviceType {
        if (!hasBluetoothPermission()) return DeviceType.UNKNOWN
        return when (bluetoothClass?.deviceClass) {
            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_LOUDSPEAKER,
            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_PORTABLE_AUDIO,
            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_HIFI_AUDIO -> DeviceType.SPEAKER

            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_HEADPHONES,
            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_HIFI_AUDIO -> DeviceType.HEADPHONES

            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_WEARABLE_HEADSET,
            android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_HANDSFREE -> DeviceType.EARBUDS

            else -> DeviceType.UNKNOWN
        }
    }

    private fun BluetoothDevice.toModel(
        isConnected: Boolean = false,
        isPaired: Boolean = false,
        isLastUsed: Boolean = false,
        signalStrength: Int? = null,
        batteryLevel: Int? = null
    ): BluetoothDeviceModel {
        val deviceName = if (hasBluetoothPermission()) name ?: "Unknown" else "Unknown"
        return BluetoothDeviceModel(
            address = address,
            name = deviceName,
            type = inferDeviceType(),
            isConnected = isConnected,
            batteryLevel = batteryLevel,
            signalStrength = signalStrength,
            isPaired = isPaired,
            isLastUsed = isLastUsed
        )
    }

    private fun hasBluetoothPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.BLUETOOTH
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun isBluetoothEnabled(): Boolean = bluetoothAdapter?.isEnabled == true

    fun cleanup() {
        try {
            context.unregisterReceiver(bluetoothReceiver)
        } catch (_: Exception) {}
        stopScan()
    }
}
