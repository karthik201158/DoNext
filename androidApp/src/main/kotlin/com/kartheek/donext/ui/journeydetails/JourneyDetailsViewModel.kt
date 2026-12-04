package com.kartheek.donext.ui.journeydetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Task
import com.kartheek.donext.repository.JourneyRepository
import com.kartheek.donext.repository.TaskRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JourneyDetailsState(
    val journey: Journey? = null,
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val showDeleteConfirmation: Boolean = false
) {
    val totalTasks: Int get() = tasks.size
    val completedTasks: Int get() = tasks.count { it.isCompleted }
    val pendingTasks: Int get() = totalTasks - completedTasks
    val isOtherTasks: Boolean get() = journey?.id == Journey.OTHER_TASKS_ID
}

sealed interface JourneyDetailsIntent {
    data class ToggleTaskCompletion(val task: Task) : JourneyDetailsIntent
    data object DeleteJourneyClicked : JourneyDetailsIntent
    data object ConfirmDeleteJourney : JourneyDetailsIntent
    data object CancelDeleteJourney : JourneyDetailsIntent
}

sealed interface JourneyDetailsEffect {
    data object NavigateBack : JourneyDetailsEffect
}

class JourneyDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val journeyRepository: JourneyRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val journeyId: String = checkNotNull(savedStateHandle["journeyId"])

    private val _isLoading = MutableStateFlow(true)
    private val _error = MutableStateFlow<String?>(null)
    private val _showDeleteConfirmation = MutableStateFlow(false)

    private val _effect = Channel<JourneyDetailsEffect>(Channel.BUFFERED)
    val effect: Flow<JourneyDetailsEffect> = _effect.receiveAsFlow()

    val uiState: StateFlow<JourneyDetailsState> = combine(
        journeyRepository.getJourneyById(journeyId),
        taskRepository.getTasksByJourneyId(journeyId),
        _isLoading,
        _error,
        _showDeleteConfirmation
    ) { journey, tasks, isLoading, error, showDeleteConfirmation ->
        JourneyDetailsState(
            journey = journey,
            tasks = tasks,
            isLoading = isLoading && journey == null,
            error = error,
            showDeleteConfirmation = showDeleteConfirmation
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JourneyDetailsState(isLoading = true)
    )

    fun handleIntent(intent: JourneyDetailsIntent) {
        when (intent) {
            is JourneyDetailsIntent.ToggleTaskCompletion -> toggleTaskCompletion(intent.task)
            is JourneyDetailsIntent.DeleteJourneyClicked -> showDeleteConfirmation()
            is JourneyDetailsIntent.ConfirmDeleteJourney -> confirmDeleteJourney()
            is JourneyDetailsIntent.CancelDeleteJourney -> hideDeleteConfirmation()
        }
    }

    private fun showDeleteConfirmation() {
        if (journeyId == Journey.OTHER_TASKS_ID) return
        _showDeleteConfirmation.value = true
    }

    private fun hideDeleteConfirmation() {
        _showDeleteConfirmation.value = false
    }

    private fun confirmDeleteJourney() {
        if (journeyId == Journey.OTHER_TASKS_ID) return
        _showDeleteConfirmation.value = false
        viewModelScope.launch {
            try {
                journeyRepository.deleteJourney(journeyId)
                _effect.send(JourneyDetailsEffect.NavigateBack)
            } catch (e: Exception) {
                _error.update { e.message ?: "Failed to delete Journey. Please try again." }
            }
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
