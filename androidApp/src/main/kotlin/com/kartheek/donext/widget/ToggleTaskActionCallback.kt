package com.kartheek.donext.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.kartheek.donext.repository.TaskRepository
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
        
        // In Glance 1.1.0, relying on ToggleableStateKey can cause glitchy state inversions 
        // with CheckBox. Instead, we pass the *desired* boolean target manually as a custom parameter.
        val desiredCompleted = parameters[DesiredStateKey] ?: return

        try {
            taskRepository.setTaskCompleted(taskId, desiredCompleted)
        } catch (_: Exception) {
            return
        }

        try {
            TodayTasksWidget().updateAll(context)
        } catch (_: Exception) {
            // Suppress widget update errors
        }
    }

    companion object {
        val TaskIdKey = ActionParameters.Key<String>("task_id")
        val DesiredStateKey = ActionParameters.Key<Boolean>("desired_state")
    }
}
