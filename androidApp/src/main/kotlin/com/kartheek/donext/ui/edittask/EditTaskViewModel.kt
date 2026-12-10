package com.kartheek.donext.ui.edittask

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Priority
import com.kartheek.donext.model.RepeatFrequency
import com.kartheek.donext.model.Task
import com.kartheek.donext.model.TaskClarity
import com.kartheek.donext.repository.JourneyRepository
import com.kartheek.donext.repository.TaskRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class EditTaskState(
    val title: String = "",
    val description: String = "",
    val selectedJourneyId: String = Journey.OTHER_TASKS_ID,
    val availableJourneys: List<Journey> = listOf(Journey.OTHER_TASKS),
    val scheduledDate: String? = null,
    val scheduledTime: String? = null,
    val isIncludedInToday: Boolean = false,
    val titleError: String? = null,
    val priority: Priority? = null,
    val repeatFrequency: RepeatFrequency = RepeatFrequency.NONE,
    val clarity: TaskClarity = TaskClarity.CLEAR,
    val isSaving: Boolean = false,
    val showDiscardDialog: Boolean = false,
    val userHasEditedDateManually: Boolean = false,
    val isLoading: Boolean = true,
    val originalTask: Task? = null,
    val hasChanges: Boolean = false
)

sealed interface EditTaskIntent {
    data class TitleChanged(val title: String) : EditTaskIntent
    data class DescriptionChanged(val description: String) : EditTaskIntent
    data class JourneySelected(val journeyId: String) : EditTaskIntent
    data class DateSelected(val date: String?) : EditTaskIntent
    data class TimeSelected(val time: String?) : EditTaskIntent
    data class PrioritySelected(val priority: Priority?) : EditTaskIntent
    data class RepeatFrequencySelected(val repeatFrequency: RepeatFrequency) : EditTaskIntent
    data class ClaritySelected(val clarity: TaskClarity) : EditTaskIntent
    data class TodayPlanToggled(val enabled: Boolean) : EditTaskIntent
    data object SaveTaskClicked : EditTaskIntent
    data object CancelClicked : EditTaskIntent
    data object ConfirmDiscardClicked : EditTaskIntent
    data object DismissDiscardDialogClicked : EditTaskIntent
}

sealed interface EditTaskEffect {
    data object NavigateBack : EditTaskEffect
    data class ShowError(val message: String) : EditTaskEffect
}

class EditTaskViewModel(
    savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository,
    private val journeyRepository: JourneyRepository
) : ViewModel() {

    private val taskId: String = checkNotNull(savedStateHandle["taskId"])

    private val _state = MutableStateFlow(EditTaskState())
    val state: StateFlow<EditTaskState> = _state.asStateFlow()

    private val _effect = Channel<EditTaskEffect>(Channel.BUFFERED)
    val effect: Flow<EditTaskEffect> = _effect.receiveAsFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            launch {
                journeyRepository.getAllJourneys().collect { journeys ->
                    val allJourneys = if (journeys.none { it.id == Journey.OTHER_TASKS_ID }) {
                        listOf(Journey.OTHER_TASKS) + journeys
                    } else {
                        journeys
                    }
                    _state.update { it.copy(availableJourneys = allJourneys) }
                }
            }
            val task = taskRepository.getTaskById(taskId)
            if (task != null) {
                _state.update {
                    val isToday = isTodayDate(task.scheduledDate)
                    val isIncludedInToday = if (task.scheduledDate == null) {
                        false
                    } else if (isToday) {
                        task.isIncludedInToday
                    } else {
                        false
                    }
                    it.copy(
                        title = task.title,
                        description = task.description ?: "",
                        selectedJourneyId = task.journeyId,
                        scheduledDate = task.scheduledDate,
                        scheduledTime = task.scheduledTime,
                        isIncludedInToday = isIncludedInToday,
                        priority = task.priority,
                        repeatFrequency = task.repeatFrequency ?: RepeatFrequency.NONE,
                        clarity = task.clarity,
                        isLoading = false,
                        originalTask = task
                    )
                }
            } else {
                _effect.send(EditTaskEffect.NavigateBack)
            }
        }
    }

    fun onIntent(intent: EditTaskIntent) {
        when (intent) {
            is EditTaskIntent.TitleChanged -> handleTitleChanged(intent.title)
            is EditTaskIntent.DescriptionChanged -> handleDescriptionChanged(intent.description)
            is EditTaskIntent.JourneySelected -> handleJourneySelected(intent.journeyId)
            is EditTaskIntent.DateSelected -> handleDateSelected(intent.date)
            is EditTaskIntent.TimeSelected -> handleTimeSelected(intent.time)
            is EditTaskIntent.PrioritySelected -> handlePrioritySelected(intent.priority)
            is EditTaskIntent.RepeatFrequencySelected -> handleRepeatFrequencySelected(intent.repeatFrequency)
            is EditTaskIntent.ClaritySelected -> handleClaritySelected(intent.clarity)
            is EditTaskIntent.TodayPlanToggled -> handleTodayPlanToggled(intent.enabled)
            is EditTaskIntent.SaveTaskClicked -> handleSaveTask()
            is EditTaskIntent.CancelClicked -> handleCancel()
            is EditTaskIntent.ConfirmDiscardClicked -> handleConfirmDiscard()
            is EditTaskIntent.DismissDiscardDialogClicked -> handleDismissDiscardDialog()
        }
    }

    private fun getTodayDateString(): String {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    private fun handleTitleChanged(newTitle: String) {
        _state.update {
            val newState = it.copy(
                title = newTitle,
                titleError = if (newTitle.isNotBlank()) null else it.titleError
            )
            newState.copy(hasChanges = hasChanges(newState))
        }
    }

    private fun handleDescriptionChanged(newDescription: String) {
        _state.update { 
            val newState = it.copy(description = newDescription)
            newState.copy(hasChanges = hasChanges(newState))
        }
    }

    private fun handleJourneySelected(journeyId: String) {
        _state.update { 
            val newState = it.copy(selectedJourneyId = journeyId)
            newState.copy(hasChanges = hasChanges(newState))
        }
    }

    private fun isTodayDate(dateStr: String?): Boolean {
        if (dateStr == null) return false
        return try {
            val date = LocalDate.parse(dateStr)
            date.isEqual(LocalDate.now())
        } catch (_: Exception) {
            false
        }
    }

    private fun handleDateSelected(date: String?) {
        _state.update { currentState ->
            val isToday = isTodayDate(date)
            val newState = currentState.copy(
                scheduledDate = date,
                isIncludedInToday = isToday,
                userHasEditedDateManually = true
            )
            newState.copy(hasChanges = hasChanges(newState))
        }
    }

    private fun handleTimeSelected(time: String?) {
        _state.update { 
            val newState = it.copy(scheduledTime = time)
            newState.copy(hasChanges = hasChanges(newState))
        }
    }

    private fun handlePrioritySelected(priority: Priority?) {
        _state.update { 
            val newState = it.copy(priority = priority)
            newState.copy(hasChanges = hasChanges(newState))
        }
    }

    private fun handleRepeatFrequencySelected(repeatFrequency: RepeatFrequency) {
        _state.update { 
            val newState = it.copy(
                repeatFrequency = repeatFrequency,
                clarity = if (repeatFrequency != RepeatFrequency.NONE) TaskClarity.CLEAR else it.clarity
            )
            newState.copy(hasChanges = hasChanges(newState))
        }
    }

    private fun handleClaritySelected(clarity: TaskClarity) {
        _state.update {
            val newState = it.copy(clarity = clarity)
            newState.copy(hasChanges = hasChanges(newState))
        }
    }

    private fun handleTodayPlanToggled(enabled: Boolean) {
        _state.update { currentState ->
            if (enabled && currentState.scheduledDate != null && !isTodayDate(currentState.scheduledDate)) {
                return@update currentState
            }
            val updatedDate = if (enabled) {
                getTodayDateString()
            } else {
                null
            }
            val newState = currentState.copy(
                isIncludedInToday = enabled,
                scheduledDate = updatedDate,
                userHasEditedDateManually = true
            )
            newState.copy(hasChanges = hasChanges(newState))
        }
    }

    private fun hasChanges(currentState: EditTaskState): Boolean {
        val original = currentState.originalTask ?: return false
        return currentState.title != original.title ||
                currentState.description.trim().ifEmpty { null } != original.description ||
                currentState.selectedJourneyId != original.journeyId ||
                currentState.scheduledDate != original.scheduledDate ||
                currentState.scheduledTime != original.scheduledTime ||
                currentState.isIncludedInToday != original.isIncludedInToday ||
                currentState.priority != original.priority ||
                currentState.repeatFrequency != original.repeatFrequency ||
                currentState.clarity != original.clarity
    }

    private fun handleSaveTask() {
        val currentState = _state.value
        val trimmedTitle = currentState.title.trim()
        val originalTask = currentState.originalTask ?: return

        if (trimmedTitle.isEmpty()) {
            _state.update { it.copy(titleError = "Task title is required") }
            return
        }
        
        if (!currentState.hasChanges) {
            viewModelScope.launch {
                _effect.send(EditTaskEffect.NavigateBack)
            }
            return
        }

        if (currentState.isSaving) return

        _state.update { it.copy(isSaving = true, titleError = null) }

        viewModelScope.launch {
            try {
                val updatedTask = originalTask.copy(
                    title = trimmedTitle,
                    description = currentState.description.trim().ifEmpty { null },
                    journeyId = currentState.selectedJourneyId.ifBlank { Journey.OTHER_TASKS_ID },
                    scheduledDate = currentState.scheduledDate,
                    scheduledTime = currentState.scheduledTime,
                    isIncludedInToday = currentState.isIncludedInToday,
                    updatedAt = System.currentTimeMillis(),
                    priority = currentState.priority,
                    repeatFrequency = currentState.repeatFrequency,
                    clarity = currentState.clarity
                )
                taskRepository.updateTask(updatedTask)
                _state.update { it.copy(isSaving = false) }
                _effect.send(EditTaskEffect.NavigateBack)
            } catch (e: Exception) {
                _state.update { it.copy(isSaving = false) }
                _effect.send(EditTaskEffect.ShowError("Failed to save changes"))
            }
        }
    }

    private fun handleCancel() {
        val currentState = _state.value
        if (currentState.hasChanges) {
            _state.update { it.copy(showDiscardDialog = true) }
        } else {
            viewModelScope.launch {
                _effect.send(EditTaskEffect.NavigateBack)
            }
        }
    }

    private fun handleConfirmDiscard() {
        _state.update { it.copy(showDiscardDialog = false) }
        viewModelScope.launch {
            _effect.send(EditTaskEffect.NavigateBack)
        }
    }

    private fun handleDismissDiscardDialog() {
        _state.update { it.copy(showDiscardDialog = false) }
    }
}
