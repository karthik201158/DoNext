package com.kartheek.donext.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Priority
import com.kartheek.donext.model.RepeatFrequency
import com.kartheek.donext.model.Task
import com.kartheek.donext.model.TaskClarity
import com.kartheek.donext.shared.db.DoNextDatabase
import com.kartheek.donext.utils.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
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
    suspend fun cleanupOldOccurrenceCompletions()
}

class TaskRepositoryImpl(
    private val database: DoNextDatabase
) : TaskRepository {

    override var onTasksChanged: (() -> Unit)? = null
    private val queries = database.doNextDatabaseQueries

    override fun getAllTasks(): Flow<List<Task>> =
        combine(
            queries.selectAllTasks().asFlow().mapToList(Dispatchers.IO),
            queries.selectAllOccurrenceCompletionsForDate(DateUtils.getCurrentDateIso()).asFlow().mapToList(Dispatchers.IO)
        ) { dbTasks, completions ->
            val completionsMap = completions.associateBy { it.taskId }
            dbTasks.map { dbTask ->
                val repeatFrequency = dbTask.repeatFrequency?.let { RepeatFrequency.valueOf(it) } ?: RepeatFrequency.NONE
                val isCompleted = if (repeatFrequency != RepeatFrequency.NONE) {
                    completionsMap[dbTask.id]?.isCompleted == 1L
                } else {
                    dbTask.isCompleted == 1L
                }
                val completedAt = if (repeatFrequency != RepeatFrequency.NONE) {
                    completionsMap[dbTask.id]?.completionTimestamp
                } else {
                    dbTask.completedAt
                }
                Task(
                    id = dbTask.id,
                    title = dbTask.title,
                    description = dbTask.description,
                    journeyId = dbTask.journeyId,
                    scheduledDate = dbTask.scheduledDate,
                    scheduledTime = dbTask.scheduledTime,
                    isIncludedInToday = dbTask.isIncludedInToday == 1L,
                    isCompleted = isCompleted,
                    createdAt = dbTask.createdAt,
                    updatedAt = dbTask.updatedAt,
                    completedAt = completedAt,
                    priority = dbTask.priority?.let { Priority.valueOf(it) },
                    repeatFrequency = repeatFrequency,
                    clarity = TaskClarity.valueOf(dbTask.clarity)
                )
            }.sortedWithPriorityAndDeadline()
        }

    override fun getTasksForToday(): Flow<List<Task>> =
        combine(
            queries.selectTasksForToday().asFlow().mapToList(Dispatchers.IO),
            queries.selectAllOccurrenceCompletionsForDate(DateUtils.getCurrentDateIso()).asFlow().mapToList(Dispatchers.IO)
        ) { dbTasks, completions ->
            val completionsMap = completions.associateBy { it.taskId }
            dbTasks.map { dbTask ->
                val repeatFrequency = dbTask.repeatFrequency?.let { RepeatFrequency.valueOf(it) } ?: RepeatFrequency.NONE
                val isCompleted = if (repeatFrequency != RepeatFrequency.NONE) {
                    completionsMap[dbTask.id]?.isCompleted == 1L
                } else {
                    dbTask.isCompleted == 1L
                }
                val completedAt = if (repeatFrequency != RepeatFrequency.NONE) {
                    completionsMap[dbTask.id]?.completionTimestamp
                } else {
                    dbTask.completedAt
                }
                Task(
                    id = dbTask.id,
                    title = dbTask.title,
                    description = dbTask.description,
                    journeyId = dbTask.journeyId,
                    scheduledDate = dbTask.scheduledDate,
                    scheduledTime = dbTask.scheduledTime,
                    isIncludedInToday = dbTask.isIncludedInToday == 1L,
                    isCompleted = isCompleted,
                    createdAt = dbTask.createdAt,
                    updatedAt = dbTask.updatedAt,
                    completedAt = completedAt,
                    priority = dbTask.priority?.let { Priority.valueOf(it) },
                    repeatFrequency = repeatFrequency,
                    clarity = TaskClarity.valueOf(dbTask.clarity)
                )
            }.sortedWithPriorityAndDeadline()
        }

    override fun getTasksByJourneyId(journeyId: String): Flow<List<Task>> =
        combine(
            if (journeyId == Journey.REPEATED_TASKS_ID) {
                queries.selectAllTasks().asFlow().mapToList(Dispatchers.IO)
            } else {
                queries.selectTasksByJourneyId(journeyId).asFlow().mapToList(Dispatchers.IO)
            },
            queries.selectAllOccurrenceCompletionsForDate(DateUtils.getCurrentDateIso()).asFlow().mapToList(Dispatchers.IO)
        ) { dbTasks, completions ->
            val completionsMap = completions.associateBy { it.taskId }
            dbTasks
                .filter { dbTask ->
                    val freq = dbTask.repeatFrequency
                    val isRepeat = freq != null && freq != RepeatFrequency.NONE.name
                    if (journeyId == Journey.REPEATED_TASKS_ID) isRepeat else !isRepeat
                }
                .map { dbTask ->
                    val repeatFrequency = dbTask.repeatFrequency?.let { RepeatFrequency.valueOf(it) } ?: RepeatFrequency.NONE
                    val isCompleted = if (repeatFrequency != RepeatFrequency.NONE) {
                        completionsMap[dbTask.id]?.isCompleted == 1L
                    } else {
                        dbTask.isCompleted == 1L
                    }
                    val completedAt = if (repeatFrequency != RepeatFrequency.NONE) {
                        completionsMap[dbTask.id]?.completionTimestamp
                    } else {
                        dbTask.completedAt
                    }
                    Task(
                        id = dbTask.id,
                        title = dbTask.title,
                        description = dbTask.description,
                        journeyId = dbTask.journeyId,
                        scheduledDate = dbTask.scheduledDate,
                        scheduledTime = dbTask.scheduledTime,
                        isIncludedInToday = dbTask.isIncludedInToday == 1L,
                        isCompleted = isCompleted,
                        createdAt = dbTask.createdAt,
                        updatedAt = dbTask.updatedAt,
                        completedAt = completedAt,
                        priority = dbTask.priority?.let { Priority.valueOf(it) },
                        repeatFrequency = repeatFrequency,
                        clarity = TaskClarity.valueOf(dbTask.clarity)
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
                completedAt = dbTask.completedAt,
                priority = dbTask.priority?.let { Priority.valueOf(it) },
                repeatFrequency = dbTask.repeatFrequency?.let { RepeatFrequency.valueOf(it) } ?: RepeatFrequency.NONE,
                clarity = TaskClarity.valueOf(dbTask.clarity)
            )
        }
    }

    private fun checkAndSetJourneyStartDate(journeyId: String) {
        if (journeyId.isBlank() || journeyId == Journey.OTHER_TASKS_ID || journeyId == Journey.REPEATED_TASKS_ID) return
        val dbJourney = queries.selectJourneyById(journeyId).executeAsOneOrNull() ?: return
        if (dbJourney.startDate == null) {
            queries.updateJourneyStartDate(DateUtils.getCurrentTimeMillis(), journeyId)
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
            completedAt = task.completedAt,
            priority = task.priority?.name,
            repeatFrequency = task.repeatFrequency?.name,
            clarity = task.clarity.name
        )
        if (task.isIncludedInToday || task.isCompleted) {
            checkAndSetJourneyStartDate(task.journeyId)
        }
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
            completedAt = task.completedAt,
            priority = task.priority?.name,
            repeatFrequency = task.repeatFrequency?.name,
            clarity = task.clarity.name,
            id = task.id
        )
        if (task.isIncludedInToday || task.isCompleted) {
            checkAndSetJourneyStartDate(task.journeyId)
        }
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
            completedAt = task.completedAt,
            priority = task.priority?.name,
            repeatFrequency = task.repeatFrequency?.name,
            clarity = task.clarity.name,
            id = task.id
        )
        if (task.isIncludedInToday || task.isCompleted) {
            checkAndSetJourneyStartDate(task.journeyId)
        }
        Unit
    }

    override suspend fun setTaskCompleted(taskId: String, isCompleted: Boolean) = withContext(Dispatchers.IO) {
        val dbTask = queries.selectTaskById(taskId).executeAsOneOrNull() ?: return@withContext
        val repeatFrequencyStr = dbTask.repeatFrequency
        val repeatFrequency = repeatFrequencyStr?.let { RepeatFrequency.valueOf(it) } ?: RepeatFrequency.NONE

        if (repeatFrequency != RepeatFrequency.NONE) {
            val todayStr = DateUtils.getCurrentDateIso()
            val existing = queries.selectOccurrenceCompletion(taskId, todayStr).executeAsOneOrNull()
            
            if (isCompleted) {
                queries.insertOccurrenceCompletion(
                    taskId = taskId,
                    occurrenceDate = todayStr,
                    isCompleted = 1L,
                    completionTimestamp = DateUtils.getCurrentTimeMillis()
                )
                checkAndSetJourneyStartDate(dbTask.journeyId)
            } else {
                queries.deleteOccurrenceCompletion(taskId, todayStr)
            }
            onTasksChanged?.invoke()
            return@withContext
        }

        val currentCompleted = dbTask.isCompleted == 1L
        if (currentCompleted == isCompleted) return@withContext

        val now = DateUtils.getCurrentTimeMillis()
        queries.updateTask(
            title = dbTask.title,
            description = dbTask.description,
            journeyId = dbTask.journeyId,
            scheduledDate = dbTask.scheduledDate,
            scheduledTime = dbTask.scheduledTime,
            isIncludedInToday = dbTask.isIncludedInToday,
            isCompleted = if (isCompleted) 1L else 0L,
            updatedAt = if (isCompleted) now else dbTask.updatedAt,
            completedAt = if (isCompleted) now else null,
            priority = dbTask.priority,
            repeatFrequency = dbTask.repeatFrequency,
            clarity = dbTask.clarity,
            id = taskId
        )
        if (isCompleted) {
            checkAndSetJourneyStartDate(dbTask.journeyId)
        }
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

    override suspend fun cleanupOldOccurrenceCompletions() = withContext(Dispatchers.IO) {
        val threeMonthsAgo = DateUtils.getCurrentTimeMillis() - (90L * 24L * 60L * 60L * 1000L)
        queries.deleteOldOccurrenceCompletions(threeMonthsAgo)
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
