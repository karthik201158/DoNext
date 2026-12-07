package com.kartheek.donext.ui.myday

import com.kartheek.donext.model.Task

sealed interface MyDayIntent {
    data object LoadTasks : MyDayIntent
    data class TaskChecked(val task: Task) : MyDayIntent
    data class TaskUnchecked(val task: Task) : MyDayIntent
    data object AddTaskClicked : MyDayIntent
    data object AddJourneyClicked : MyDayIntent
    data class DeleteTaskClicked(val task: Task) : MyDayIntent
    data object ConfirmDeleteTask : MyDayIntent
    data object CancelDeleteTask : MyDayIntent
}
