package com.kartheek.donext.ui.journeydetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Task
import com.kartheek.donext.repository.JourneyRepository
import com.kartheek.donext.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JourneyDetailsState(
    val journey: Journey? = null,
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
) {
    val totalTasks: Int get() = tasks.size
    val completedTasks: Int get() = tasks.count { it.isCompleted }
    val pendingTasks: Int get() = totalTasks - completedTasks
}

sealed interface JourneyDetailsIntent {
    data class ToggleTaskCompletion(val task: Task) : JourneyDetailsIntent
}

class JourneyDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val journeyRepository: JourneyRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val journeyId: String = checkNotNull(savedStateHandle["journeyId"])

    private val _isLoading = MutableStateFlow(true)
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<JourneyDetailsState> = combine(
        journeyRepository.getJourneyById(journeyId),
        taskRepository.getTasksByJourneyId(journeyId),
        _isLoading,
        _error
    ) { journey, tasks, isLoading, error ->
        JourneyDetailsState(
            journey = journey,
            tasks = tasks,
            isLoading = isLoading && journey == null,
            error = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JourneyDetailsState(isLoading = true)
    )

    fun handleIntent(intent: JourneyDetailsIntent) {
        when (intent) {
            is JourneyDetailsIntent.ToggleTaskCompletion -> toggleTaskCompletion(intent.task)
        }
    }

    private fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            try {
                taskRepository.updateTask(
                    task.copy(
                        isCompleted = !task.isCompleted,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                _error.update { e.message ?: "Failed to update task" }
            }
        }
    }
}
