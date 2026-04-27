package com.syncwave.app.ui.host

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjection
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import com.syncwave.app.model.ConnectedListener
import com.syncwave.app.model.SessionSharePayload
import com.syncwave.app.nearby.NearbySessionManager
import com.syncwave.app.service.SyncWaveService
import com.syncwave.app.ui.main.MainActivity
import com.syncwave.app.util.SessionCodeUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HostViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "HostViewModel"
    }

    private val app = application.applicationContext

    private val _uiState = MutableStateFlow(
        HostUiState(
            deviceName = Settings.Global.getString(app.contentResolver, "device_name") ?: Build.MODEL
        )
    )
    val uiState: StateFlow<HostUiState> = _uiState.asStateFlow()

    private var syncService: SyncWaveService? = null
    private var serviceBound = false
    private var mediaProjection: MediaProjection? = null
    private var nearbyAdvertising = false
    private var hostStarted = false

    private var pendingReadyAction: (() -> Unit)? = null

    private val connectedListeners = mutableListOf<ConnectedListener>()

    private val nearbyManager = NearbySessionManager(app) { error ->
        _uiState.update {
            it.copy(
                statusText = error,
                nearbyActive = false
            )
        }
    }

    private val serviceConnection = object : android.content.ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as SyncWaveService.SyncWaveBinder
            syncService = binder.getService()
            serviceBound = true

            if (!hostStarted) {
                startHostingInternal()
            }

            pendingReadyAction?.invoke()
            pendingReadyAction = null
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            syncService = null
            serviceBound = false
        }
    }

    private fun bindToServiceIfNeeded(onReady: (() -> Unit)? = null) {
        if (serviceBound && syncService != null) {
            if (!hostStarted) {
                startHostingInternal()
            }
            onReady?.invoke()
            return
        }

        pendingReadyAction = onReady
        val intent = Intent(app, SyncWaveService::class.java)
        ContextCompat.startForegroundService(app, intent)
        app.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    private fun startHostingInternal() {
        if (hostStarted) return

        syncService?.startHostMode(
            onListenerJoined = { listener ->
                connectedListeners.add(listener)
                refreshHostMeta()
            },
            onListenerLeft = { deviceId ->
                connectedListeners.removeAll { it.deviceId == deviceId }
                refreshHostMeta()
            },
            onError = { error ->
                _uiState.update { it.copy(statusText = error) }
            },
            onCaptureStarted = {
                // ✅ Capture actually started successfully
                _uiState.update {
                    it.copy(
                        isStreaming = true,
                        statusText = "Live device audio sharing is active."
                    )
                }
                syncService?.updateNotification("Hosting live audio — ${connectedListeners.size} listeners")
            }
        )

        hostStarted = true
        refreshHostMeta()
        syncService?.updateNotification("Hosting — ${connectedListeners.size} listeners")
    }

    private fun refreshHostMeta() {
        val ip = syncService?.server?.getHostIpAddress() ?: "Getting IP..."
        val sessionCode = if (ip.startsWith("Getting")) {
            "------"
        } else {
            SessionCodeUtil.create(ip, MainActivity.MODE_PARTY)
        }

        val avgLatency = if (connectedListeners.isEmpty()) {
            0L
        } else {
            connectedListeners.map { it.latencyMs }.average().toLong()
        }

        val roster = connectedListeners.map {
            HostListenerRosterItem(
                displayName = it.deviceName,
                latencyMs = it.latencyMs,
                isConnected = it.isConnected
            )
        }

        _uiState.update {
            it.copy(
                hostIp = ip,
                sessionCode = sessionCode,
                listenerCount = connectedListeners.size,
                currentLatencyMs = avgLatency,
                deviceName = Settings.Global.getString(app.contentResolver, "device_name") ?: Build.MODEL,
                listeners = roster,
                projectionSubtitle = if (connectedListeners.isEmpty()) {
                    "Ready for preview"
                } else {
                    "Live room • ${connectedListeners.size} listeners"
                }
            )
        }
    }

    fun hasProjection(): Boolean = mediaProjection != null

    fun prepareForMediaProjection(onReady: () -> Unit) {
        val promoteIntent = Intent(app, SyncWaveService::class.java).apply {
            action = SyncWaveService.ACTION_PROMOTE_MEDIA_PROJECTION
        }
        ContextCompat.startForegroundService(app, promoteIntent)

        bindToServiceIfNeeded {
            syncService?.promoteToMediaProjectionForeground()
            onReady()
        }
    }

    fun onProjectionGranted(projection: MediaProjection) {
        Log.i(TAG, "MediaProjection granted")
        mediaProjection = projection
        startCapture()
    }

    fun startCapture() {
        Log.i(TAG, "startCapture requested; hasProjection=${mediaProjection != null}")
        bindToServiceIfNeeded {
            val projection = mediaProjection ?: run {
                Log.w(TAG, "startCapture aborted: mediaProjection is null")
                _uiState.update { it.copy(statusText = "Screen/audio capture permission is required.") }
                return@bindToServiceIfNeeded
            }

            Log.i(TAG, "Calling startPlaybackCapture")
            syncService?.audioCaptureManager?.startPlaybackCapture(projection)
            // ✅ FIX: Only update UI state if capture actually starts (permission + initialization succeeds)
            // Error callback will handle failures
            _uiState.update {
                it.copy(
                    statusText = "Starting live device audio sharing..."
                )
            }
            syncService?.updateNotification("Hosting - starting audio capture...")
        }
    }

    fun stopCapture() {
        if (syncService?.audioCaptureManager?.isCapturing() != true) return
        syncService?.audioCaptureManager?.stopCapture()
        _uiState.update {
            it.copy(
                isStreaming = false,
                statusText = "Waiting for listeners. Start live sharing or share your room."
            )
        }
        syncService?.updateNotification("Hosting — ${connectedListeners.size} listeners")
    }

    fun copyIp() {
        bindToServiceIfNeeded {
            val ip = syncService?.server?.getHostIpAddress() ?: return@bindToServiceIfNeeded
            val cm = app.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("SyncWave IP", ip))
            _uiState.update { it.copy(statusText = "Host IP copied: $ip") }
        }
    }

    fun showQr() {
        bindToServiceIfNeeded {
            val payload = buildSharePayload()
            if (payload.hostIp == "Unknown") {
                _uiState.update { it.copy(statusText = "Host IP is not ready yet.") }
                return@bindToServiceIfNeeded
            }

            _uiState.update {
                it.copy(
                    qrTitle = payload.sessionName,
                    qrSubtitle = "${payload.hostName} • ${payload.hostIp} • ${payload.sessionCode}",
                    qrJson = payload.toJson()
                )
            }
        }
    }

    fun dismissQr() {
        _uiState.update {
            it.copy(
                qrTitle = "",
                qrSubtitle = "",
                qrJson = null
            )
        }
    }

    fun toggleNearby() {
        bindToServiceIfNeeded {
            if (nearbyAdvertising) {
                nearbyManager.stopAdvertising()
                nearbyAdvertising = false
                _uiState.update {
                    it.copy(
                        nearbyActive = false,
                        statusText = "Nearby host stopped."
                    )
                }
                return@bindToServiceIfNeeded
            }

            val payload = buildSharePayload()
            if (payload.hostIp == "Unknown") {
                _uiState.update { it.copy(statusText = "Host IP is not ready yet.") }
                return@bindToServiceIfNeeded
            }

            nearbyManager.startAdvertising(
                endpointName = "${payload.sessionName} • ${payload.hostName}",
                payload = payload
            ) {
                nearbyAdvertising = true
                _uiState.update {
                    it.copy(
                        nearbyActive = true,
                        statusText = "Nearby host started."
                    )
                }
            }
        }
    }

    private fun buildSharePayload(): SessionSharePayload {
        val ip = syncService?.server?.getHostIpAddress() ?: "Unknown"
        val hostName = Settings.Global.getString(app.contentResolver, "device_name") ?: Build.MODEL
        val mode = MainActivity.MODE_PARTY
        val sessionCode = if (ip == "Unknown") "------" else SessionCodeUtil.create(ip, mode)

        return SessionSharePayload(
            sessionName = "SyncWave Party",
            sessionCode = sessionCode,
            hostName = hostName,
            hostIp = ip,
            port = 9876,
            mode = mode
        )
    }

    override fun onCleared() {
        if (syncService?.audioCaptureManager?.isCapturing() == true) {
            stopCapture()
        }
        nearbyManager.stopAdvertising()

        try {
            mediaProjection?.stop()
        } catch (_: Exception) {
        }
        mediaProjection = null

        syncService?.stopHostMode()

        if (serviceBound) {
            app.unbindService(serviceConnection)
            serviceBound = false
        }

        app.stopService(Intent(app, SyncWaveService::class.java))
        super.onCleared()
    }
}