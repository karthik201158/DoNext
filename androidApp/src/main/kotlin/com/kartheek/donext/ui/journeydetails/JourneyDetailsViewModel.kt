package com.kartheek.donext.ui.journeydetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Task
import com.kartheek.donext.repository.JourneyRepository
import com.kartheek.donext.repository.TaskRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class JourneyDetailsState(
    val journey: Journey? = null,
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val showDeleteConfirmation: Boolean = false,
    val taskToDelete: Task? = null
) {
    val totalTasks: Int get() = tasks.size
    val completedTasks: Int get() = tasks.count { it.isCompleted }
    val pendingTasks: Int get() = totalTasks - completedTasks
    val isOtherTasks: Boolean get() = journey?.id == Journey.OTHER_TASKS_ID
}

sealed interface JourneyDetailsIntent {
    data class ToggleTaskCompletion(val task: Task) : JourneyDetailsIntent
    data class MoveToTodayPlan(val task: Task) : JourneyDetailsIntent
    data object DeleteJourneyClicked : JourneyDetailsIntent
    data object ConfirmDeleteJourney : JourneyDetailsIntent
    data object CancelDeleteJourney : JourneyDetailsIntent
    data class DeleteTaskClicked(val task: Task) : JourneyDetailsIntent
    data object ConfirmDeleteTask : JourneyDetailsIntent
    data object CancelDeleteTask : JourneyDetailsIntent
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

    private val _uiState = MutableStateFlow(JourneyDetailsState(isLoading = true))
    val uiState: StateFlow<JourneyDetailsState> = _uiState.asStateFlow()

    private val _effect = Channel<JourneyDetailsEffect>(Channel.BUFFERED)
    val effect: Flow<JourneyDetailsEffect> = _effect.receiveAsFlow()

    private var loadDetailsJob: Job? = null

    init {
        loadDetails()
    }

    private fun loadDetails() {
        loadDetailsJob?.cancel()
        loadDetailsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            combine(
                journeyRepository.getJourneyById(journeyId),
                taskRepository.getTasksByJourneyId(journeyId)
            ) { journey, tasks ->
                journey to tasks
            }
            .catch { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Failed to load details.") }
            }
            .collect { (journey, tasks) ->
                _uiState.update { 
                    it.copy(
                        journey = journey,
                        tasks = tasks,
                        isLoading = false,
                        error = null
                    ) 
                }
            }
        }
    }

    fun handleIntent(intent: JourneyDetailsIntent) {
        when (intent) {
            is JourneyDetailsIntent.ToggleTaskCompletion -> toggleTaskCompletion(intent.task)
            is JourneyDetailsIntent.MoveToTodayPlan -> moveToTodayPlan(intent.task)
            is JourneyDetailsIntent.DeleteJourneyClicked -> showDeleteConfirmation()
            is JourneyDetailsIntent.ConfirmDeleteJourney -> confirmDeleteJourney()
            is JourneyDetailsIntent.CancelDeleteJourney -> hideDeleteConfirmation()
            is JourneyDetailsIntent.DeleteTaskClicked -> _uiState.update { it.copy(taskToDelete = intent.task) }
            is JourneyDetailsIntent.ConfirmDeleteTask -> confirmDeleteTask()
            is JourneyDetailsIntent.CancelDeleteTask -> _uiState.update { it.copy(taskToDelete = null) }
        }
    }

    private fun showDeleteConfirmation() {
        if (journeyId == Journey.OTHER_TASKS_ID) return
        _uiState.update { it.copy(showDeleteConfirmation = true) }
    }

    private fun hideDeleteConfirmation() {
        _uiState.update { it.copy(showDeleteConfirmation = false) }
    }

    private fun confirmDeleteJourney() {
        if (journeyId == Journey.OTHER_TASKS_ID) return
        _uiState.update { it.copy(showDeleteConfirmation = false) }
        viewModelScope.launch {
            try {
                journeyRepository.deleteJourney(journeyId)
                _effect.send(JourneyDetailsEffect.NavigateBack)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to delete Journey. Please try again.") }
            }
        }
    }

    private fun confirmDeleteTask() {
        val task = _uiState.value.taskToDelete ?: return
        _uiState.update { it.copy(taskToDelete = null) }
        viewModelScope.launch {
            try {
                taskRepository.deleteTask(task.id)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to delete Task. Please try again.") }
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
                _uiState.update { it.copy(error = e.message ?: "Failed to update task") }
            }
        }
    }

    private fun moveToTodayPlan(task: Task) {
        if (task.isIncludedInToday) return
        
        viewModelScope.launch {
            try {
                val todayDateString = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                taskRepository.updateTask(
                    task.copy(
                        isIncludedInToday = true,
                        scheduledDate = todayDateString,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to update task") }
            }
        }
    }
}
