package com.kartheek.donext

import com.kartheek.donext.fakes.FakeJourneyRepository
import com.kartheek.donext.model.Journey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class EditJourneyTest {

    @Test
    fun testUpdateJourneyDetails() = runBlocking {
        val journeyRepository = FakeJourneyRepository()

        val originalJourney = Journey(
            id = "journey-1",
            name = "Learn Kotlin",
            description = "Basic intro",
            createdAt = 1000L
        )
        journeyRepository.insertJourney(originalJourney)

        val updatedJourney = originalJourney.copy(
            name = "Master Kotlin Multiplatform",
            description = "Advanced KMP concepts"
        )
        journeyRepository.updateJourney(updatedJourney)

        val saved = journeyRepository.getJourneyById("journey-1").first()
        assertNotNull(saved)
        assertEquals("Master Kotlin Multiplatform", saved.name)
        assertEquals("Advanced KMP concepts", saved.description)
        assertEquals(1000L, saved.createdAt)
    }

    @Test
    fun testUpdateOtherTasksJourneyIgnored() = runBlocking {
        val journeyRepository = FakeJourneyRepository()

        val updatedOtherTasks = Journey(
            id = Journey.OTHER_TASKS_ID,
            name = "Custom Name",
            description = "Custom Desc",
            createdAt = 0L
        )
        journeyRepository.updateJourney(updatedOtherTasks)

        val saved = journeyRepository.getJourneyById(Journey.OTHER_TASKS_ID).first()
        assertNotNull(saved)
        assertEquals(Journey.OTHER_TASKS_NAME, saved.name)
    }
}
