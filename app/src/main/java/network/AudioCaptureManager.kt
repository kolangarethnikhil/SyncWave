package com.syncwave.app.network

import android.annotation.SuppressLint
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AudioCaptureManager(
    private val context: Context,
    private val server: SyncWaveServer,
    private val onError: (String) -> Unit,
    private val onCaptureStarted: () -> Unit = {}
) {
    companion object {
        const val TAG = "AudioCaptureManager"
        const val SAMPLE_RATE = 44100
        const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var captureJob: Job? = null
    private var audioRecord: AudioRecord? = null
    private var capturing = false

    private fun hasRecordAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
    }

    fun isCapturing(): Boolean = capturing

    @SuppressLint("MissingPermission")
    fun startMicCapture() {
        if (capturing) return
        if (!hasRecordAudioPermission()) {
            onError("Microphone permission is required.")
            return
        }

        val channelConfig = AudioFormat.CHANNEL_IN_STEREO
        val minBuffer = AudioRecord.getMinBufferSize(SAMPLE_RATE, channelConfig, AUDIO_FORMAT)
        if (minBuffer <= 0) {
            onError("Audio capture is not available on this device.")
            return
        }

        val bufferSize = minBuffer * 4
        val record = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                channelConfig,
                AUDIO_FORMAT,
                bufferSize
            )
        } catch (e: SecurityException) {
            onError("Microphone permission is required.")
            return
        }

        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            onError("Microphone is not available.")
            return
        }

        audioRecord = record
        capturing = true
        try {
            record.startRecording()
        } catch (e: SecurityException) {
            record.release()
            audioRecord = null
            capturing = false
            onError("Microphone permission is required.")
            return
        }


        captureJob = scope.launch {
            val buffer = ByteArray(SyncWaveServer.CHUNK_SIZE_BYTES)
            while (isActive && capturing) {
                val bytesRead = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                if (bytesRead > 0) {
                    server.broadcastAudioChunk(buffer.copyOf(bytesRead), SAMPLE_RATE)
                }
            }
        }

        // ✅ FIX: Notify that capture started successfully
        onCaptureStarted()
        Log.i(TAG, "Microphone capture started")
    }

    @SuppressLint("MissingPermission")
    fun startPlaybackCapture(mediaProjection: MediaProjection) {
        Log.i(TAG, "startPlaybackCapture requested; sdk=${Build.VERSION.SDK_INT}")
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Log.w(TAG, "Playback capture unsupported on sdk=${Build.VERSION.SDK_INT}")
            onError("Playback capture requires Android 10 or newer.")
            return
        }
        if (capturing) {
            Log.i(TAG, "startPlaybackCapture ignored: already capturing")
            return
        }
        if (!hasRecordAudioPermission()) {
            Log.w(TAG, "startPlaybackCapture blocked: RECORD_AUDIO missing")
            onError("Audio permission is required for playback capture.")
            return
        }

        val channelConfig = AudioFormat.CHANNEL_IN_STEREO
        val minBuffer = AudioRecord.getMinBufferSize(SAMPLE_RATE, channelConfig, AUDIO_FORMAT)
        if (minBuffer <= 0) {
            onError("Playback capture is not available on this device.")
            return
        }

        val bufferSize = minBuffer * 4

        try {
            val config = AudioPlaybackCaptureConfiguration.Builder(mediaProjection)
                .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                .addMatchingUsage(AudioAttributes.USAGE_GAME)
                .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
                .build()

            val record = AudioRecord.Builder()
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AUDIO_FORMAT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(channelConfig)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setAudioPlaybackCaptureConfig(config)
                .build()

            if (record.state != AudioRecord.STATE_INITIALIZED) {
                Log.e(TAG, "AudioRecord init failed for playback capture")
                record.release()
                onError("Could not start device audio capture.")
                return
            }

            audioRecord = record
            capturing = true
            try {
                record.startRecording()
            } catch (e: SecurityException) {
                record.release()
                audioRecord = null
                capturing = false
                onError("Audio permission is required for playback capture.")
                return
            }

            // ✅ REMOVED: server.sendTrackInfo(...) and server.sendPlayCommand(...)
            // These are now handled by SyncWaveServer when a listener joins


            captureJob = scope.launch {
                val buffer = ByteArray(SyncWaveServer.CHUNK_SIZE_BYTES)
                var consecutiveZeroReads = 0
                while (isActive && capturing) {
                    val bytesRead = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                    if (bytesRead > 0) {
                        consecutiveZeroReads = 0
                        server.broadcastAudioChunk(buffer.copyOf(bytesRead), SAMPLE_RATE)
                    } else {
                        consecutiveZeroReads++
                        if (consecutiveZeroReads % 200 == 0) {
                            Log.w(TAG, "Playback capture is active but producing no audio bytes")
                        }
                    }
                }
            }

            // ✅ FIX: Notify that capture started successfully
            onCaptureStarted()
            Log.i(TAG, "Playback capture started")
        } catch (e: Exception) {
            Log.e(TAG, "Playback capture error: ${e.message}", e)
            onError("Unable to start playback capture: ${e.message}")
        }
    }

    fun stopCapture() {
        capturing = false

        scope.launch {
            captureJob?.cancelAndJoin()
            captureJob = null
        }

        try {
            audioRecord?.stop()
        } catch (_: Exception) {
        }

        try {
            audioRecord?.release()
        } catch (_: Exception) {
        }

        audioRecord = null
        server.sendPauseCommand()
        Log.i(TAG, "Capture stopped")
    }
}