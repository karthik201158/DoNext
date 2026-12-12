package com.kartheek.donext.fakes

import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Task
import com.kartheek.donext.repository.JourneyRepository
import com.kartheek.donext.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class FakeTaskRepository : TaskRepository {
    override var onTasksChanged: (() -> Unit)? = null
    private val tasksFlow = MutableStateFlow<List<Task>>(emptyList())

    val savedTasks: List<Task> get() = tasksFlow.value

    override fun getAllTasks(): Flow<List<Task>> = tasksFlow.asStateFlow()

    override fun getTasksForToday(): Flow<List<Task>> = tasksFlow.asStateFlow()

    override fun getTasksByJourneyId(journeyId: String): Flow<List<Task>> = tasksFlow.map { tasks ->
        tasks.filter { it.journeyId == journeyId }
    }

    override suspend fun getTaskById(id: String): Task? {
        return tasksFlow.value.find { it.id == id }
    }

    override suspend fun insertTask(task: Task) {
        tasksFlow.value = tasksFlow.value + task
        onTasksChanged?.invoke()
    }

    override suspend fun updateTask(task: Task) {
        tasksFlow.value = tasksFlow.value.map { if (it.id == task.id) task else it }
        onTasksChanged?.invoke()
    }

    override suspend fun updateTaskSilently(task: Task) {
        tasksFlow.value = tasksFlow.value.map { if (it.id == task.id) task else it }
    }

    override suspend fun setTaskCompleted(taskId: String, isCompleted: Boolean) {
        val task = getTaskById(taskId) ?: return
        if (task.isCompleted == isCompleted) return
        updateTask(task.copy(isCompleted = isCompleted))
    }

    override suspend fun deleteTask(id: String) {
        tasksFlow.value = tasksFlow.value.filter { it.id != id }
        onTasksChanged?.invoke()
    }

    override suspend fun deleteTasksByJourneyId(journeyId: String) {
        if (journeyId == Journey.OTHER_TASKS_ID) return
        tasksFlow.value = tasksFlow.value.filter { it.journeyId != journeyId }
        onTasksChanged?.invoke()
    }

    override suspend fun cleanupOldOccurrenceCompletions() {
    }
}

class FakeJourneyRepository(
    private val taskRepository: FakeTaskRepository? = null
) : JourneyRepository {
    private val journeysFlow = MutableStateFlow(listOf(Journey.OTHER_TASKS))

    override fun getAllJourneys(): Flow<List<Journey>> = journeysFlow.asStateFlow()

    override fun getJourneyById(id: String): Flow<Journey?> = journeysFlow.map { journeys ->
        journeys.find { it.id == id }
    }

    override suspend fun insertJourney(journey: Journey) {
        val index = journeysFlow.value.indexOfFirst { it.id == journey.id }
        if (index >= 0) {
            val list = journeysFlow.value.toMutableList()
            list[index] = journey
            journeysFlow.value = list
        } else {
            journeysFlow.value = journeysFlow.value + journey
        }
    }

    override suspend fun updateJourney(journey: Journey) {
        if (journey.id == Journey.OTHER_TASKS_ID) return
        insertJourney(journey)
    }

    override suspend fun updateJourneyStartDate(journeyId: String, startDate: Long) {
        if (journeyId == Journey.OTHER_TASKS_ID) return
        val journey = journeysFlow.value.find { it.id == journeyId } ?: return
        if (journey.startDate == null) {
            insertJourney(journey.copy(startDate = startDate))
        }
    }

    override suspend fun deleteJourney(id: String) {
        if (id == Journey.OTHER_TASKS_ID) return
        journeysFlow.value = journeysFlow.value.filter { it.id != id }
        taskRepository?.deleteTasksByJourneyId(id)
    }
}
