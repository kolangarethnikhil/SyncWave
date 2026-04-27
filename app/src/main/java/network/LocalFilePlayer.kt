package com.syncwave.app.network

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LocalFilePlayer(
    private val context: Context,
    private val server: SyncWaveServer,
    private val onPlaybackStateChanged: (Boolean) -> Unit,
    private val onPositionChanged: (Long, Long) -> Unit,
    private val onError: (String) -> Unit
) {
    companion object {
        const val TAG = "LocalFilePlayer"
        const val TIMEOUT_US = 10_000L
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private var audioTrack: AudioTrack? = null
    private var extractor: MediaExtractor? = null
    private var codec: MediaCodec? = null
    private var durationUs = 0L
    private var currentUri: Uri? = null

    private var decodeJob: Job? = null
    private var prepared = false
    private var started = false
    private var paused = true
    private var released = false

    fun loadFile(uri: Uri) {
        resetInternal()
        currentUri = uri

        scope.launch {
            try {
                setupExtractor(uri)
                prepared = true
                paused = true
                started = false
                released = false

                val title = uri.lastPathSegment ?: "Local audio"
                server.sendTrackInfo(
                    title = title,
                    artist = "Host device",
                    source = "Local file",
                    durationMs = if (durationUs > 0) durationUs / 1000 else 0
                )
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError("Cannot load file: ${e.message}")
                }
            }
        }
    }

    private fun setupExtractor(uri: Uri) {
        extractor = MediaExtractor().apply {
            setDataSource(context, uri, null)
        }

        var audioTrackIndex = -1
        var audioFormat: MediaFormat? = null

        for (i in 0 until (extractor?.trackCount ?: 0)) {
            val format = extractor?.getTrackFormat(i) ?: continue
            val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
            if (mime.startsWith("audio/")) {
                audioTrackIndex = i
                audioFormat = format
                break
            }
        }

        if (audioTrackIndex == -1 || audioFormat == null) {
            throw IllegalStateException("No audio track found in file")
        }

        extractor?.selectTrack(audioTrackIndex)
        durationUs = audioFormat.getLong(MediaFormat.KEY_DURATION)
        val mime = audioFormat.getString(MediaFormat.KEY_MIME) ?: throw IllegalStateException("Missing mime")

        codec = MediaCodec.createDecoderByType(mime)
        codec?.configure(audioFormat, null, null, 0)
    }

    fun play() {
        if (!prepared) {
            onError("No file loaded")
            return
        }

        if (!started) {
            startFreshPlayback()
        } else if (paused) {
            paused = false
            audioTrack?.play()
            server.sendPlayCommand(bufferMs = 220)
            scope.launch(Dispatchers.Main) { onPlaybackStateChanged(true) }
        }
    }

    private fun startFreshPlayback() {
        val decoder = codec ?: run {
            onError("No file loaded")
            return
        }

        try {
            decoder.start()
        } catch (e: Exception) {
            onError("Unable to start playback: ${e.message}")
            return
        }

        val minBuffer = AudioTrack.getMinBufferSize(
            SyncWaveServer.AUDIO_SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SyncWaveServer.AUDIO_SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()
            )
            .setBufferSizeInBytes(minBuffer * 4)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        started = true
        paused = false
        released = false

        audioTrack?.play()
        server.sendPlayCommand(bufferMs = 300)
        scope.launch(Dispatchers.Main) { onPlaybackStateChanged(true) }

        decodeJob = scope.launch(Dispatchers.IO) {
            decodeLoop()
        }
    }

    private suspend fun decodeLoop() {
        val decoder = codec ?: return
        val mediaExtractor = extractor ?: return
        val localTrack = audioTrack ?: return

        val bufferInfo = MediaCodec.BufferInfo()
        var inputDone = false
        var outputDone = false

        while (!outputDone && !released) {
            if (paused) {
                delay(20)
                continue
            }

            if (!inputDone) {
                val inputIndex = decoder.dequeueInputBuffer(TIMEOUT_US)
                if (inputIndex >= 0) {
                    val inputBuffer = decoder.getInputBuffer(inputIndex) ?: continue
                    val sampleSize = mediaExtractor.readSampleData(inputBuffer, 0)

                    if (sampleSize < 0) {
                        decoder.queueInputBuffer(
                            inputIndex,
                            0,
                            0,
                            0,
                            MediaCodec.BUFFER_FLAG_END_OF_STREAM
                        )
                        inputDone = true
                    } else {
                        decoder.queueInputBuffer(
                            inputIndex,
                            0,
                            sampleSize,
                            mediaExtractor.sampleTime,
                            0
                        )

                        val currentMs = mediaExtractor.sampleTime / 1000
                        val totalMs = durationUs / 1000
                        withContext(Dispatchers.Main) {
                            onPositionChanged(currentMs, totalMs)
                        }

                        mediaExtractor.advance()
                    }
                }
            }

            val outputIndex = decoder.dequeueOutputBuffer(bufferInfo, TIMEOUT_US)
            if (outputIndex >= 0) {
                val outputBuffer = decoder.getOutputBuffer(outputIndex)
                if (outputBuffer != null && bufferInfo.size > 0) {
                    val pcmBytes = ByteArray(bufferInfo.size)
                    outputBuffer.get(pcmBytes)
                    outputBuffer.clear()

                    localTrack.write(pcmBytes, 0, pcmBytes.size)
                    server.broadcastAudioChunk(pcmBytes)
                }

                decoder.releaseOutputBuffer(outputIndex, false)

                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                    outputDone = true
                }
            }
        }

        withContext(Dispatchers.Main) {
            onPlaybackStateChanged(false)
        }
        Log.i(TAG, "Playback finished")
        pause()
    }

    fun pause() {
        if (!started) return
        paused = true
        try {
            audioTrack?.pause()
        } catch (_: Exception) {
        }
        server.sendPauseCommand()
        scope.launch(Dispatchers.Main) { onPlaybackStateChanged(false) }
    }

    fun resume() {
        play()
    }

    fun release() {
        released = true
        server.sendPauseCommand()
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
            codec?.stop()
        } catch (_: Exception) {
        }
        try {
            codec?.release()
        } catch (_: Exception) {
        }
        codec = null

        try {
            extractor?.release()
        } catch (_: Exception) {
        }
        extractor = null

        decodeJob?.cancel()
        decodeJob = null
        scope.cancel()
    }

    private fun resetInternal() {
        released = true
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
            codec?.stop()
        } catch (_: Exception) {
        }
        try {
            codec?.release()
        } catch (_: Exception) {
        }
        codec = null

        try {
            extractor?.release()
        } catch (_: Exception) {
        }
        extractor = null

        decodeJob?.cancel()
        decodeJob = null
        prepared = false
        started = false
        paused = true
    }
}