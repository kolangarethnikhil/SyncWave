package com.syncwave.app.ui.host

data class HostListenerRosterItem(
    val displayName: String,
    val latencyMs: Long,
    val isConnected: Boolean = true
)

data class HostUiState(
    val sessionCode: String = "------",
    val hostIp: String = "Getting IP...",
    val deviceName: String = "",
    val listenerCount: Int = 0,
    val currentLatencyMs: Long = 0,
    val isStreaming: Boolean = false,
    val statusText: String = "Waiting for listeners. Start live sharing or share your room.",
    val nearbyActive: Boolean = false,
    val qrTitle: String = "",
    val qrSubtitle: String = "",
    val qrJson: String? = null,
    val listeners: List<HostListenerRosterItem> = emptyList(),
    val projectionTitle: String = "MAIN ROOM PROJECTION",
    val projectionSubtitle: String = "Ready for preview"
)