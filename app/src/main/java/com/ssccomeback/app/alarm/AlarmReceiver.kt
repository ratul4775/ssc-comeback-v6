package com.ssccomeback.app.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.ssccomeback.app.MainActivity
import com.ssccomeback.app.storage.OfflineStore

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "SSC Comeback Alarm"
        val body = intent.getStringExtra("body") ?: "আগের পড়াটি একবার দ্রুত revise দাও।"
        val channelId = intent.getStringExtra("channelId") ?: NotificationHelper.CHANNEL_STUDY
        val notifId = intent.getIntExtra("notifId", (System.currentTimeMillis() and 0x7FFFFFFF).toInt())
        val alarmType = intent.getStringExtra("alarmType") ?: NotificationHelper.TYPE_REVISION
        val itemId = intent.getStringExtra("itemId") ?: ""
        val vibrate = intent.getBooleanExtra("vibrate", true)

        NotificationHelper.createChannels(context)

        // Real Study & Routine Alarms start AlarmRingingService so sound + vibration + full-screen
        // wake reliably even when the app is in background or the screen is locked/off.
        val shouldRingContinuously = (channelId == NotificationHelper.CHANNEL_STUDY_ALARM)
        if (shouldRingContinuously) {
            val svc = Intent(context, AlarmRingingService::class.java).apply {
                action = AlarmRingingService.ACTION_START
                putExtra("title", title)
                putExtra("body", body)
                putExtra("vibrate", vibrate)
            }
            runCatching {
                ContextCompat.startForegroundService(context, svc)
            }.onFailure {
                // Fallback high-priority notification if OEM restricts foreground start
                postFallbackNotification(context, notifId, channelId, title, body, vibrate)
            }
        } else {
            postFallbackNotification(context, notifId, channelId, title, body, vibrate)
        }

        // Auto-reschedule repeating study alarms & routine block alarms
        if (itemId.isNotBlank()) {
            val store = OfflineStore(context)
            when (alarmType) {
                NotificationHelper.TYPE_STUDY_ALARM -> {
                    val alarms = store.loadStudyAlarms()
                    val match = alarms.find { it.id == itemId }
                    if (match != null) {
                        if (match.repeatDays.isNotEmpty()) {
                            NotificationHelper.scheduleStudyAlarm(context, match)
                        } else {
                            store.saveStudyAlarms(alarms.map { if (it.id == itemId) it.copy(enabled = false) else it })
                        }
                    }
                }
                NotificationHelper.TYPE_ROUTINE -> {
                    val block = store.loadRoutineBlocks().find { it.id == itemId }
                    if (block != null && block.alarmEnabled) {
                        NotificationHelper.scheduleRoutineBlockAlarm(context, block)
                    }
                }
            }
        }
    }

    private fun postFallbackNotification(
        context: Context,
        notifId: Int,
        channelId: String,
        title: String,
        body: String,
        vibrate: Boolean
    ) {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setSound(soundUri)
            .setAutoCancel(true)
            .setContentIntent(pi)
        if (vibrate) builder.setVibrate(longArrayOf(0, 350, 180, 350, 180, 500))
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notifId, builder.build())
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val store = OfflineStore(context)
            val s = store.loadSettings()
            NotificationHelper.createChannels(context)
            NotificationHelper.scheduleDailyAlarms(context, s)
            NotificationHelper.scheduleAllStudyAlarms(context, store.loadStudyAlarms())
            NotificationHelper.scheduleAllRoutineAlarms(context, store.loadRoutineBlocks())
            val now = System.currentTimeMillis()
            store.loadRevisions()
                .filter { !it.completed && it.dueAtMs > now }
                .forEach { NotificationHelper.scheduleRevisionAlarm(context, it) }
        }
    }
}
