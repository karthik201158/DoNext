package com.kartheek.donext.notification

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.kartheek.donext.MainActivity
import com.kartheek.donext.domain.MyDayTaskFilter
import com.kartheek.donext.repository.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class OverdueTaskNotificationReceiver : BroadcastReceiver(), KoinComponent {

    private val taskRepository: TaskRepository by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                checkAndSendOverdueNotification(context)
            } catch (_: Exception) {
                // Suppress exception
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun checkAndSendOverdueNotification(context: Context) {
        val todayIso = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val tasks = taskRepository.getAllTasks().first()
        val overdueTasks = tasks.filter { task ->
            !task.isCompleted &&
                !MyDayTaskFilter.calculateOverdueText(task, todayIso).isNullOrEmpty()
        }

        if (overdueTasks.isNotEmpty()) {
            sendNotification(context, overdueTasks.size)
        }
    }

    private fun sendNotification(context: Context, overdueCount: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = OverdueTaskNotificationScheduler.CHANNEL_ID

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Overdue Task Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders for overdue tasks in DoNext"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "Overdue Tasks Reminder"
        val contentText = if (overdueCount == 1) {
            "You have 1 overdue task waiting for completion."
        } else {
            "You have $overdueCount overdue tasks waiting for completion."
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1001, notification)
    }
}
