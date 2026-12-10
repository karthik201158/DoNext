package com.kartheek.donext.ui.editjourney

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kartheek.donext.model.Journey
import com.kartheek.donext.repository.JourneyRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// MVI State
data class EditJourneyState(
    val name: String = "",
    val description: String = "",
    val deadlineDate: Long? = null,
    val nameError: String? = null,
    val deadlineDateError: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val showDiscardDialog: Boolean = false,
    val isLoading: Boolean = true,
    val originalJourney: Journey? = null,
    val hasChanges: Boolean = false
)

// MVI User Intent / Actions
sealed interface EditJourneyIntent {
    data class JourneyNameChanged(val name: String) : EditJourneyIntent
    data class DescriptionChanged(val description: String) : EditJourneyIntent
    data class DeadlineDateChanged(val deadlineDate: Long?) : EditJourneyIntent
    data object SaveJourneyClicked : EditJourneyIntent
    data object CancelClicked : EditJourneyIntent
    data object ConfirmDiscardClicked : EditJourneyIntent
    data object DismissDiscardDialogClicked : EditJourneyIntent
    data object DismissErrorClicked : EditJourneyIntent
}

// MVI Side Effects / One-off Events
sealed interface EditJourneyEffect {
    data object NavigateBack : EditJourneyEffect
    data class ShowError(val message: String) : EditJourneyEffect
}

class EditJourneyViewModel(
    savedStateHandle: SavedStateHandle,
    private val journeyRepository: JourneyRepository
) : ViewModel() {

    private val journeyId: String = checkNotNull(savedStateHandle["journeyId"])

    private val _state = MutableStateFlow(EditJourneyState())
    val state: StateFlow<EditJourneyState> = _state.asStateFlow()

    private val _effect = Channel<EditJourneyEffect>(Channel.BUFFERED)
    val effect: Flow<EditJourneyEffect> = _effect.receiveAsFlow()

    init {
        loadJourney()
    }

    private fun loadJourney() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val journey = journeyRepository.getJourneyById(journeyId).first()
                if (journey != null && journey.id != Journey.OTHER_TASKS_ID) {
                    _state.update {
                        it.copy(
                            name = journey.name,
                            description = journey.description ?: "",
                            deadlineDate = journey.deadlineDate,
                            originalJourney = journey,
                            isLoading = false,
                            hasChanges = false
                        )
                    }
                } else {
                    _effect.send(EditJourneyEffect.NavigateBack)
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to load journey."
                    )
                }
            }
        }
    }

    fun onIntent(intent: EditJourneyIntent) {
        when (intent) {
            is EditJourneyIntent.JourneyNameChanged -> handleNameChanged(intent.name)
            is EditJourneyIntent.DescriptionChanged -> handleDescriptionChanged(intent.description)
            is EditJourneyIntent.DeadlineDateChanged -> handleDeadlineDateChanged(intent.deadlineDate)
            is EditJourneyIntent.SaveJourneyClicked -> handleSaveJourney()
            is EditJourneyIntent.CancelClicked -> handleCancel()
            is EditJourneyIntent.ConfirmDiscardClicked -> handleConfirmDiscard()
            is EditJourneyIntent.DismissDiscardDialogClicked -> handleDismissDiscardDialog()
            is EditJourneyIntent.DismissErrorClicked -> handleDismissError()
        }
    }

    private fun handleNameChanged(newName: String) {
        _state.update { currentState ->
            val newState = currentState.copy(
                name = newName,
                nameError = if (newName.isNotBlank()) null else currentState.nameError
            )
            newState.copy(hasChanges = hasChanges(newState))
        }
    }

    private fun handleDescriptionChanged(newDescription: String) {
        _state.update { currentState ->
            val newState = currentState.copy(description = newDescription)
            newState.copy(hasChanges = hasChanges(newState))
        }
    }

    private fun handleDeadlineDateChanged(deadlineDate: Long?) {
        _state.update { currentState ->
            val newState = currentState.copy(
                deadlineDate = deadlineDate,
                deadlineDateError = if (deadlineDate != null) null else currentState.deadlineDateError
            )
            newState.copy(hasChanges = hasChanges(newState))
        }
    }

    private fun hasChanges(currentState: EditJourneyState): Boolean {
        val original = currentState.originalJourney ?: return false
        return currentState.name.trim() != original.name ||
                currentState.description.trim().ifEmpty { null } != original.description ||
                currentState.deadlineDate != original.deadlineDate
    }

    private fun handleSaveJourney() {
        val currentState = _state.value
        val trimmedName = currentState.name.trim()
        val originalJourney = currentState.originalJourney ?: return

        var hasError = false
        if (trimmedName.isEmpty()) {
            _state.update { it.copy(nameError = "Journey name is required") }
            hasError = true
        }
        if (currentState.deadlineDate == null) {
            _state.update { it.copy(deadlineDateError = "Deadline date is required") }
            hasError = true
        }

        if (hasError) return

        if (!currentState.hasChanges) {
            viewModelScope.launch {
                _effect.send(EditJourneyEffect.NavigateBack)
            }
            return
        }

        if (currentState.isSaving) return

        _state.update { it.copy(isSaving = true, nameError = null, deadlineDateError = null, errorMessage = null) }

        viewModelScope.launch {
            try {
                val updatedJourney = originalJourney.copy(
                    name = trimmedName,
                    description = currentState.description.trim().ifEmpty { null },
                    deadlineDate = currentState.deadlineDate
                )
                journeyRepository.updateJourney(updatedJourney)
                _state.update { it.copy(isSaving = false) }
                _effect.send(EditJourneyEffect.NavigateBack)
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = e.message ?: "Failed to save Journey. Please try again."
                    )
                }
            }
        }
    }

    private fun handleCancel() {
        val currentState = _state.value
        if (currentState.hasChanges) {
            _state.update { it.copy(showDiscardDialog = true) }
        } else {
            viewModelScope.launch {
                _effect.send(EditJourneyEffect.NavigateBack)
            }
        }
    }

    private fun handleConfirmDiscard() {
        _state.update { it.copy(showDiscardDialog = false) }
        viewModelScope.launch {
            _effect.send(EditJourneyEffect.NavigateBack)
        }
    }

    private fun handleDismissDiscardDialog() {
        _state.update { it.copy(showDiscardDialog = false) }
    }

    private fun handleDismissError() {
        _state.update { it.copy(errorMessage = null) }
    }
}
