package com.kartheek.donext.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.ToggleableStateKey
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.kartheek.donext.repository.TaskRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class ToggleTaskActionCallback : ActionCallback, KoinComponent {

    private val taskRepository: TaskRepository by inject()

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[TaskIdKey] ?: return
        
        // 1. Get the EXACT state the checkbox was just toggled to by the user
        val isChecked = parameters[ToggleableStateKey] ?: return

        // --- STEP 1: IMMEDIATELY UPDATE WIDGET UI ---
        // We write the new state directly to the widget's internal preferences so the UI updates instantly
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
            prefs.toMutablePreferences().apply {
                this[TodayTasksWidget.getTaskCheckedKey(taskId)] = isChecked
            }
        }
        TodayTasksWidget().update(context, glanceId)

        // --- STEP 2: UPDATE THE DATABASE ---
        mutex.withLock {
            val task = taskRepository.getTaskById(taskId) ?: return@withLock
            
            if (task.isCompleted != isChecked) {
                // We update the DB without firing the onTasksChanged callback
                // to prevent it from forcefully overwriting our instant UI update
                taskRepository.updateTaskSilently(
                    task.copy(
                        isCompleted = isChecked,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    companion object {
        val TaskIdKey = ActionParameters.Key<String>("task_id")
        private val mutex = Mutex()
    }
}
