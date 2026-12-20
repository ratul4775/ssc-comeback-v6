package com.ssccomeback.app.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat

/**
 * Foreground service that actually plays a looping alarm ringtone, vibrates,
 * holds a brief wake lock, and posts Stop / Snooze actions so alarms ring
 * reliably even when the app is in background or the screen is off.
 */
class AlarmRingingService : Service() {
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_START
        val title = intent?.getStringExtra("title") ?: "SSC Comeback Alarm"
        val body = intent?.getStringExtra("body") ?: "এখন পড়ার সময় হয়ে গেছে!"
        val vibrate = intent?.getBooleanExtra("vibrate", true) ?: true

        when (action) {
            ACTION_STOP -> {
                stopAlarmAndSelf()
                return START_NOT_STICKY
            }
            ACTION_SNOOZE -> {
                NotificationHelper.scheduleQuickReminder(this, title, body, 5)
                stopAlarmAndSelf()
                return START_NOT_STICKY
            }
            else -> {
                NotificationHelper.createChannels(this)
                acquireWakeLock()

                val fullScreenIntent = Intent(this, AlarmRingActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    putExtra("title", title)
                    putExtra("body", body)
                }
                val fullPi = PendingIntent.getActivity(
                    this,
                    44001,
                    fullScreenIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val stopIntent = Intent(this, AlarmRingingService::class.java).apply {
                    this.action = ACTION_STOP
                }
                val stopPi = PendingIntent.getService(
                    this,
                    44002,
                    stopIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val snoozeIntent = Intent(this, AlarmRingingService::class.java).apply {
                    this.action = ACTION_SNOOZE
                    putExtra("title", title)
                    putExtra("body", body)
                }
                val snoozePi = PendingIntent.getService(
                    this,
                    44003,
                    snoozeIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notification = NotificationCompat.Builder(this, NotificationHelper.CHANNEL_STUDY_ALARM)
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setOngoing(true)
                    .setAutoCancel(false)
                    .setFullScreenIntent(fullPi, true)
                    .setContentIntent(fullPi)
                    .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop Alarm", stopPi)
                    .addAction(android.R.drawable.ic_lock_idle_alarm, "Snooze 5m", snoozePi)
                    .build()

                startForeground(FOREGROUND_ID, notification)
                startRingtone()
                if (vibrate) startVibration()

                // Launch full-screen wake activity safely
                runCatching { startActivity(fullScreenIntent) }
            }
        }
        return START_STICKY
    }

    private fun acquireWakeLock() {
        runCatching {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
                "ssccomeback:AlarmWakeLock"
            ).apply { acquire(5 * 60_000L) }
        }
    }

    private fun startRingtone() {
        stopRingtone()
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@AlarmRingingService, uri)
                isLooping = true
                prepare()
                start()
            }
        }
    }

    private fun startVibration() {
        runCatching {
            val pattern = longArrayOf(0, 600, 300, 600, 300, 800)
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        }
    }

    private fun stopRingtone() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun stopAlarmAndSelf() {
        stopRingtone()
        runCatching { vibrator?.cancel() }
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(FOREGROUND_ID)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    override fun onDestroy() {
        stopRingtone()
        runCatching { vibrator?.cancel() }
        runCatching { if (wakeLock?.isHeld == true) wakeLock?.release() }
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.ssccomeback.app.ALARM_START"
        const val ACTION_STOP = "com.ssccomeback.app.ALARM_STOP"
        const val ACTION_SNOOZE = "com.ssccomeback.app.ALARM_SNOOZE"
        const val FOREGROUND_ID = 44000
    }
}
