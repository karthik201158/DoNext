package com.kartheek.donext.ui.journeys

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.RepeatFrequency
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

data class JourneyWithCounts(
    val journey: Journey,
    val totalTasksCount: Int,
    val completedTasksCount: Int
)

data class JourneysState(
    val isLoading: Boolean = true,
    val journeys: List<JourneyWithCounts> = emptyList(),
    val errorMessage: String? = null
)

sealed interface JourneysIntent {
    data object LoadJourneys : JourneysIntent
    data class JourneyClicked(val journeyId: String) : JourneysIntent
    data object AddJourneyClicked : JourneysIntent
    data object RetryClicked : JourneysIntent
}

sealed interface JourneysEffect {
    data class NavigateToJourneyDetails(val journeyId: String) : JourneysEffect
    data object NavigateToAddJourney : JourneysEffect
}

class JourneysViewModel(
    private val journeyRepository: JourneyRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _state = MutableStateFlow(JourneysState())
    val state: StateFlow<JourneysState> = _state.asStateFlow()

    private val _effect = Channel<JourneysEffect>(Channel.BUFFERED)
    val effect: Flow<JourneysEffect> = _effect.receiveAsFlow()

    private var loadJourneysJob: Job? = null

    init {
        viewModelScope.launch {
            try {
                taskRepository.cleanupOldOccurrenceCompletions()
            } catch (e: Exception) {}
        }
        loadJourneys()
    }

    fun onIntent(intent: JourneysIntent) {
        when (intent) {
            is JourneysIntent.LoadJourneys -> loadJourneys()
            is JourneysIntent.RetryClicked -> loadJourneys()
            is JourneysIntent.JourneyClicked -> handleJourneyClicked(intent.journeyId)
            is JourneysIntent.AddJourneyClicked -> handleAddJourneyClicked()
        }
    }

    private fun loadJourneys() {
        loadJourneysJob?.cancel()
        loadJourneysJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            combine(
                journeyRepository.getAllJourneys(),
                taskRepository.getAllTasks()
            ) { journeys, tasks ->
                val allJourneys = journeys + listOfNotNull(
                    if (tasks.any { it.repeatFrequency != RepeatFrequency.NONE }) Journey.REPEATED_TASKS else null
                )
                allJourneys.mapNotNull { journey ->
                    val journeyTasks = if (journey.id == Journey.REPEATED_TASKS_ID) {
                        tasks.filter { it.repeatFrequency != RepeatFrequency.NONE }
                    } else {
                        tasks.filter { it.journeyId == journey.id && it.repeatFrequency == RepeatFrequency.NONE }
                    }
                    val totalTasksCount = journeyTasks.size
                    if (journey.id == Journey.OTHER_TASKS_ID && totalTasksCount == 0) {
                        null
                    } else {
                        var updatedJourney = journey
                        if (journey.startDate == null && journey.id != Journey.OTHER_TASKS_ID && journey.id != Journey.REPEATED_TASKS_ID) {
                            val startedTask = journeyTasks.firstOrNull { it.isIncludedInToday || it.isCompleted }
                            if (startedTask != null) {
                                val computedStartDate = startedTask.updatedAt
                                journeyRepository.updateJourneyStartDate(journey.id, computedStartDate)
                                updatedJourney = journey.copy(startDate = computedStartDate)
                            }
                        }
                        JourneyWithCounts(
                            journey = updatedJourney,
                            totalTasksCount = totalTasksCount,
                            completedTasksCount = journeyTasks.count { it.isCompleted }
                        )
                    }
                }
            }
            .catch { e ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to load journeys. Please try again."
                    )
                }
            }
            .collect { journeysWithCounts ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        journeys = journeysWithCounts
                    )
                }
            }
        }
    }

    private fun handleJourneyClicked(journeyId: String) {
        viewModelScope.launch {
            _effect.send(JourneysEffect.NavigateToJourneyDetails(journeyId))
        }
    }

    private fun handleAddJourneyClicked() {
        viewModelScope.launch {
            _effect.send(JourneysEffect.NavigateToAddJourney)
        }
    }
}
