package com.kartheek.donext

import com.kartheek.donext.fakes.FakeJourneyRepository
import com.kartheek.donext.fakes.FakeTaskRepository
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Task
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeleteJourneyTest {

    @Test
    fun testDeleteJourneyAndAssociatedTasks() = runBlocking {
        val taskRepository = FakeTaskRepository()
        val journeyRepository = FakeJourneyRepository(taskRepository)

        val journey1 = Journey(id = "j1", name = "Java Interview", createdAt = 1000L)
        val journey2 = Journey(id = "j2", name = "Python Prep", createdAt = 2000L)

        journeyRepository.insertJourney(journey1)
        journeyRepository.insertJourney(journey2)

        val task1 = Task(id = "t1", title = "Revise Core Java", journeyId = "j1", createdAt = 1000L, updatedAt = 1000L)
        val task2 = Task(id = "t2", title = "Spring Boot Basics", journeyId = "j1", createdAt = 1000L, updatedAt = 1000L)
        val task3 = Task(id = "t3", title = "Learn Pandas", journeyId = "j2", createdAt = 1000L, updatedAt = 1000L)
        val taskOther = Task(id = "t4", title = "Buy groceries", journeyId = Journey.OTHER_TASKS_ID, createdAt = 1000L, updatedAt = 1000L)

        taskRepository.insertTask(task1)
        taskRepository.insertTask(task2)
        taskRepository.insertTask(task3)
        taskRepository.insertTask(taskOther)

        // Verify initial state
        val initialJourneys = journeyRepository.getAllJourneys().first()
        assertTrue(initialJourneys.any { it.id == "j1" })
        assertEquals(2, taskRepository.getTasksByJourneyId("j1").first().size)

        // Execute deletion of journey1
        journeyRepository.deleteJourney("j1")

        // 1. Verify journey1 is deleted
        val journeysAfterDelete = journeyRepository.getAllJourneys().first()
        assertFalse(journeysAfterDelete.any { it.id == "j1" })
        assertNull(journeyRepository.getJourneyById("j1").first())

        // 2. Confirm all tasks belonging to j1 are deleted
        val j1TasksAfterDelete = taskRepository.getTasksByJourneyId("j1").first()
        assertTrue(j1TasksAfterDelete.isEmpty())

        // 3. Confirm tasks belonging to j2 remain unchanged
        val j2TasksAfterDelete = taskRepository.getTasksByJourneyId("j2").first()
        assertEquals(1, j2TasksAfterDelete.size)
        assertEquals("t3", j2TasksAfterDelete.first().id)

        // 4. Confirm Other Tasks remain unchanged
        val otherTasksAfterDelete = taskRepository.getTasksByJourneyId(Journey.OTHER_TASKS_ID).first()
        assertEquals(1, otherTasksAfterDelete.size)
        assertEquals("t4", otherTasksAfterDelete.first().id)
    }

    @Test
    fun testOtherTasksCannotBeDeleted() = runBlocking {
        val taskRepository = FakeTaskRepository()
        val journeyRepository = FakeJourneyRepository(taskRepository)

        val taskOther = Task(id = "t4", title = "Default Task", journeyId = Journey.OTHER_TASKS_ID, createdAt = 1000L, updatedAt = 1000L)
        taskRepository.insertTask(taskOther)

        journeyRepository.deleteJourney(Journey.OTHER_TASKS_ID)

        val journeys = journeyRepository.getAllJourneys().first()
        assertTrue(journeys.any { it.id == Journey.OTHER_TASKS_ID })

        val otherTasks = taskRepository.getTasksByJourneyId(Journey.OTHER_TASKS_ID).first()
        assertEquals(1, otherTasks.size)
    }
}
