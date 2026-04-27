package com.syncwave.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.syncwave.app.R
import com.syncwave.app.model.ConnectedListener
import com.syncwave.app.network.AudioCaptureManager
import com.syncwave.app.network.LocalFilePlayer
import com.syncwave.app.network.SyncWaveServer
import com.syncwave.app.ui.main.MainActivity

class SyncWaveService : Service() {

    companion object {
        const val CHANNEL_ID = "syncwave_stream"
        const val NOTIFICATION_ID = 1001
        const val ACTION_STOP = "com.syncwave.STOP"
        const val ACTION_PROMOTE_MEDIA_PROJECTION = "com.syncwave.PROMOTE_MEDIA_PROJECTION"
    }

    inner class SyncWaveBinder : Binder() {
        fun getService(): SyncWaveService = this@SyncWaveService
    }

    private val binder = SyncWaveBinder()
    private var hostModeStarted = false     // ← NEW LINE 37

    var server: SyncWaveServer? = null
        private set

    var localFilePlayer: LocalFilePlayer? = null
        private set

    var audioCaptureManager: AudioCaptureManager? = null
        private set

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_PROMOTE_MEDIA_PROJECTION -> {
                promoteToMediaProjectionForeground()
                return START_STICKY
            }

            else -> {
                startNormalForeground()
                return START_STICKY
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder = binder

    fun startHostMode(
        onListenerJoined: (ConnectedListener) -> Unit,
        onListenerLeft: (String) -> Unit,
        onError: (String) -> Unit,
        onCaptureStarted: () -> Unit = {}
    ) {
        if (hostModeStarted) {
            android.util.Log.w("SyncWaveService", "startHostMode called twice — ignoring")
            return
        }
        hostModeStarted = true
        if (server == null) {
            server = SyncWaveServer(onListenerJoined, onListenerLeft, onError)
            server?.start()
        }

        if (audioCaptureManager == null) {
            audioCaptureManager = AudioCaptureManager(
                context = this,
                server = server!!,
                onError = onError,
                onCaptureStarted = onCaptureStarted
            )
        }

        updateNotification("Hosting — waiting for listeners")
    }

    fun startLocalFilePlayer(
        onPlaybackStateChanged: (Boolean) -> Unit,
        onPositionChanged: (Long, Long) -> Unit,
        onError: (String) -> Unit
    ) {
        server?.let {
            if (localFilePlayer == null) {
                localFilePlayer = LocalFilePlayer(
                    context = this,
                    server = it,
                    onPlaybackStateChanged = onPlaybackStateChanged,
                    onPositionChanged = onPositionChanged,
                    onError = onError
                )
            }
        }
    }

    fun stopHostMode() {
        hostModeStarted = false
        localFilePlayer?.release()
        localFilePlayer = null

        audioCaptureManager?.stopCapture()
        audioCaptureManager = null

        server?.stop()
        server = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "SyncWave Streaming",
                NotificationManager.IMPORTANCE_LOW
            )
            channel.setSound(null, null)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(text: String): Notification {
        val tapIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopPending = PendingIntent.getService(
            this,
            1,
            Intent(this, SyncWaveService::class.java).apply {
                action = ACTION_STOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_sync_wave)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(text)
            .setContentIntent(tapIntent)
            .addAction(R.drawable.ic_stop, getString(R.string.stop), stopPending)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun startNormalForeground() {
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification("SyncWave active"),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                0
            }
        )
    }

    fun promoteToMediaProjectionForeground() {
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification("Preparing screen/audio capture"),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            } else {
                0
            }
        )
    }

    fun updateNotification(text: String) {
        getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID, buildNotification(text))
    }

    override fun onDestroy() {
        if (hostModeStarted) {   // ✅ Only stop if actually running
            stopHostMode()
        }
        super.onDestroy()
    }
}