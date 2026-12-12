package com.kartheek.donext.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object OverdueTaskNotificationScheduler {
    const val CHANNEL_ID = "overdue_tasks_channel"
    private const val ALARM_REQUEST_CODE = 2002

    fun scheduleNotification(context: Context, timeStr: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, OverdueTaskNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val targetTime = try {
            LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH))
        } catch (_: Exception) {
            LocalTime.of(18, 0)
        }

        var scheduledDateTime = LocalDate.now().atTime(targetTime)
        if (scheduledDateTime.isBefore(LocalDateTime.now())) {
            scheduledDateTime = scheduledDateTime.plusDays(1)
        }

        val triggerMillis = scheduledDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        try {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        } catch (_: Exception) {
            // Suppress security or scheduling exception
        }
    }
}
