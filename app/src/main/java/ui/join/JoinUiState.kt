package com.syncwave.app.ui.join

import com.syncwave.app.model.NearbyDiscoveredSession

data class JoinUiState(
    val hostIpInput: String = "",
    val isConnected: Boolean = false,
    val isConnecting: Boolean = false,
    val sessionName: String = "Live Session",
    val hostName: String = "Waiting for host",
    val connectionQuality: String = "Waiting…",
    val statusText: String = "Enter an IP, scan QR, or use Nearby to join a session.",
    val trackName: String = "",
    val artistInfo: String = "",
    val volumePercent: Int = 100,
    val nearbyRunning: Boolean = false,
    val nearbyStatusText: String = "Nearby discovery is off.",
    val nearbySessions: List<NearbyDiscoveredSession> = emptyList()
)