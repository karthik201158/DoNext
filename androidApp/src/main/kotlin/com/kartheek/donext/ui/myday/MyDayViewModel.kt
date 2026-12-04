package com.kartheek.donext.ui.myday

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Task
import com.kartheek.donext.repository.JourneyRepository
import com.kartheek.donext.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class JourneyTasks(
    val journeyName: String,
    val tasks: List<Task>
)

data class MyDayState(
    val journeyTasks: List<JourneyTasks> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val todayDateFormatted: String = ""
)

class MyDayViewModel(
    private val taskRepository: TaskRepository,
    private val journeyRepository: JourneyRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MyDayState(isLoading = true))
    val state: StateFlow<MyDayState> = _state.asStateFlow()

    init {
        updateDateString()
        loadTasks()
    }

    private fun updateDateString() {
        val formattedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d"))
        _state.update { it.copy(todayDateFormatted = formattedDate) }
    }

    private fun loadTasks() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val todayIso = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            
            combine(
                taskRepository.getTasksForToday(),
                journeyRepository.getAllJourneys()
            ) { tasks, journeys ->
                val filteredTasks = tasks.filter { it.isIncludedInToday || (it.scheduledDate == todayIso) }
                
                val journeyMap = journeys.associateBy { it.id }
                
                val grouped = filteredTasks.groupBy { task ->
                    journeyMap[task.journeyId]?.name ?: Journey.OTHER_TASKS_NAME
                }
                
                val result = grouped.map { (journeyName, journeyTasks) ->
                    JourneyTasks(journeyName, journeyTasks)
                }.sortedBy { if (it.journeyName == Journey.OTHER_TASKS_NAME) 1 else 0 }
                
                result
            }
            .catch { e ->
                _state.update { it.copy(isLoading = false, error = e.message ?: "An error occurred") }
            }
            .collect { journeyTasks ->
                _state.update { it.copy(journeyTasks = journeyTasks, isLoading = false, error = null) }
            }
        }
    }

    fun onIntent(intent: MyDayIntent) {
        when (intent) {
            is MyDayIntent.LoadTasks -> loadTasks()
            is MyDayIntent.TaskChecked -> updateTaskCompletion(task = intent.task, isCompleted = true)
            is MyDayIntent.TaskUnchecked -> updateTaskCompletion(task = intent.task, isCompleted = false)
            is MyDayIntent.AddTaskClicked -> {
                // Handled in UI navigation
            }
            is MyDayIntent.AddJourneyClicked -> {
                // Handled in UI navigation
            }
        }
    }

    private fun updateTaskCompletion(task: Task, isCompleted: Boolean) {
        viewModelScope.launch {
            try {
                _state.update { currentState ->
                    val updatedJourneyTasks = currentState.journeyTasks.map { group ->
                        group.copy(
                            tasks = group.tasks.map {
                                if (it.id == task.id) it.copy(isCompleted = isCompleted) else it
                            }
                        )
                    }
                    currentState.copy(journeyTasks = updatedJourneyTasks)
                }
                taskRepository.updateTask(task.copy(isCompleted = isCompleted, updatedAt = System.currentTimeMillis()))
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Failed to update task") }
                loadTasks()
            }
        }
    }
}
