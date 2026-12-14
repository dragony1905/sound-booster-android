package com.soundbooster.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.audiofx.LoudnessEnhancer
import android.os.IBinder
import androidx.core.app.NotificationCompat

class AudioBoosterService : Service() {

    private var loudnessEnhancer: LoudnessEnhancer? = null

    companion object {
        const val CHANNEL_ID = "sound_booster_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "com.soundbooster.app.ACTION_START"
        const val ACTION_UPDATE = "com.soundbooster.app.ACTION_UPDATE"
        const val ACTION_STOP = "com.soundbooster.app.ACTION_STOP"
        const val EXTRA_BOOST_PERCENT = "extra_boost_percent"

        @Volatile
        var isRunning: Boolean = false
            private set

        @Volatile
        var currentBoostPercent: Int = 60
            private set

        @Volatile
        var lastError: String? = null
            private set

        var onStateChanged: (() -> Unit)? = null
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopBooster()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START, ACTION_UPDATE -> {
                val percent = intent.getIntExtra(EXTRA_BOOST_PERCENT, currentBoostPercent)
                currentBoostPercent = percent.coerceIn(0, 200)
                startOrUpdateBooster(currentBoostPercent)
            }
        }
        return START_STICKY
    }

    private fun startOrUpdateBooster(percent: Int) {
        try {
            if (loudnessEnhancer == null) {
                loudnessEnhancer = LoudnessEnhancer(0)
            }
            val gainMb = percent * 10
            loudnessEnhancer?.setTargetGain(gainMb)
            loudnessEnhancer?.enabled = percent > 0
            isRunning = true
            lastError = null
        } catch (e: Exception) {
            lastError = e.localizedMessage ?: "Ses efekti başlatılamadı"
            isRunning = false
        }

        val notification = buildNotification(percent)
        startForeground(NOTIFICATION_ID, notification)
        onStateChanged?.invoke()
    }

    private fun stopBooster() {
        try {
            loudnessEnhancer?.enabled = false
            loudnessEnhancer?.release()
        } catch (_: Exception) {
        } finally {
            loudnessEnhancer = null
            isRunning = false
            onStateChanged?.invoke()
        }
    }

    private fun buildNotification(percent: Int): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AudioBoosterService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val db = percent / 10.0
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Sound Booster Aktif")
            .setContentText("Ses güçlendirme: +$percent% (+${String.format("%.1f", db)} dB)")
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentIntent(openPendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Durdur", stopPendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Ses Güçlendirici Servisi",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Arka planda ses güçlendirme durumunu gösterir"
        }
        manager.createNotificationChannel(channel)
    }

    override fun onDestroy() {
        stopBooster()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
