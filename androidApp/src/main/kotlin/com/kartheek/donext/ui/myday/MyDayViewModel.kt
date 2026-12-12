package com.kartheek.donext.ui.myday

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kartheek.donext.domain.MyDayTaskFilter
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.RepeatFrequency
import com.kartheek.donext.model.Task
import com.kartheek.donext.repository.JourneyRepository
import com.kartheek.donext.repository.TaskRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

import com.kartheek.donext.repository.SettingsRepository

data class MyDayTaskItem(
    val task: Task,
    val overdueText: String? = null
)

data class JourneyTasks(
    val journeyName: String,
    val tasks: List<MyDayTaskItem>,
    val completedCount: Int = 0,
    val totalCount: Int = 0
)

data class MyDayState(
    val journeyTasks: List<JourneyTasks> = emptyList(),
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val remainingTasks: Int = 0,
    val progressFraction: Float = 0f,
    val isLoading: Boolean = true,
    val error: String? = null,
    val todayDateFormatted: String = "",
    val motivationalHeadline: String = SettingsRepository.DEFAULT_MOTIVATIONAL_HEADLINE,
    val taskToDelete: Task? = null
)


private data class MyDayData(
    val journeyTasks: List<JourneyTasks>,
    val totalTasks: Int,
    val completedTasks: Int,
    val remainingTasks: Int,
    val progressFraction: Float
)

class MyDayViewModel(
    private val taskRepository: TaskRepository,
    private val journeyRepository: JourneyRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MyDayState(isLoading = true))
    val state: StateFlow<MyDayState> = _state.asStateFlow()

    private var loadTasksJob: Job? = null

    init {
        updateDateString()
        loadTasks()
        observeSettings()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.motivationalHeadline.collect { headline ->
                _state.update { it.copy(motivationalHeadline = headline) }
            }
        }
    }


    private fun updateDateString() {
        val formattedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d"))
        _state.update { it.copy(todayDateFormatted = formattedDate) }
    }

    private fun loadTasks() {
        loadTasksJob?.cancel()
        loadTasksJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            combine(
                taskRepository.getAllTasks(),
                journeyRepository.getAllJourneys()
            ) { tasks, journeys ->
                val todayDate = LocalDate.now()
                val todayIso = todayDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

                val filteredTasks = tasks
                    .filter { MyDayTaskFilter.isTaskEligibleForMyDay(it, todayIso) }
                    .distinctBy { it.id }

                val totalCount = filteredTasks.size
                val completedCount = filteredTasks.count { it.isCompleted }
                val remainingCount = totalCount - completedCount
                val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

                val journeyMap = journeys.associateBy { it.id }

                val taskItems = filteredTasks.map { task ->
                    MyDayTaskItem(
                        task = task,
                        overdueText = MyDayTaskFilter.calculateOverdueText(task, todayIso)
                    )
                }

                val grouped = taskItems.groupBy { item ->
                    if (item.task.repeatFrequency != null && item.task.repeatFrequency != RepeatFrequency.NONE) {
                        Journey.REPEATED_TASKS_NAME
                    } else {
                        val jId = item.task.journeyId
                        if (jId.isBlank() || jId == Journey.OTHER_TASKS_ID) {
                            Journey.OTHER_TASKS_NAME
                        } else {
                            journeyMap[jId]?.name ?: Journey.OTHER_TASKS_NAME
                        }
                    }
                }

                val journeyGroups = grouped.mapNotNull { (journeyName, items) ->
                    if (items.isEmpty()) null
                    else JourneyTasks(
                        journeyName = journeyName,
                        tasks = items,
                        completedCount = items.count { it.task.isCompleted },
                        totalCount = items.size
                    )
                }.sortedBy { if (it.journeyName == Journey.OTHER_TASKS_NAME) 1 else 0 }

                MyDayData(
                    journeyTasks = journeyGroups,
                    totalTasks = totalCount,
                    completedTasks = completedCount,
                    remainingTasks = remainingCount,
                    progressFraction = progressFraction
                )
            }
            .catch { e ->
                _state.update { it.copy(isLoading = false, error = e.message ?: "An error occurred") }
            }
            .collect { data ->
                _state.update {
                    it.copy(
                        journeyTasks = data.journeyTasks,
                        totalTasks = data.totalTasks,
                        completedTasks = data.completedTasks,
                        remainingTasks = data.remainingTasks,
                        progressFraction = data.progressFraction,
                        isLoading = false,
                        error = null
                    )
                }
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
            is MyDayIntent.DeleteTaskClicked -> {
                _state.update { it.copy(taskToDelete = intent.task) }
            }
            is MyDayIntent.ConfirmDeleteTask -> {
                confirmDeleteTask()
            }
            is MyDayIntent.CancelDeleteTask -> {
                _state.update { it.copy(taskToDelete = null) }
            }
        }
    }

    private fun confirmDeleteTask() {
        val task = _state.value.taskToDelete ?: return
        _state.update { it.copy(taskToDelete = null) }
        viewModelScope.launch {
            try {
                taskRepository.deleteTask(task.id)
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Failed to delete task") }
            }
        }
    }

    private fun updateTaskCompletion(task: Task, isCompleted: Boolean) {
        viewModelScope.launch {
            try {
                taskRepository.setTaskCompleted(task.id, isCompleted)
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Failed to update task") }
            }
        }
    }
}
