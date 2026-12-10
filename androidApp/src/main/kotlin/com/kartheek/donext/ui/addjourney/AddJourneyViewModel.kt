package com.kartheek.donext.ui.addjourney

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kartheek.donext.model.Journey
import com.kartheek.donext.repository.JourneyRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

// MVI State
data class AddJourneyState(
    val name: String = "",
    val description: String = "",
    val deadlineDate: Long? = null,
    val nameError: String? = null,
    val deadlineDateError: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val showDiscardDialog: Boolean = false
)

// MVI User Intent / Actions
sealed interface AddJourneyIntent {
    data class JourneyNameChanged(val name: String) : AddJourneyIntent
    data class DescriptionChanged(val description: String) : AddJourneyIntent
    data class DeadlineDateChanged(val deadlineDate: Long?) : AddJourneyIntent
    data object SaveJourneyClicked : AddJourneyIntent
    data object CancelClicked : AddJourneyIntent
    data object ConfirmDiscardClicked : AddJourneyIntent
    data object DismissDiscardDialogClicked : AddJourneyIntent
    data object DismissErrorClicked : AddJourneyIntent
}

// MVI Side Effects / One-off Events
sealed interface AddJourneyEffect {
    data object NavigateBack : AddJourneyEffect
}

class AddJourneyViewModel(
    private val journeyRepository: JourneyRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AddJourneyState())
    val state: StateFlow<AddJourneyState> = _state.asStateFlow()

    private val _effect = Channel<AddJourneyEffect>(Channel.BUFFERED)
    val effect: Flow<AddJourneyEffect> = _effect.receiveAsFlow()

    fun onIntent(intent: AddJourneyIntent) {
        when (intent) {
            is AddJourneyIntent.JourneyNameChanged -> handleNameChanged(intent.name)
            is AddJourneyIntent.DescriptionChanged -> handleDescriptionChanged(intent.description)
            is AddJourneyIntent.DeadlineDateChanged -> handleDeadlineDateChanged(intent.deadlineDate)
            is AddJourneyIntent.SaveJourneyClicked -> handleSaveJourney()
            is AddJourneyIntent.CancelClicked -> handleCancel()
            is AddJourneyIntent.ConfirmDiscardClicked -> handleConfirmDiscard()
            is AddJourneyIntent.DismissDiscardDialogClicked -> handleDismissDiscardDialog()
            is AddJourneyIntent.DismissErrorClicked -> handleDismissError()
        }
    }

    private fun handleNameChanged(newName: String) {
        _state.update {
            it.copy(
                name = newName,
                nameError = if (newName.isNotBlank()) null else it.nameError
            )
        }
    }

    private fun handleDescriptionChanged(newDescription: String) {
        _state.update { it.copy(description = newDescription) }
    }

    private fun handleDeadlineDateChanged(deadlineDate: Long?) {
        _state.update {
            it.copy(
                deadlineDate = deadlineDate,
                deadlineDateError = if (deadlineDate != null) null else it.deadlineDateError
            )
        }
    }

    private fun handleSaveJourney() {
        val currentState = _state.value
        val trimmedName = currentState.name.trim()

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

        if (currentState.isSaving) return

        _state.update { it.copy(isSaving = true, nameError = null, deadlineDateError = null, errorMessage = null) }

        viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()
                val journey = Journey(
                    id = UUID.randomUUID().toString(),
                    name = trimmedName,
                    description = currentState.description.trim().ifEmpty { null },
                    createdAt = now,
                    startDate = null,
                    deadlineDate = currentState.deadlineDate
                )
                journeyRepository.insertJourney(journey)
                _state.update { it.copy(isSaving = false) }
                _effect.send(AddJourneyEffect.NavigateBack)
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
        val hasChanges = currentState.name.isNotBlank() || currentState.description.isNotBlank() || currentState.deadlineDate != null

        if (hasChanges) {
            _state.update { it.copy(showDiscardDialog = true) }
        } else {
            viewModelScope.launch {
                _effect.send(AddJourneyEffect.NavigateBack)
            }
        }
    }

    private fun handleConfirmDiscard() {
        _state.update { it.copy(showDiscardDialog = false) }
        viewModelScope.launch {
            _effect.send(AddJourneyEffect.NavigateBack)
        }
    }

    private fun handleDismissDiscardDialog() {
        _state.update { it.copy(showDiscardDialog = false) }
    }

    private fun handleDismissError() {
        _state.update { it.copy(errorMessage = null) }
    }
}
