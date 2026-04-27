package com.syncwave.app.model

import com.google.gson.Gson

enum class MessageType {
    AUDIO_CHUNK,
    SYNC_TIMESTAMP,
    PLAY_COMMAND,
    PAUSE_COMMAND,
    VOLUME_CHANGE,
    TRACK_INFO,
    HEARTBEAT,
    JOIN_REQUEST,
    LEAVE,
    LATENCY_RESPONSE,
    ACK
}

data class SyncMessage(
    val type: MessageType,
    val payload: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val senderId: String = ""
) {
    fun toJson(): String = Gson().toJson(this)

    companion object {
        fun fromJson(json: String): SyncMessage =
            Gson().fromJson(json, SyncMessage::class.java)
    }
}

data class AudioChunkPayload(
    val chunkId: Long,
    val sampleRate: Int,
    val channels: Int,
    val pcmBase64: String
)

data class SyncTimestampPayload(
    val hostTimestamp: Long,
    val sequenceId: Long
)

data class PlayCommandPayload(
    val playAtTimestamp: Long,
    val bufferMs: Int = 250
)

data class TrackInfoPayload(
    val title: String,
    val artist: String,
    val source: String,
    val durationMs: Long
)

data class JoinRequestPayload(
    val deviceName: String,
    val deviceId: String,
    val androidVersion: Int
)

data class LatencyResponsePayload(
    val sequenceId: Long,
    val hostTimestamp: Long,
    val listenerReceiveTimestamp: Long,
    val listenerSendTimestamp: Long = System.currentTimeMillis()
)

data class ConnectedListener(
    val deviceId: String,
    val deviceName: String,
    var volume: Int = 100,
    var latencyMs: Long = 0,
    var offsetMs: Long = 0,
    var isConnected: Boolean = true
)

data class AudioSource(
    val id: String,
    val appName: String,
    val packageName: String,
    val output: AudioOutput = AudioOutput.PHONE_SPEAKER
)

enum class AudioOutput {
    PHONE_SPEAKER,
    WIRED_HEADSET,
    BLUETOOTH_PRIMARY,
    BLUETOOTH_SECONDARY,
    WIFI_STREAM
}

data class SyncSession(
    val id: String,
    val startTime: Long,
    val endTime: Long = 0,
    val listenerCount: Int,
    val mode: SessionMode,
    val trackName: String
)

enum class SessionMode {
    WIFI_PARTY,
    SILENT_DISCO,
}

data class SessionSharePayload(
    val version: Int = 1,
    val app: String = "SyncWave",
    val sessionName: String,
    val sessionCode: String,
    val hostName: String,
    val hostIp: String,
    val port: Int,
    val mode: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun toJson(): String = Gson().toJson(this)

    companion object {
        fun fromJson(json: String): SessionSharePayload =
            Gson().fromJson(json, SessionSharePayload::class.java)
    }
}

data class NearbyDiscoveredSession(
    val endpointId: String,
    val endpointName: String
)