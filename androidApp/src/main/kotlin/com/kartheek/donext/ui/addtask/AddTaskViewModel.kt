package com.kartheek.donext.ui.addtask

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
import java.util.UUID

// MVI State
data class AddTaskState(
    val title: String = "",
    val description: String = "",
    val selectedJourneyId: String = Journey.OTHER_TASKS_ID,
    val availableJourneys: List<Journey> = listOf(Journey.OTHER_TASKS),
    val scheduledDate: String? = null,
    val scheduledTime: String? = null,
    val isIncludedInToday: Boolean = true,
    val titleError: String? = null,
    val priority: Priority? = null,
    val repeatFrequency: RepeatFrequency = RepeatFrequency.NONE,
    val clarity: TaskClarity = TaskClarity.CLEAR,
    val isSaving: Boolean = false,
    val showDiscardDialog: Boolean = false,
    val userHasEditedDateManually: Boolean = false
)

// MVI User Intent / Actions
sealed interface AddTaskIntent {
    data class TitleChanged(val title: String) : AddTaskIntent
    data class DescriptionChanged(val description: String) : AddTaskIntent
    data class JourneySelected(val journeyId: String) : AddTaskIntent
    data class DateSelected(val date: String?) : AddTaskIntent
    data class TimeSelected(val time: String?) : AddTaskIntent
    data class PrioritySelected(val priority: Priority?) : AddTaskIntent
    data class RepeatFrequencySelected(val repeatFrequency: RepeatFrequency) : AddTaskIntent
    data class ClaritySelected(val clarity: TaskClarity) : AddTaskIntent
    data class TodayPlanToggled(val enabled: Boolean) : AddTaskIntent
    data object SaveTaskClicked : AddTaskIntent
    data object CancelClicked : AddTaskIntent
    data object ConfirmDiscardClicked : AddTaskIntent
    data object DismissDiscardDialogClicked : AddTaskIntent
}

// MVI Side Effects / One-off Events
sealed interface AddTaskEffect {
    data object NavigateBack : AddTaskEffect
}

class AddTaskViewModel(
    savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository,
    private val journeyRepository: JourneyRepository
) : ViewModel() {

    private val preselectedJourneyId = savedStateHandle.get<String>("journeyId")

    private val _state = MutableStateFlow(
        AddTaskState(
            selectedJourneyId = preselectedJourneyId ?: Journey.OTHER_TASKS_ID
        )
    )
    val state: StateFlow<AddTaskState> = _state.asStateFlow()

    private val _effect = Channel<AddTaskEffect>(Channel.BUFFERED)
    val effect: Flow<AddTaskEffect> = _effect.receiveAsFlow()

    init {
        loadJourneys()
        initTodayDate()
    }

    fun onIntent(intent: AddTaskIntent) {
        when (intent) {
            is AddTaskIntent.TitleChanged -> handleTitleChanged(intent.title)
            is AddTaskIntent.DescriptionChanged -> handleDescriptionChanged(intent.description)
            is AddTaskIntent.JourneySelected -> handleJourneySelected(intent.journeyId)
            is AddTaskIntent.DateSelected -> handleDateSelected(intent.date)
            is AddTaskIntent.TimeSelected -> handleTimeSelected(intent.time)
            is AddTaskIntent.PrioritySelected -> handlePrioritySelected(intent.priority)
            is AddTaskIntent.RepeatFrequencySelected -> handleRepeatFrequencySelected(intent.repeatFrequency)
            is AddTaskIntent.ClaritySelected -> handleClaritySelected(intent.clarity)
            is AddTaskIntent.TodayPlanToggled -> handleTodayPlanToggled(intent.enabled)
            is AddTaskIntent.SaveTaskClicked -> handleSaveTask()
            is AddTaskIntent.CancelClicked -> handleCancel()
            is AddTaskIntent.ConfirmDiscardClicked -> handleConfirmDiscard()
            is AddTaskIntent.DismissDiscardDialogClicked -> handleDismissDiscardDialog()
        }
    }



    private fun getTodayDateString(): String {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    private fun initTodayDate() {
        if (_state.value.isIncludedInToday && _state.value.scheduledDate == null) {
            _state.update { it.copy(scheduledDate = getTodayDateString()) }
        }
    }

    private fun loadJourneys() {
        viewModelScope.launch {
            journeyRepository.getAllJourneys().collect { journeys ->
                val allJourneys = if (journeys.none { it.id == Journey.OTHER_TASKS_ID }) {
                    listOf(Journey.OTHER_TASKS) + journeys
                } else {
                    journeys
                }
                _state.update { currentState ->
                    currentState.copy(availableJourneys = allJourneys)
                }
            }
        }
    }

    private fun handleTitleChanged(newTitle: String) {
        _state.update {
            it.copy(
                title = newTitle,
                titleError = if (newTitle.isNotBlank()) null else it.titleError
            )
        }
    }

    private fun handleDescriptionChanged(newDescription: String) {
        _state.update { it.copy(description = newDescription) }
    }

    private fun handleJourneySelected(journeyId: String) {
        _state.update { it.copy(selectedJourneyId = journeyId) }
    }

    private fun handleDateSelected(date: String?) {
        _state.update { currentState ->
            currentState.copy(
                scheduledDate = date,
                isIncludedInToday = if (date != null) true else currentState.isIncludedInToday,
                userHasEditedDateManually = true
            )
        }
    }

    private fun handleTimeSelected(time: String?) {
        _state.update { it.copy(scheduledTime = time) }
    }

    private fun handlePrioritySelected(priority: Priority?) {
        _state.update { it.copy(priority = priority) }
    }

    private fun handleRepeatFrequencySelected(repeatFrequency: RepeatFrequency) {
        _state.update { currentState ->
            val newScheduledDate = if (repeatFrequency != RepeatFrequency.NONE) {
                null
            } else if (currentState.scheduledDate == null && currentState.isIncludedInToday) {
                getTodayDateString()
            } else {
                currentState.scheduledDate
            }
            currentState.copy(
                repeatFrequency = repeatFrequency,
                scheduledDate = newScheduledDate,
                clarity = if (repeatFrequency != RepeatFrequency.NONE) TaskClarity.CLEAR else currentState.clarity
            )
        }
    }

    private fun handleClaritySelected(clarity: TaskClarity) {
        _state.update { it.copy(clarity = clarity) }
    }

    private fun handleTodayPlanToggled(enabled: Boolean) {
        _state.update { currentState ->
            val updatedDate = if (enabled && currentState.scheduledDate == null) {
                getTodayDateString()
            } else {
                currentState.scheduledDate
            }
            currentState.copy(
                isIncludedInToday = enabled,
                scheduledDate = updatedDate
            )
        }
    }

    private fun handleSaveTask() {
        val currentState = _state.value
        val trimmedTitle = currentState.title.trim()

        if (trimmedTitle.isEmpty()) {
            _state.update { it.copy(titleError = "Task title is required") }
            return
        }

        if (currentState.isSaving) return

        _state.update { it.copy(isSaving = true, titleError = null) }

        viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()
                val task = Task(
                    id = UUID.randomUUID().toString(),
                    title = trimmedTitle,
                    description = currentState.description.trim().ifEmpty { null },
                    journeyId = currentState.selectedJourneyId.ifBlank { Journey.OTHER_TASKS_ID },
                    scheduledDate = if (currentState.repeatFrequency != RepeatFrequency.NONE) null else currentState.scheduledDate,
                    scheduledTime = currentState.scheduledTime,
                    isIncludedInToday = currentState.isIncludedInToday,
                    isCompleted = false,
                    createdAt = now,
                    updatedAt = now,
                    priority = currentState.priority,
                    repeatFrequency = currentState.repeatFrequency,
                    clarity = currentState.clarity
                )
                taskRepository.insertTask(task)
                _state.update { it.copy(isSaving = false) }
                _effect.send(AddTaskEffect.NavigateBack)
            } catch (e: Exception) {
                _state.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun handleCancel() {
        val currentState = _state.value
        val hasChanges = currentState.title.isNotBlank() ||
                currentState.description.isNotBlank() ||
                currentState.userHasEditedDateManually ||
                currentState.scheduledTime != null ||
                currentState.priority != null ||
                currentState.clarity != TaskClarity.CLEAR

        if (hasChanges) {
            _state.update { it.copy(showDiscardDialog = true) }
        } else {
            viewModelScope.launch {
                _effect.send(AddTaskEffect.NavigateBack)
            }
        }
    }

    private fun handleConfirmDiscard() {
        _state.update { it.copy(showDiscardDialog = false) }
        viewModelScope.launch {
            _effect.send(AddTaskEffect.NavigateBack)
        }
    }

    private fun handleDismissDiscardDialog() {
        _state.update { it.copy(showDiscardDialog = false) }
    }
}
