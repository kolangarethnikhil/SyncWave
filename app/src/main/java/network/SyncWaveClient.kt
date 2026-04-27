package com.syncwave.app.network

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Base64
import android.util.Log
import com.google.gson.Gson
import com.syncwave.app.model.AudioChunkPayload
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
import java.net.Socket
import java.util.LinkedList

class SyncWaveClient(
    private val onConnected: () -> Unit,
    private val onDisconnected: () -> Unit,
    private val onTrackInfo: (TrackInfoPayload) -> Unit,
    private val onError: (String) -> Unit
) {
    companion object {
        const val TAG = "SyncWaveClient"
        const val SAMPLE_RATE = 44100
        const val CHANNEL_CONFIG = AudioFormat.CHANNEL_OUT_STEREO
        const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val gson = Gson()

    private var socket: Socket? = null
    private var reader: BufferedReader? = null
    private var writer: PrintWriter? = null
    private var audioTrack: AudioTrack? = null
    private var isConnected = false
    private var volume = 1.0f

    private val audioBuffer = LinkedList<ByteArray>()
    private val bufferLock = Any()

    fun connect(hostIp: String, deviceName: String, deviceId: String) {
        scope.launch {
            try {
                socket = Socket(hostIp, SyncWaveServer.PORT_CONTROL)
                reader = BufferedReader(InputStreamReader(socket!!.getInputStream()))
                writer = PrintWriter(BufferedWriter(OutputStreamWriter(socket!!.getOutputStream())), true)

                val joinMsg = SyncMessage(
                    type = MessageType.JOIN_REQUEST,
                    payload = gson.toJson(
                        JoinRequestPayload(
                            deviceName = deviceName,
                            deviceId = deviceId,
                            androidVersion = android.os.Build.VERSION.SDK_INT
                        )
                    )
                )

                writer!!.println(joinMsg.toJson())

                isConnected = true
                initAudioTrack()
                startAudioPlaybackLoop()

                withContext(Dispatchers.Main) { onConnected() }
                Log.i(TAG, "Connected to host at $hostIp")

                receiveMessages()
            } catch (e: Exception) {
                Log.e(TAG, "Connection error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    onError("Cannot connect: ${e.message}")
                }
                disconnect()
            }
        }
    }

    private suspend fun receiveMessages() {
        try {
            while (isConnected) {
                val line = reader?.readLine() ?: break
                val msg = SyncMessage.fromJson(line)

                when (msg.type) {
                    MessageType.AUDIO_CHUNK -> handleAudioChunk(msg)
                    MessageType.SYNC_TIMESTAMP -> handleSyncTimestamp(msg)
                    MessageType.PLAY_COMMAND -> handlePlayCommand(msg)
                    MessageType.PAUSE_COMMAND -> pausePlayback()
                    MessageType.VOLUME_CHANGE -> {
                        val v = msg.payload.toFloatOrNull()?.div(100f) ?: 1f
                        setVolume(v)
                    }
                    MessageType.TRACK_INFO -> {
                        val info = gson.fromJson(msg.payload, TrackInfoPayload::class.java)
                        withContext(Dispatchers.Main) { onTrackInfo(info) }
                    }
                    MessageType.HEARTBEAT,
                    MessageType.ACK -> Unit
                    else -> Unit
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Receive error: ${e.message}", e)
        } finally {
            withContext(Dispatchers.Main) { onDisconnected() }
            disconnect()
        }
    }

    private fun handleAudioChunk(msg: SyncMessage) {
        val chunk = gson.fromJson(msg.payload, AudioChunkPayload::class.java)
        val pcmBytes = Base64.decode(chunk.pcmBase64, Base64.NO_WRAP)

        synchronized(bufferLock) {
            audioBuffer.add(pcmBytes)
            while (audioBuffer.size > 96) {
                audioBuffer.poll()
            }
        }
    }

    private fun handleSyncTimestamp(msg: SyncMessage) {
        val payload = gson.fromJson(msg.payload, SyncTimestampPayload::class.java)

        val response = SyncMessage(
            type = MessageType.LATENCY_RESPONSE,
            payload = gson.toJson(
                LatencyResponsePayload(
                    sequenceId = payload.sequenceId,
                    hostTimestamp = payload.hostTimestamp,
                    listenerReceiveTimestamp = System.currentTimeMillis(),
                    listenerSendTimestamp = System.currentTimeMillis()
                )
            )
        )

        writer?.println(response.toJson())
    }

    private fun handlePlayCommand(msg: SyncMessage) {
        val cmd = gson.fromJson(msg.payload, PlayCommandPayload::class.java)
        val waitMs = cmd.playAtTimestamp - System.currentTimeMillis()

        scope.launch {
            if (waitMs > 0) delay(waitMs)
            audioTrack?.play()
        }
    }

    private fun initAudioTrack() {
        val minBufferSize = AudioTrack.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)

        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(CHANNEL_CONFIG)
                    .setEncoding(AUDIO_FORMAT)
                    .build()
            )
            .setBufferSizeInBytes(minBufferSize * 4)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack?.setVolume(volume)
        audioTrack?.play()
        Log.i(TAG, "AudioTrack initialized and playing")
    }

    private fun startAudioPlaybackLoop() {
        scope.launch(Dispatchers.IO) {
            while (isConnected) {
                val chunk: ByteArray? = synchronized(bufferLock) {
                    if (audioBuffer.size >= 2) audioBuffer.poll() else null
                }

                if (chunk != null) {
                    audioTrack?.write(chunk, 0, chunk.size)
                } else {
                    delay(5)
                }
            }
        }
    }

    fun pausePlayback() {
        try {
            audioTrack?.pause()
        } catch (_: Exception) {
        }
    }

    fun setVolume(v: Float) {
        volume = v.coerceIn(0f, 1f)
        audioTrack?.setVolume(volume)
    }

    fun disconnect() {
        isConnected = false

        try {
            writer?.println(SyncMessage(type = MessageType.LEAVE).toJson())
        } catch (_: Exception) {
        }

        try {
            audioTrack?.stop()
        } catch (_: Exception) {
        }

        try {
            audioTrack?.release()
        } catch (_: Exception) {
        }
        audioTrack = null

        try {
            reader?.close()
        } catch (_: Exception) {
        }

        try {
            writer?.close()
        } catch (_: Exception) {
        }

        try {
            socket?.close()
        } catch (_: Exception) {
        }

        synchronized(bufferLock) { audioBuffer.clear() }
        scope.cancel()
    }
}