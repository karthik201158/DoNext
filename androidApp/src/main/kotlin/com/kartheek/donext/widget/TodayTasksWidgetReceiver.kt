package com.kartheek.donext.widget

import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TodayTasksWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = TodayTasksWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    TodayTasksWidget().updateAll(context)
                } catch (_: Exception) {
                    // Suppress widget update errors on system broadcast
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        fun updateWidgets(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    TodayTasksWidget().updateAll(context)
                } catch (_: Exception) {
                    // Suppress widget update errors
                }
            }
        }
    }
}
