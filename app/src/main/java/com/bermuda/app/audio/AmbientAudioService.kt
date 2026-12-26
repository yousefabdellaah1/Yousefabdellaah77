package com.bermuda.app.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.bermuda.app.BermudaApp
import com.bermuda.app.MainActivity
import com.bermuda.app.R

class AmbientAudioService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val engine = (application as BermudaApp).container.audioEngine
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> {
                engine.togglePlayPause()
                val st = engine.state.value
                startForeground(NOTIFICATION_ID, buildNotification(st.isPlaying, st.activeEntries.size))
            }
            ACTION_STOP -> {
                engine.stopAll()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_UPDATE -> {
                val isPlaying = intent.getBooleanExtra(EXTRA_PLAYING, true)
                val count = intent.getIntExtra(EXTRA_COUNT, 1)
                startForeground(NOTIFICATION_ID, buildNotification(isPlaying, count))
            }
        }
        return START_STICKY
    }

    private fun buildNotification(isPlaying: Boolean, activeCount: Int): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java)
        val openPending = PendingIntent.getActivity(
            this, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleIntent = Intent(this, AmbientAudioService::class.java).apply { action = ACTION_PLAY_PAUSE }
        val togglePending = PendingIntent.getService(
            this, 1, toggleIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AmbientAudioService::class.java).apply { action = ACTION_STOP }
        val stopPending = PendingIntent.getService(
            this, 2, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = getString(R.string.app_name)
        val status = if (isPlaying) getString(R.string.notification_playing) else getString(R.string.notification_paused)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bermuda_logo)
            .setContentTitle(title)
            .setContentText("$status ($activeCount)")
            .setContentIntent(openPending)
            .setOngoing(isPlaying)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isPlaying) "Pause" else "Play",
                togglePending
            )
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPending)
            .build()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.audio_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.audio_channel_desc)
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "bermuda_ambient_audio"
        private const val NOTIFICATION_ID = 7001
        const val ACTION_PLAY_PAUSE = "com.bermuda.app.action.PLAY_PAUSE"
        const val ACTION_STOP = "com.bermuda.app.action.STOP"
        const val ACTION_UPDATE = "com.bermuda.app.action.UPDATE"
        const val EXTRA_PLAYING = "extra_playing"
        const val EXTRA_COUNT = "extra_count"

        fun startOrUpdate(context: Context, isPlaying: Boolean, activeCount: Int) {
            val intent = Intent(context, AmbientAudioService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_PLAYING, isPlaying)
                putExtra(EXTRA_COUNT, activeCount)
            }
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, AmbientAudioService::class.java))
            }
        }
    }
}
