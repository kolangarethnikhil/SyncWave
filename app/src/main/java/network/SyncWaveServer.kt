package com.syncwave.app.network

import android.util.Base64
import android.util.Log
import com.google.gson.Gson
import com.syncwave.app.model.AudioChunkPayload
import com.syncwave.app.model.ConnectedListener
import com.syncwave.app.model.JoinRequestPayload
import com.syncwave.app.model.LatencyResponsePayload
import com.syncwave.app.model.MessageType
import com.syncwave.app.model.PlayCommandPayload
import com.syncwave.app.model.SyncMessage
import com.syncwave.app.model.SyncTimestampPayload
import com.syncwave.app.model.TrackInfoPayload
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.io.PrintWriter
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

class SyncWaveServer(
    private val onListenerJoined: (ConnectedListener) -> Unit,
    private val onListenerLeft: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    companion object {
        const val PORT_CONTROL = 9876
        const val TAG = "SyncWaveServer"
        const val AUDIO_SAMPLE_RATE = 44100
        const val AUDIO_CHANNELS = 2
        const val CHUNK_SIZE_BYTES = 4096
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val listeners = ConcurrentHashMap<String, ListenerConnection>()
    private val gson = Gson()
    private val chunkCounter = AtomicLong(0)
    private val sequenceCounter = AtomicLong(0)

    private var serverSocket: ServerSocket? = null
    private var isRunning = false

    // ✅ FIX BUG 2: Track streaming state so new joiners get PLAY_COMMAND
    @Volatile
    private var isStreaming = false
    private var currentTrackTitle = ""
    private var currentTrackArtist = ""
    private var currentTrackSource = ""

    fun start() {
        if (isRunning) return
        isRunning = true

        scope.launch {
            try {
                serverSocket = ServerSocket(PORT_CONTROL)
                Log.i(TAG, "Server started on port $PORT_CONTROL")

                while (isRunning) {
                    val socket = serverSocket?.accept() ?: break
                    handleNewConnection(socket)
                }
            } catch (e: Exception) {
                if (isRunning) {
                    Log.e(TAG, "Server error: ${e.message}", e)
                    onError("Server error: ${e.message}")
                }
            }
        }

        scope.launch {
            while (isRunning) {
                delay(5000)
                calibrateAllListeners()
            }
        }
    }

    private fun handleNewConnection(socket: Socket) {
        scope.launch {
            try {
                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                val writer = PrintWriter(BufferedWriter(OutputStreamWriter(socket.getOutputStream())), true)

                val firstLine = reader.readLine() ?: run {
                    socket.close()
                    return@launch
                }

                val joinMsg = SyncMessage.fromJson(firstLine)
                if (joinMsg.type != MessageType.JOIN_REQUEST) {
                    socket.close()
                    return@launch
                }

                val joinPayload = gson.fromJson(joinMsg.payload, JoinRequestPayload::class.java)
                val listener = ConnectedListener(
                    deviceId = joinPayload.deviceId,
                    deviceName = joinPayload.deviceName
                )

                val conn = ListenerConnection(listener, socket, reader, writer)
                listeners[listener.deviceId] = conn

                withContext(Dispatchers.Main) {
                    onListenerJoined(listener)
                }

                sendToListener(conn, SyncMessage(type = MessageType.ACK, payload = "welcome"))

                // ✅ FIX BUG 2: If host is already streaming, send track info + PLAY_COMMAND
                // to the new joiner immediately so their AudioTrack starts playing
                if (isStreaming) {
                    Log.i(TAG, "New listener joined during active stream — sending play command")
                    sendToListener(
                        conn,
                        SyncMessage(
                            type = MessageType.TRACK_INFO,
                            payload = gson.toJson(
                                TrackInfoPayload(
                                    title = currentTrackTitle,
                                    artist = currentTrackArtist,
                                    source = currentTrackSource,
                                    durationMs = 0
                                )
                            )
                        )
                    )
                    // Small buffer to let client fill audio buffer before playing
                    val playAt = System.currentTimeMillis() + 500L
                    sendToListener(
                        conn,
                        SyncMessage(
                            type = MessageType.PLAY_COMMAND,
                            payload = gson.toJson(
                                PlayCommandPayload(
                                    playAtTimestamp = playAt,
                                    bufferMs = 500
                                )
                            )
                        )
                    )
                }

                listenToListener(conn)
            } catch (e: Exception) {
                Log.e(TAG, "Connection error: ${e.message}", e)
            }
        }
    }

    private suspend fun listenToListener(conn: ListenerConnection) {
        try {
            while (isRunning && !conn.socket.isClosed) {
                val line = conn.reader.readLine() ?: break
                val msg = SyncMessage.fromJson(line)

                when (msg.type) {
                    MessageType.LATENCY_RESPONSE -> handleLatencyResponse(conn, msg)
                    MessageType.LEAVE -> {
                        removeListener(conn)
                        break
                    }
                    else -> Unit
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Listener read error: ${e.message}", e)
        } finally {
            removeListener(conn)
        }
    }

    private fun calibrateAllListeners() {
        listeners.values.forEach { conn ->
            scope.launch {
                val seqId = sequenceCounter.incrementAndGet()
                sendToListener(
                    conn,
                    SyncMessage(
                        type = MessageType.SYNC_TIMESTAMP,
                        payload = gson.toJson(
                            SyncTimestampPayload(
                                hostTimestamp = System.currentTimeMillis(),
                                sequenceId = seqId
                            )
                        )
                    )
                )
            }
        }
    }

    private fun handleLatencyResponse(conn: ListenerConnection, msg: SyncMessage) {
        val resp = gson.fromJson(msg.payload, LatencyResponsePayload::class.java)
        val rtt = System.currentTimeMillis() - resp.hostTimestamp
        conn.listener.latencyMs = rtt / 2
        conn.listener.offsetMs = rtt / 2
    }

    fun broadcastAudioChunk(pcmData: ByteArray, sampleRate: Int = AUDIO_SAMPLE_RATE) {
        if (listeners.isEmpty()) return

        val encoded = Base64.encodeToString(pcmData, Base64.NO_WRAP)
        val payload = gson.toJson(
            AudioChunkPayload(
                chunkId = chunkCounter.incrementAndGet(),
                sampleRate = sampleRate,
                channels = AUDIO_CHANNELS,
                pcmBase64 = encoded
            )
        )

        val msg = SyncMessage(type = MessageType.AUDIO_CHUNK, payload = payload)

        // ✅ FIX BUG 3: Write to each listener synchronously within a single coroutine
        // per listener — avoids concurrent writes to the same PrintWriter
        listeners.values.forEach { conn ->
            scope.launch {
                sendToListener(conn, msg)
            }
        }
    }

    fun sendPlayCommand(bufferMs: Int = 300) {
        val maxLatency = listeners.values.maxOfOrNull { it.listener.latencyMs } ?: 0L
        val playAt = System.currentTimeMillis() + maxLatency + bufferMs

        broadcastToAll(
            SyncMessage(
                type = MessageType.PLAY_COMMAND,
                payload = gson.toJson(
                    PlayCommandPayload(
                        playAtTimestamp = playAt,
                        bufferMs = bufferMs
                    )
                )
            )
        )
    }

    fun sendPauseCommand() {
        isStreaming = false  // ✅ Mark streaming stopped
        broadcastToAll(SyncMessage(type = MessageType.PAUSE_COMMAND))
    }

    fun sendTrackInfo(title: String, artist: String, source: String, durationMs: Long) {
        // ✅ FIX BUG 2: Store track info and mark streaming active
        isStreaming = true
        currentTrackTitle = title
        currentTrackArtist = artist
        currentTrackSource = source

        broadcastToAll(
            SyncMessage(
                type = MessageType.TRACK_INFO,
                payload = gson.toJson(
                    TrackInfoPayload(
                        title = title,
                        artist = artist,
                        source = source,
                        durationMs = durationMs
                    )
                )
            )
        )
    }

    fun setListenerVolume(deviceId: String, volume: Int) {
        val conn = listeners[deviceId] ?: return
        conn.listener.volume = volume

        scope.launch {
            sendToListener(
                conn,
                SyncMessage(
                    type = MessageType.VOLUME_CHANGE,
                    payload = volume.toString()
                )
            )
        }
    }

    private fun broadcastToAll(msg: SyncMessage) {
        listeners.values.forEach { conn ->
            scope.launch { sendToListener(conn, msg) }
        }
    }

    // ✅ FIX BUG 3: Synchronize on conn.writer to prevent concurrent coroutines
    // from interleaving JSON lines on the same PrintWriter
    private fun sendToListener(conn: ListenerConnection, msg: SyncMessage) {
        try {
            synchronized(conn.writer) {
                conn.writer.println(msg.toJson())
            }
        } catch (e: Exception) {
            Log.e(TAG, "Send error to ${conn.listener.deviceName}: ${e.message}", e)
            removeListener(conn)
        }
    }

    private fun removeListener(conn: ListenerConnection) {
        val removed = listeners.remove(conn.listener.deviceId) ?: return

        try {
            removed.socket.close()
        } catch (_: Exception) {}

        scope.launch(Dispatchers.Main) {
            onListenerLeft(removed.listener.deviceId)
        }
    }

    fun getConnectedListeners(): List<ConnectedListener> = listeners.values.map { it.listener }

    fun getHostIpAddress(): String {
        return try {
            NetworkInterface.getNetworkInterfaces().toList()
                .flatMap { it.inetAddresses.toList() }
                .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
                ?.hostAddress
                ?: "Unknown"
        } catch (_: Exception) {
            "Unknown"
        }
    }

    fun stop() {
        isRunning = false
        isStreaming = false
        broadcastToAll(SyncMessage(type = MessageType.PAUSE_COMMAND))

        listeners.values.forEach {
            try { it.socket.close() } catch (_: Exception) {}
        }
        listeners.clear()

        try { serverSocket?.close() } catch (_: Exception) {}

        scope.cancel()
    }

    private inner class ListenerConnection(
        val listener: ConnectedListener,
        val socket: Socket,
        val reader: BufferedReader,
        val writer: PrintWriter
    )
}