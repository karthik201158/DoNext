package com.kartheek.donext.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Priority
import com.kartheek.donext.model.Task
import com.kartheek.donext.shared.db.DoNextDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface TaskRepository {
    var onTasksChanged: (() -> Unit)?
    fun getAllTasks(): Flow<List<Task>>
    fun getTasksForToday(): Flow<List<Task>>
    fun getTasksByJourneyId(journeyId: String): Flow<List<Task>>
    suspend fun getTaskById(id: String): Task?
    suspend fun insertTask(task: Task)
    suspend fun updateTask(task: Task)
    suspend fun updateTaskSilently(task: Task)
    suspend fun setTaskCompleted(taskId: String, isCompleted: Boolean)
    suspend fun deleteTask(id: String)
    suspend fun deleteTasksByJourneyId(journeyId: String)
}

class TaskRepositoryImpl(
    private val database: DoNextDatabase
) : TaskRepository {

    override var onTasksChanged: (() -> Unit)? = null
    private val queries = database.doNextDatabaseQueries

    override fun getAllTasks(): Flow<List<Task>> =
        queries.selectAllTasks()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { dbTasks ->
                dbTasks.map { dbTask ->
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
                        updatedAt = dbTask.updatedAt,
                        priority = dbTask.priority?.let { Priority.valueOf(it) }
                    )
                }.sortedWithPriorityAndDeadline()
            }

    override fun getTasksForToday(): Flow<List<Task>> =
        queries.selectTasksForToday()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { dbTasks ->
                dbTasks.map { dbTask ->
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
                        updatedAt = dbTask.updatedAt,
                        priority = dbTask.priority?.let { Priority.valueOf(it) }
                    )
                }.sortedWithPriorityAndDeadline()
            }

    override fun getTasksByJourneyId(journeyId: String): Flow<List<Task>> =
        queries.selectTasksByJourneyId(journeyId)
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { dbTasks ->
                dbTasks.map { dbTask ->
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
                        updatedAt = dbTask.updatedAt,
                        priority = dbTask.priority?.let { Priority.valueOf(it) }
                    )
                }.sortedWithPriorityAndDeadline()
            }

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
                updatedAt = dbTask.updatedAt,
                priority = dbTask.priority?.let { Priority.valueOf(it) }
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
            updatedAt = task.updatedAt,
            priority = task.priority?.name
        )
        onTasksChanged?.invoke()
        Unit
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
            priority = task.priority?.name,
            id = task.id
        )
        onTasksChanged?.invoke()
        Unit
    }

    override suspend fun updateTaskSilently(task: Task) = withContext(Dispatchers.IO) {
        queries.updateTask(
            title = task.title,
            description = task.description,
            journeyId = task.journeyId,
            scheduledDate = task.scheduledDate,
            scheduledTime = task.scheduledTime,
            isIncludedInToday = if (task.isIncludedInToday) 1L else 0L,
            isCompleted = if (task.isCompleted) 1L else 0L,
            updatedAt = task.updatedAt,
            priority = task.priority?.name,
            id = task.id
        )
        Unit
    }

    override suspend fun setTaskCompleted(taskId: String, isCompleted: Boolean) = withContext(Dispatchers.IO) {
        val dbTask = queries.selectTaskById(taskId).executeAsOneOrNull() ?: return@withContext
        val currentCompleted = dbTask.isCompleted == 1L
        if (currentCompleted == isCompleted) return@withContext

        queries.updateTask(
            title = dbTask.title,
            description = dbTask.description,
            journeyId = dbTask.journeyId,
            scheduledDate = dbTask.scheduledDate,
            scheduledTime = dbTask.scheduledTime,
            isIncludedInToday = dbTask.isIncludedInToday,
            isCompleted = if (isCompleted) 1L else 0L,
            updatedAt = dbTask.updatedAt,
            priority = dbTask.priority,
            id = taskId
        )
        onTasksChanged?.invoke()
        Unit
    }

    override suspend fun deleteTask(id: String) = withContext(Dispatchers.IO) {
        queries.deleteTask(id)
        onTasksChanged?.invoke()
        Unit
    }

    override suspend fun deleteTasksByJourneyId(journeyId: String) = withContext(Dispatchers.IO) {
        if (journeyId == Journey.OTHER_TASKS_ID) return@withContext
        queries.deleteTasksByJourneyId(journeyId)
        onTasksChanged?.invoke()
        Unit
    }

    private fun List<Task>.sortedWithPriorityAndDeadline(): List<Task> {
        return this.sortedWith(Comparator { a, b ->
            val priorityA = a.priority?.ordinal ?: 4
            val priorityB = b.priority?.ordinal ?: 4
            if (priorityA != priorityB) {
                return@Comparator priorityA.compareTo(priorityB)
            }
            
            val dateA = a.scheduledDate
            val dateB = b.scheduledDate
            if (dateA != dateB) {
                if (dateA == null) return@Comparator 1
                if (dateB == null) return@Comparator -1
                val dateCmp = dateA.compareTo(dateB)
                if (dateCmp != 0) return@Comparator dateCmp
            }
            
            val timeA = a.scheduledTime
            val timeB = b.scheduledTime
            if (timeA != timeB) {
                if (timeA == null) return@Comparator 1
                if (timeB == null) return@Comparator -1
                return@Comparator parseTime(timeA).compareTo(parseTime(timeB))
            }
            
            0
        })
    }

    private fun parseTime(time: String): Int {
        try {
            val parts = time.split(" ")
            if (parts.size != 2) return 0
            val timeParts = parts[0].split(":")
            var hour = timeParts[0].toIntOrNull() ?: 0
            val minute = timeParts[1].toIntOrNull() ?: 0
            if (parts[1].uppercase() == "PM" && hour != 12) hour += 12
            if (parts[1].uppercase() == "AM" && hour == 12) hour = 0
            return hour * 60 + minute
        } catch (e: Exception) {
            return 0
        }
    }
}
