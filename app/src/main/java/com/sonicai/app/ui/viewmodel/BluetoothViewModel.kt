package com.sonicai.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sonicai.app.data.model.BluetoothDeviceModel
import com.sonicai.app.data.model.ConnectionStatus
import com.sonicai.app.data.repository.BluetoothRepository
import com.sonicai.app.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** UI state for the Bluetooth screen */
data class BluetoothUiState(
    val devices: List<BluetoothDeviceModel> = emptyList(),
    val connectedDevice: BluetoothDeviceModel? = null,
    val connectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val isScanning: Boolean = false,
    val isBluetoothEnabled: Boolean = true,
    val errorMessage: String? = null
)

/**
 * BluetoothViewModel manages all state for Bluetooth device scanning and connection.
 * Follows the MVVM pattern: exposes read-only [StateFlow] and accepts intents via functions.
 */
@HiltViewModel
class BluetoothViewModel @Inject constructor(
    private val bluetoothRepository: BluetoothRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(BluetoothUiState())
    val uiState: StateFlow<BluetoothUiState> = _uiState.asStateFlow()

    init {
        // Collect Bluetooth state from repository flows
        viewModelScope.launch {
            bluetoothRepository.devices.collect { devices ->
                _uiState.update { it.copy(devices = devices) }
            }
        }
        viewModelScope.launch {
            bluetoothRepository.connectedDevice.collect { device ->
                _uiState.update { it.copy(connectedDevice = device) }
            }
        }
        viewModelScope.launch {
            bluetoothRepository.connectionStatus.collect { status ->
                _uiState.update { it.copy(connectionStatus = status) }
            }
        }
        viewModelScope.launch {
            bluetoothRepository.isScanning.collect { scanning ->
                _uiState.update { it.copy(isScanning = scanning) }
            }
        }

        // Check initial Bluetooth state
        _uiState.update { it.copy(isBluetoothEnabled = bluetoothRepository.isBluetoothEnabled()) }

        // Auto-connect if enabled
        if (userPreferences.isAutoConnectEnabled()) {
            bluetoothRepository.autoConnectLastDevice()
        }
    }

    fun startScan() {
        if (!bluetoothRepository.isBluetoothEnabled()) {
            _uiState.update { it.copy(errorMessage = "Please enable Bluetooth") }
            return
        }
        _uiState.update { it.copy(errorMessage = null) }
        bluetoothRepository.startScan()
    }

    fun stopScan() = bluetoothRepository.stopScan()

    fun connectDevice(device: BluetoothDeviceModel) {
        _uiState.update { it.copy(errorMessage = null) }
        bluetoothRepository.connect(device)
    }

    fun disconnectDevice() = bluetoothRepository.disconnect()

    fun dismissError() = _uiState.update { it.copy(errorMessage = null) }

    override fun onCleared() {
        super.onCleared()
        bluetoothRepository.stopScan()
    }
}
