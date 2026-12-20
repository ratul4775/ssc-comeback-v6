package com.ssccomeback.app.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.ssccomeback.app.MainActivity
import com.ssccomeback.app.model.AppSettings
import com.ssccomeback.app.model.RevisionTask
import com.ssccomeback.app.model.RoutineBlock
import com.ssccomeback.app.model.StudyAlarm
import com.ssccomeback.app.model.StudyNote
import java.util.Calendar

object NotificationHelper {
    const val CHANNEL_STUDY = "ssc_study_reminders"
    const val CHANNEL_ALARM = "ssc_daily_alarms"
    const val CHANNEL_STUDY_ALARM = "ssc_study_alarms_ring_v2"

    const val TYPE_REVISION = "revision"
    const val TYPE_ROUTINE = "routine_block"
    const val TYPE_STUDY_ALARM = "study_alarm"

    val INTERVAL_STEPS: List<Pair<String, Long>> = listOf(
        "15m" to 15 * 60_000L,
        "1d" to 1L * 86_400_000L,
        "3d" to 3L * 86_400_000L,
        "7d" to 7L * 86_400_000L,
        "14d" to 14L * 86_400_000L,
        "30d" to 30L * 86_400_000L
    )

    fun nextAdaptiveInterval(currentLabel: String, rating: String): Pair<String, Long> {
        val idx = INTERVAL_STEPS.indexOfFirst { it.first == currentLabel }.coerceAtLeast(0)
        val targetIdx = when (rating) {
            "forgot" -> 1
            "hard" -> if (idx <= 1) 1 else idx - 1
            "good" -> (idx + 1).coerceAtMost(INTERVAL_STEPS.lastIndex)
            "easy" -> (idx + 2).coerceAtMost(INTERVAL_STEPS.lastIndex)
            else -> idx
        }
        return INTERVAL_STEPS[targetIdx]
    }

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_STUDY, "Revision Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "15 min quick revision & adaptive 1-3-7-14-30 day spaced repetition alerts"
                    enableVibration(true)
                }
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ALARM, "Daily Alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Daily study & fitness reminders"
                    enableVibration(true)
                }
            )
            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_STUDY_ALARM, "Ringing Study Alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Full-screen ringing study & routine alarms"
                    enableVibration(true)
                    setSound(alarmSound, attrs)
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                    setBypassDnd(true)
                }
            )
        }
    }

    fun openBatteryOptimizationSettings(context: Context) {
        runCatching {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            }
        }
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            }
        }
    }

    fun todayIsoDay(): Int {
        return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    private fun nextTriggerMs(hour: Int, minute: Int, daysMask: Set<Int>): Long {
        val now = System.currentTimeMillis()
        if (daysMask.isEmpty()) {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
            }
            return cal.timeInMillis
        }
        val cal = Calendar.getInstance()
        for (offset in 0..7) {
            val candidate = (cal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, offset)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val iso = when (candidate.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                Calendar.SUNDAY -> 7
                else -> 1
            }
            if (iso in daysMask && candidate.timeInMillis > now + 1000L) {
                return candidate.timeInMillis
            }
        }
        return now + 86_400_000L
    }

    /**
     * Uses AlarmManager.setAlarmClock for real ringing alarms so Android wakes
     * Doze mode and ignores background throttling on Xiaomi/Realme/Samsung/Vivo.
     */
    private fun scheduleAlarmClockOrFallback(
        context: Context,
        triggerAtMs: Long,
        requestCode: Int,
        title: String,
        body: String,
        channelId: String,
        type: String = TYPE_REVISION,
        itemId: String = "",
        vibrate: Boolean = true
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("title", title)
            putExtra("body", body)
            putExtra("channelId", channelId)
            putExtra("notifId", requestCode)
            putExtra("alarmType", type)
            putExtra("itemId", itemId)
            putExtra("vibrate", vibrate)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = Intent(context, MainActivity::class.java)
        val showPi = PendingIntent.getActivity(
            context,
            requestCode + 1000,
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        runCatching {
            if (channelId == CHANNEL_STUDY_ALARM) {
                val info = AlarmManager.AlarmClockInfo(triggerAtMs, showPi)
                am.setAlarmClock(info, pi)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            }
        }.onFailure {
            runCatching { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi) }
                .onFailure { am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi) }
        }
    }

    private fun cancelRequest(context: Context, requestCode: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pi)
    }

    fun formatTime(hour: Int, minute: Int): String =
        "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

    fun formatDuration(totalSeconds: Long): String {
        val s = totalSeconds.coerceAtLeast(0L)
        val hrs = s / 3600L
        val mins = (s % 3600L) / 60L
        val secs = s % 60L
        return if (hrs > 0) {
            "${hrs.toString().padStart(2, '0')}:${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
        } else {
            "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
        }
    }

    fun formatShortDuration(totalSeconds: Long): String {
        val mins = (totalSeconds / 60L).coerceAtLeast(0L)
        val hrs = mins / 60L
        val remMins = mins % 60L
        return when {
            hrs > 0 -> "${hrs}h ${remMins}m"
            mins > 0 -> "${mins}m"
            else -> "${totalSeconds.coerceAtLeast(0L)}s"
        }
    }

    fun scheduleStudyAlarm(context: Context, alarm: StudyAlarm) {
        val reqCode = ("study_alarm_" + alarm.id).hashCode()
        if (!alarm.enabled) {
            cancelRequest(context, reqCode)
            return
        }
        val trigger = nextTriggerMs(alarm.hour, alarm.minute, alarm.repeatDays)
        scheduleAlarmClockOrFallback(
            context = context,
            triggerAtMs = trigger,
            requestCode = reqCode,
            title = "Study Alarm • ${formatTime(alarm.hour, alarm.minute)}",
            body = "${alarm.label} (${alarm.focusMinutes} min focus session শুরু করো!)",
            channelId = CHANNEL_STUDY_ALARM,
            type = TYPE_STUDY_ALARM,
            itemId = alarm.id,
            vibrate = alarm.vibrate
        )
    }

    fun cancelStudyAlarm(context: Context, alarmId: String) {
        cancelRequest(context, ("study_alarm_" + alarmId).hashCode())
    }

    fun scheduleAllStudyAlarms(context: Context, alarms: List<StudyAlarm>) {
        alarms.forEach { scheduleStudyAlarm(context, it) }
    }

    fun scheduleRoutineBlockAlarm(context: Context, block: RoutineBlock) {
        val reqCode = ("routine_" + block.id).hashCode()
        if (!block.alarmEnabled) {
            cancelRequest(context, reqCode)
            return
        }
        val trigger = nextTriggerMs(block.startHour, block.startMinute, block.daysMask)
        val range = "${formatTime(block.startHour, block.startMinute)} - ${formatTime(block.endHour, block.endMinute)}"
        scheduleAlarmClockOrFallback(
            context = context,
            triggerAtMs = trigger,
            requestCode = reqCode,
            title = "Routine • ${block.subjectTag} ($range)",
            body = "${block.title} — এখন পড়তে বসে যাও!",
            channelId = CHANNEL_STUDY_ALARM,
            type = TYPE_ROUTINE,
            itemId = block.id,
            vibrate = true
        )
    }

    fun cancelRoutineBlockAlarm(context: Context, blockId: String) {
        cancelRequest(context, ("routine_" + blockId).hashCode())
    }

    fun scheduleAllRoutineAlarms(context: Context, blocks: List<RoutineBlock>) {
        blocks.forEach { scheduleRoutineBlockAlarm(context, it) }
    }

    fun scheduleTestAlarm5s(context: Context) {
        scheduleAlarmClockOrFallback(
            context = context,
            triggerAtMs = System.currentTimeMillis() + 5_000L,
            requestCode = 99991,
            title = "SSC Comeback • Test Study Alarm",
            body = "5 sec test complete! Background ringing alarm ও vibration কাজ করছে।",
            channelId = CHANNEL_STUDY_ALARM,
            type = TYPE_REVISION,
            vibrate = true
        )
    }

    fun scheduleRevisionAlarm(context: Context, task: RevisionTask) {
        val label = when (task.intervalLabel) {
            "15m" -> "15 min Quick Revision"
            "1d" -> "Day 1 Revision"
            "3d" -> "Day 3 Revision"
            "7d" -> "Day 7 Revision"
            "14d" -> "Day 14 Revision"
            "30d" -> "Day 30 Revision"
            else -> "Revision Reminder"
        }
        scheduleAlarmClockOrFallback(
            context = context,
            triggerAtMs = task.dueAtMs,
            requestCode = task.id.hashCode(),
            title = "$label • ${task.subjectName}",
            body = "${task.chapterTitle} (${task.partLabel}) — নোট না দেখে আগে নিজে মনে করার চেষ্টা করো (Active Recall)!",
            channelId = CHANNEL_STUDY
        )
    }

    fun scheduleSpacedRepetitionForNote(
        context: Context,
        note: StudyNote,
        quickMinutes: Int
    ): List<RevisionTask> {
        val now = System.currentTimeMillis()
        val intervals = listOf(
            "15m" to quickMinutes * 60_000L,
            "1d" to 1L * 86_400_000L,
            "3d" to 3L * 86_400_000L,
            "7d" to 7L * 86_400_000L,
            "14d" to 14L * 86_400_000L,
            "30d" to 30L * 86_400_000L
        )
        return intervals.map { (label, delayMs) ->
            val task = RevisionTask(
                id = "rev_${note.id}_$label",
                noteId = note.id,
                subjectName = note.subjectName,
                chapterTitle = note.chapterTitle,
                partLabel = note.partLabel,
                intervalLabel = label,
                dueAtMs = now + delayMs,
                completed = false,
                imagePath = note.imagePath ?: note.imagePaths.firstOrNull(),
                imagePaths = if (note.imagePaths.isNotEmpty()) note.imagePaths else listOfNotNull(note.imagePath),
                blurtingSummary = note.blurtingSummary,
                missedPoints = note.missedPoints
            )
            scheduleRevisionAlarm(context, task)
            task
        }
    }

    fun scheduleQuickReminder(context: Context, subjectName: String, chapterTitle: String, minutes: Int) {
        scheduleAlarmClockOrFallback(
            context = context,
            triggerAtMs = System.currentTimeMillis() + minutes * 60_000L,
            requestCode = (subjectName + chapterTitle + minutes).hashCode(),
            title = "$minutes min Quick Revision",
            body = "$subjectName — \"$chapterTitle\" এর নোটের ছবিটা একবার দেখে নাও!",
            channelId = CHANNEL_STUDY
        )
    }

    fun scheduleDailyAlarms(context: Context, settings: AppSettings) {
        fun setDaily(reqCode: Int, enabled: Boolean, hour: Int, min: Int, title: String, body: String) {
            if (!enabled) {
                cancelRequest(context, reqCode)
                return
            }
            val trigger = nextTriggerMs(hour, min, setOf(1, 2, 3, 4, 5, 6, 7))
            scheduleAlarmClockOrFallback(
                context = context,
                triggerAtMs = trigger,
                requestCode = reqCode,
                title = title,
                body = body,
                channelId = CHANNEL_STUDY_ALARM,
                type = TYPE_REVISION,
                vibrate = true
            )
        }
        setDaily(
            9101,
            settings.dailyStudyAlarmEnabled,
            settings.dailyStudyAlarmHour,
            settings.dailyStudyAlarmMinute,
            "SSC Comeback • Study Time",
            "আজকের target শুরু করো — মাত্র 5 min Kaizen দিয়ে বসে যাও।"
        )
        setDaily(
            9102,
            settings.dailyWorkoutAlarmEnabled,
            settings.dailyWorkoutAlarmHour,
            settings.dailyWorkoutAlarmMinute,
            "SSC Comeback • Fitness & Jawline",
            "15 min Home Workout, Yoga ও Jawline ব্যায়াম করে fresh হয়ে নাও।"
        )
    }
}
