package com.kartheek.donext.widget

import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition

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
                    // On system time changes, we also want to wipe local state and refresh
                    updateWidgets(context)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        private var updateJob: Job? = null

        fun updateWidgets(context: Context) {
            updateJob?.cancel()
            updateJob = CoroutineScope(Dispatchers.IO).launch {
                delay(600.milliseconds) // Debounce rapid widget updates
                try {
                    // 1. Wipe out any local UI override memory first
                    val manager = GlanceAppWidgetManager(context)
                    val widget = TodayTasksWidget()
                    val glanceIds = manager.getGlanceIds(widget.javaClass)
                    
                    glanceIds.forEach { glanceId ->
                        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                            prefs.toMutablePreferences().apply {
                                // Explicitly clear all keys rather than relying on clear() which can race
                                this.asMap().keys.forEach { key ->
                                    this.remove(key)
                                }
                            }
                        }
                    }

                    // 2. Now force the widget to redraw using fresh DB data
                    widget.updateAll(context)
                } catch (_: Exception) {
                    // Suppress widget update errors
                }
            }
        }
    }
}
