package com.kartheek.donext.repository

import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Task
import com.kartheek.donext.shared.db.DoNextDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

interface TaskRepository {
    fun getAllTasks(): Flow<List<Task>>
    fun getTasksForToday(): Flow<List<Task>>
    fun getTasksByJourneyId(journeyId: String): Flow<List<Task>>
    suspend fun getTaskById(id: String): Task?
    suspend fun insertTask(task: Task)
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(id: String)
    suspend fun deleteTasksByJourneyId(journeyId: String)
}

class TaskRepositoryImpl(
    private val database: DoNextDatabase
) : TaskRepository {

    private val queries = database.doNextDatabaseQueries

    override fun getAllTasks(): Flow<List<Task>> = flow {
        val tasks = queries.selectAllTasks().executeAsList().map { dbTask ->
            Task(
                id = dbTask.id,
                title = dbTask.title,
                description = dbTask.description,
                journeyId = dbTask.journeyId,
                scheduledDate = dbTask.scheduledDate,
                scheduledTime = dbTask.scheduledTime,
                isIncludedInToday = dbTask.isIncludedInToday == 1L,
                isCompleted = dbTask.isCompleted == 1L,
                createdAt = dbTask.createdAt,
                updatedAt = dbTask.updatedAt
            )
        }
        emit(tasks)
    }.flowOn(Dispatchers.IO)

    override fun getTasksForToday(): Flow<List<Task>> = flow {
        val tasks = queries.selectTasksForToday().executeAsList().map { dbTask ->
            Task(
                id = dbTask.id,
                title = dbTask.title,
                description = dbTask.description,
                journeyId = dbTask.journeyId,
                scheduledDate = dbTask.scheduledDate,
                scheduledTime = dbTask.scheduledTime,
                isIncludedInToday = dbTask.isIncludedInToday == 1L,
                isCompleted = dbTask.isCompleted == 1L,
                createdAt = dbTask.createdAt,
                updatedAt = dbTask.updatedAt
            )
        }
        emit(tasks)
    }.flowOn(Dispatchers.IO)

    override fun getTasksByJourneyId(journeyId: String): Flow<List<Task>> = flow {
        val tasks = queries.selectTasksByJourneyId(journeyId).executeAsList().map { dbTask ->
            Task(
                id = dbTask.id,
                title = dbTask.title,
                description = dbTask.description,
                journeyId = dbTask.journeyId,
                scheduledDate = dbTask.scheduledDate,
                scheduledTime = dbTask.scheduledTime,
                isIncludedInToday = dbTask.isIncludedInToday == 1L,
                isCompleted = dbTask.isCompleted == 1L,
                createdAt = dbTask.createdAt,
                updatedAt = dbTask.updatedAt
            )
        }
        emit(tasks)
    }.flowOn(Dispatchers.IO)

    override suspend fun getTaskById(id: String): Task? = withContext(Dispatchers.IO) {
        queries.selectTaskById(id).executeAsOneOrNull()?.let { dbTask ->
            Task(
                id = dbTask.id,
                title = dbTask.title,
                description = dbTask.description,
                journeyId = dbTask.journeyId,
                scheduledDate = dbTask.scheduledDate,
                scheduledTime = dbTask.scheduledTime,
                isIncludedInToday = dbTask.isIncludedInToday == 1L,
                isCompleted = dbTask.isCompleted == 1L,
                createdAt = dbTask.createdAt,
                updatedAt = dbTask.updatedAt
            )
        }
    }

    override suspend fun insertTask(task: Task) = withContext(Dispatchers.IO) {
        queries.insertTask(
            id = task.id,
            title = task.title,
            description = task.description,
            journeyId = task.journeyId,
            scheduledDate = task.scheduledDate,
            scheduledTime = task.scheduledTime,
            isIncludedInToday = if (task.isIncludedInToday) 1L else 0L,
            isCompleted = if (task.isCompleted) 1L else 0L,
            createdAt = task.createdAt,
            updatedAt = task.updatedAt
        )
    }

    override suspend fun updateTask(task: Task) = withContext(Dispatchers.IO) {
        queries.updateTask(
            title = task.title,
            description = task.description,
            journeyId = task.journeyId,
            scheduledDate = task.scheduledDate,
            scheduledTime = task.scheduledTime,
            isIncludedInToday = if (task.isIncludedInToday) 1L else 0L,
            isCompleted = if (task.isCompleted) 1L else 0L,
            updatedAt = task.updatedAt,
            id = task.id
        )
    }

    override suspend fun deleteTask(id: String) = withContext(Dispatchers.IO) {
        queries.deleteTask(id)
    }

    override suspend fun deleteTasksByJourneyId(journeyId: String) = withContext(Dispatchers.IO) {
        if (journeyId == Journey.OTHER_TASKS_ID) return@withContext
        queries.deleteTasksByJourneyId(journeyId)
    }
}
