package com.kartheek.donext.fakes

import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Task
import com.kartheek.donext.repository.JourneyRepository
import com.kartheek.donext.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeTaskRepository : TaskRepository {
    private val tasksFlow = MutableStateFlow<List<Task>>(emptyList())

    val savedTasks: List<Task> get() = tasksFlow.value

    override fun getAllTasks(): Flow<List<Task>> = tasksFlow.asStateFlow()

    override fun getTasksForToday(): Flow<List<Task>> = tasksFlow.asStateFlow()

    override suspend fun getTaskById(id: String): Task? {
        return tasksFlow.value.find { it.id == id }
    }

    override suspend fun insertTask(task: Task) {
        tasksFlow.value = tasksFlow.value + task
    }

    override suspend fun updateTask(task: Task) {
        tasksFlow.value = tasksFlow.value.map { if (it.id == task.id) task else it }
    }

    override suspend fun deleteTask(id: String) {
        tasksFlow.value = tasksFlow.value.filter { it.id != id }
    }
}

class FakeJourneyRepository : JourneyRepository {
    private val journeysFlow = MutableStateFlow(listOf(Journey.OTHER_TASKS))

    override fun getAllJourneys(): Flow<List<Journey>> = journeysFlow.asStateFlow()

    override suspend fun insertJourney(journey: Journey) {
        journeysFlow.value = journeysFlow.value + journey
    }

    override suspend fun deleteJourney(id: String) {
        journeysFlow.value = journeysFlow.value.filter { it.id != id }
    }
}
