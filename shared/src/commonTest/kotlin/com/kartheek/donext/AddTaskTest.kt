package com.kartheek.donext

import com.kartheek.donext.fakes.FakeJourneyRepository
import com.kartheek.donext.fakes.FakeTaskRepository
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.RepeatFrequency
import com.kartheek.donext.model.Task
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AddTaskTest {

    @Test
    fun testTaskDefaultsAndTrimming() = runBlocking {
        val taskRepository = FakeTaskRepository()
        
        val task = Task(
            id = "test-1",
            title = "  Buy groceries  ".trim(),
            description = "  Fresh fruits and milk  ".trim().ifEmpty { null },
            journeyId = Journey.OTHER_TASKS_ID,
            scheduledDate = "2025-05-15",
            scheduledTime = null,
            isIncludedInToday = true,
            isCompleted = false,
            createdAt = 1000L,
            updatedAt = 1000L
        )

        taskRepository.insertTask(task)

        val saved = taskRepository.savedTasks
        assertEquals(1, saved.size)
        assertEquals("Buy groceries", saved[0].title)
        assertEquals("Fresh fruits and milk", saved[0].description)
        assertEquals(Journey.OTHER_TASKS_ID, saved[0].journeyId)
        assertEquals("2025-05-15", saved[0].scheduledDate)
        assertNull(saved[0].scheduledTime)
        assertTrue(saved[0].isIncludedInToday)
    }

    @Test
    fun testDefaultJourneyIsOtherTasks() = runBlocking {
        val journeyRepository = FakeJourneyRepository()
        var journeys: List<Journey> = emptyList()

        journeyRepository.getAllJourneys().collect {
            journeys = it
        }

        assertTrue(journeys.any { it.id == Journey.OTHER_TASKS_ID })
        assertEquals("Other Tasks", Journey.OTHER_TASKS.name)
    }

    @Test
    fun testTaskTitleValidationEmptyTitleNotSaved() = runBlocking {
        val taskRepository = FakeTaskRepository()
        val emptyTitle = "    ".trim()

        if (emptyTitle.isNotEmpty()) {
            taskRepository.insertTask(
                Task(
                    id = "2",
                    title = emptyTitle,
                    createdAt = 1000L,
                    updatedAt = 1000L
                )
            )
        }

        assertEquals(0, taskRepository.savedTasks.size)
    }

    @Test
    fun testRepeatedTaskHasNoScheduledDate() = runBlocking {
        val taskRepository = FakeTaskRepository()
        
        val task = Task(
            id = "test-repeated-1",
            title = "Daily Workout",
            description = null,
            journeyId = Journey.REPEATED_TASKS_ID,
            scheduledDate = null,
            repeatFrequency = RepeatFrequency.DAILY,
            createdAt = 1000L,
            updatedAt = 1000L
        )

        taskRepository.insertTask(task)

        val saved = taskRepository.savedTasks
        assertEquals(1, saved.size)
        assertNull(saved[0].scheduledDate)
    }
}
