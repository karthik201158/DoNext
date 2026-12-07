package com.kartheek.donext

import com.kartheek.donext.fakes.FakeTaskRepository
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Task
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TaskRepositoryTest {

    @Test
    fun testSetTaskCompletedIdempotentPendingToCompleted() = runBlocking {
        val repository = FakeTaskRepository()
        var changeNotificationCount = 0
        repository.onTasksChanged = { changeNotificationCount++ }

        val task = Task(
            id = "task-1",
            title = "Test Task",
            journeyId = Journey.OTHER_TASKS_ID,
            isCompleted = false,
            createdAt = 1000L,
            updatedAt = 1000L
        )
        repository.insertTask(task)
        assertEquals(1, changeNotificationCount)

        // Set completed = true
        repository.setTaskCompleted("task-1", true)
        val updated1 = repository.getTaskById("task-1")
        assertTrue(updated1?.isCompleted == true)
        assertEquals(2, changeNotificationCount)

        // Repeat set completed = true (rapid/duplicate tap)
        repository.setTaskCompleted("task-1", true)
        val updated2 = repository.getTaskById("task-1")
        assertTrue(updated2?.isCompleted == true)
        // Notification count should NOT increase for duplicate idempotent call
        assertEquals(2, changeNotificationCount)
    }

    @Test
    fun testSetTaskCompletedIdempotentCompletedToPending() = runBlocking {
        val repository = FakeTaskRepository()
        var changeNotificationCount = 0
        repository.onTasksChanged = { changeNotificationCount++ }

        val task = Task(
            id = "task-2",
            title = "Completed Task",
            journeyId = Journey.OTHER_TASKS_ID,
            isCompleted = true,
            createdAt = 1000L,
            updatedAt = 1000L
        )
        repository.insertTask(task)
        assertEquals(1, changeNotificationCount)

        // Set completed = false
        repository.setTaskCompleted("task-2", false)
        val updated1 = repository.getTaskById("task-2")
        assertFalse(updated1?.isCompleted == true)
        assertEquals(2, changeNotificationCount)

        // Repeat set completed = false (rapid/duplicate tap)
        repository.setTaskCompleted("task-2", false)
        val updated2 = repository.getTaskById("task-2")
        assertFalse(updated2?.isCompleted == true)
        assertEquals(2, changeNotificationCount)
    }

    @Test
    fun testRepeatedTogglesStayConsistent() = runBlocking {
        val repository = FakeTaskRepository()

        val task = Task(
            id = "task-3",
            title = "Toggle Task",
            journeyId = Journey.OTHER_TASKS_ID,
            isCompleted = false,
            createdAt = 1000L,
            updatedAt = 1000L
        )
        repository.insertTask(task)

        // Repeat interaction 10 times
        var expectedState = false
        repeat(10) {
            expectedState = !expectedState
            repository.setTaskCompleted("task-3", expectedState)
            val current = repository.getTaskById("task-3")
            assertEquals(expectedState, current?.isCompleted)
        }
    }
}
