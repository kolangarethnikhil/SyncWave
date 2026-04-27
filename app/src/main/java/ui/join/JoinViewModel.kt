package com.syncwave.app.ui.join

import android.app.Application
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import com.syncwave.app.model.NearbyDiscoveredSession
import com.syncwave.app.model.SessionSharePayload
import com.syncwave.app.model.TrackInfoPayload
import com.syncwave.app.nearby.NearbySessionManager
import com.syncwave.app.network.SyncWaveClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class JoinViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext

    private val _uiState = MutableStateFlow(
        JoinUiState(
            sessionName = "Waiting for session",
            hostName = "Unknown host",
            statusText = "Enter an IP, scan QR, or use Nearby to join a session.",
            nearbyStatusText = "Nearby discovery is off."
        )
    )
    val uiState: StateFlow<JoinUiState> = _uiState.asStateFlow()

    private var client: SyncWaveClient? = null

    private val nearbyManager = NearbySessionManager(app) { error ->
        _uiState.update {
            it.copy(
                isConnecting = false,
                nearbyRunning = false,
                nearbyStatusText = "Nearby discovery is off.",
                statusText = error
            )
        }
    }

    fun updateHostIpInput(value: String) {
        _uiState.update { it.copy(hostIpInput = value) }
    }

    fun connect() {
        val hostIp = _uiState.value.hostIpInput.trim()
        if (hostIp.isBlank()) {
            _uiState.update { it.copy(statusText = "Enter the host IP address.") }
            return
        }
        connectToHost(hostIp)
    }

    fun connectToHost(hostIp: String) {
        disconnectInternal(notifyUi = false)

        _uiState.update {
            it.copy(
                isConnecting = true,
                statusText = "Connecting to $hostIp…",
                hostIpInput = hostIp,
                hostName = "Host @ $hostIp"
            )
        }

        val deviceName =
            Settings.Global.getString(app.contentResolver, "device_name")
                ?: Build.MODEL

        val deviceId =
            Settings.Secure.getString(app.contentResolver, Settings.Secure.ANDROID_ID)

        client = SyncWaveClient(
            onConnected = {
                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        isConnected = true,
                        statusText = "Connected. Waiting for host audio…",
                        connectionQuality = "Connected"
                    )
                }
            },
            onDisconnected = {
                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        isConnected = false,
                        statusText = "Disconnected.",
                        connectionQuality = "Disconnected"
                    )
                }
            },
            onTrackInfo = { info: TrackInfoPayload ->
                _uiState.update { current ->
                    current.copy(
                        sessionName = if (current.sessionName == "Waiting for session") info.title else current.sessionName,
                        trackName = info.title,
                        artistInfo = "${info.artist} • ${info.source}"
                    )
                }
            },
            onError = { error ->
                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        isConnected = false,
                        statusText = error,
                        connectionQuality = "Error"
                    )
                }
            }
        )

        client?.connect(hostIp, deviceName, deviceId)
    }

    fun disconnect() {
        disconnectInternal(notifyUi = true)
    }

    private fun disconnectInternal(notifyUi: Boolean) {
        client?.disconnect()
        client = null
        if (notifyUi) {
            _uiState.update {
                it.copy(
                    isConnecting = false,
                    isConnected = false,
                    statusText = "Disconnected.",
                    connectionQuality = "Disconnected"
                )
            }
        }
    }

    fun setVolumePercent(percent: Int) {
        val safe = percent.coerceIn(0, 100)
        client?.setVolume(safe / 100f)
        _uiState.update { it.copy(volumePercent = safe) }
    }

    fun onQrScannedJson(json: String) {
        try {
            val payload = SessionSharePayload.fromJson(json)
            _uiState.update {
                it.copy(
                    hostIpInput = payload.hostIp,
                    sessionName = payload.sessionName.ifBlank { "SyncWave Session" },
                    hostName = payload.hostName.ifBlank { "Host @ ${payload.hostIp}" },
                    statusText = "QR session loaded. Host IP: ${payload.hostIp}"
                )
            }
            connectToHost(payload.hostIp)
        } catch (_: Exception) {
            _uiState.update { it.copy(statusText = "Invalid SyncWave QR.") }
        }
    }

    fun toggleNearbyDiscovery() {
        if (_uiState.value.nearbyRunning) {
            nearbyManager.stopDiscovery()
            _uiState.update {
                it.copy(
                    nearbyRunning = false,
                    nearbyStatusText = "Nearby discovery is off.",
                    nearbySessions = emptyList()
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                nearbyRunning = true,
                nearbyStatusText = "Searching for nearby SyncWave hosts…",
                nearbySessions = emptyList()
            )
        }

        nearbyManager.startDiscovery(
            onFound = { session ->
                _uiState.update { state ->
                    if (state.nearbySessions.any { it.endpointId == session.endpointId }) {
                        state
                    } else {
                        state.copy(
                            nearbySessions = state.nearbySessions + session
                        )
                    }
                }
            },
            onLost = { endpointId ->
                _uiState.update { state ->
                    state.copy(
                        nearbySessions = state.nearbySessions.filterNot { it.endpointId == endpointId }
                    )
                }
            },
            onResolved = { payload ->
                _uiState.update {
                    it.copy(
                        nearbyRunning = false,
                        nearbyStatusText = "Nearby discovery is off.",
                        hostIpInput = payload.hostIp,
                        sessionName = payload.sessionName.ifBlank { "SyncWave Session" },
                        hostName = payload.hostName.ifBlank { "Host @ ${payload.hostIp}" },
                        statusText = "Nearby session loaded. Host IP: ${payload.hostIp}"
                    )
                }
                nearbyManager.stopDiscovery()
                connectToHost(payload.hostIp)
            }
        )
    }

    fun connectToNearbySession(item: NearbyDiscoveredSession) {
        val localName = Settings.Global.getString(app.contentResolver, "device_name") ?: Build.MODEL
        _uiState.update {
            it.copy(statusText = "Connecting to nearby host: ${item.endpointName}…")
        }
        nearbyManager.requestConnection(item.endpointId, localName)
    }

    override fun onCleared() {
        nearbyManager.stopDiscovery()
        disconnectInternal(notifyUi = false)
        super.onCleared()
    }
}
