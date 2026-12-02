package com.example.lockguard

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import java.util.Locale

class AlarmService : Service(), TextToSpeech.OnInitListener {
    companion object {
        const val ACTION_START = "com.example.lockguard.START_ALARM"
        const val ACTION_STOP = "com.example.lockguard.STOP_ALARM"
        private const val CHANNEL_ID = "lockguard_alarm"
        private const val NOTIFICATION_ID = 701
    }

    private var tone: ToneGenerator? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var alarmActive = false

    override fun onCreate() {
        super.onCreate()
        createChannel()
        tts = TextToSpeech(this, this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopAlarm()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            else -> startAlarm()
        }
        return START_STICKY
    }

    private fun startAlarm() {
        if (alarmActive) return
        alarmActive = true
        startForeground(NOTIFICATION_ID, buildNotification())
        SecurityLog.add(this, "Siren activated")
        try {
            tone = ToneGenerator(AudioManager.STREAM_ALARM, 85)
            // Repeating a moderate dual-tone alarm rather than an ultrasonic/high-frequency tone.
            tone?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 15000)
        } catch (_: Exception) { }
        if (ttsReady) speakWarning()
    }

    private fun speakWarning() {
        tts?.speak(
            "Warning. This phone is protected by LockGuard. The owner has been alerted. Please do not attempt to access this device.",
            TextToSpeech.QUEUE_FLUSH,
            null,
            "lockguard_warning"
        )
    }

    private fun stopAlarm() {
        alarmActive = false
        try { tone?.stopTone(); tone?.release() } catch (_: Exception) { }
        tone = null
        try { tts?.stop() } catch (_: Exception) { }
        SecurityLog.add(this, "Alarm stopped by owner")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts?.language = Locale.US
            if (alarmActive) speakWarning()
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "LockGuard alarm", NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Ongoing anti-theft alarm" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val stopIntent = Intent(this, AlarmService::class.java).setAction(ACTION_STOP)
        val pending = PendingIntent.getService(
            this, 9, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        return builder
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("LockGuard security alarm")
            .setContentText("A failed unlock attempt was detected.")
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "Stop alarm", pending)
            .build()
    }

    override fun onDestroy() {
        stopAlarm()
        try { tts?.shutdown() } catch (_: Exception) { }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
