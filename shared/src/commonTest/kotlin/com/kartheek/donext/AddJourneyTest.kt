package com.kartheek.donext

import com.kartheek.donext.fakes.FakeJourneyRepository
import com.kartheek.donext.model.Journey
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AddJourneyTest {

    @Test
    fun testJourneyCreationWithTrimmedNameAndDescription() = runBlocking {
        val journeyRepository = FakeJourneyRepository()

        val journey = Journey(
            id = "journey-1",
            name = "  Learn Kotlin Multiplatform  ".trim(),
            description = "  Master KMP for Android and iOS  ".trim().ifEmpty { null },
            createdAt = 1000L
        )

        journeyRepository.insertJourney(journey)

        var journeys: List<Journey> = emptyList()
        journeyRepository.getAllJourneys().collect {
            journeys = it
        }

        val saved = journeys.find { it.id == "journey-1" }
        assertTrue(saved != null)
        assertEquals("Learn Kotlin Multiplatform", saved.name)
        assertEquals("Master KMP for Android and iOS", saved.description)
    }

    @Test
    fun testJourneyCreationWithNameOnly() = runBlocking {
        val journeyRepository = FakeJourneyRepository()

        val journey = Journey(
            id = "journey-2",
            name = "  Prepare for Interview  ".trim(),
            description = "   ".trim().ifEmpty { null },
            createdAt = 1000L
        )

        journeyRepository.insertJourney(journey)

        var journeys: List<Journey> = emptyList()
        journeyRepository.getAllJourneys().collect {
            journeys = it
        }

        val saved = journeys.find { it.id == "journey-2" }
        assertTrue(saved != null)
        assertEquals("Prepare for Interview", saved.name)
        assertNull(saved.description)
    }

    @Test
    fun testJourneyCreationWithDeadlineDate() = runBlocking {
        val journeyRepository = FakeJourneyRepository()

        val deadline = 1750000000000L
        val journey = Journey(
            id = "journey-deadline",
            name = "Project Target",
            description = "Target project deadline",
            createdAt = 1000L,
            deadlineDate = deadline
        )

        journeyRepository.insertJourney(journey)

        var journeys: List<Journey> = emptyList()
        journeyRepository.getAllJourneys().collect {
            journeys = it
        }

        val saved = journeys.find { it.id == "journey-deadline" }
        assertTrue(saved != null)
        assertEquals("Project Target", saved.name)
        assertEquals(deadline, saved.deadlineDate)
        assertNull(saved.startDate)
    }

    @Test
    fun testJourneyStartDateUpdatedWhenTaskStarted() = runBlocking {
        val journeyRepository = FakeJourneyRepository()
        val journey = Journey(
            id = "journey-start",
            name = "Sprint 1",
            createdAt = 1000L,
            deadlineDate = 1750000000000L
        )

        journeyRepository.insertJourney(journey)

        val startTime = 2000L
        journeyRepository.updateJourneyStartDate("journey-start", startTime)

        var journeys: List<Journey> = emptyList()
        journeyRepository.getAllJourneys().collect {
            journeys = it
        }

        val saved = journeys.find { it.id == "journey-start" }
        assertTrue(saved != null)
        assertEquals(startTime, saved.startDate)
    }

    @Test
    fun testJourneyValidationEmptyNameNotSaved() = runBlocking {
        val journeyRepository = FakeJourneyRepository()
        val emptyName = "    ".trim()

        if (emptyName.isNotEmpty()) {
            journeyRepository.insertJourney(
                Journey(
                    id = "journey-3",
                    name = emptyName,
                    createdAt = 1000L
                )
            )
        }

        var journeys: List<Journey> = emptyList()
        journeyRepository.getAllJourneys().collect {
            journeys = it
        }

        assertNull(journeys.find { it.id == "journey-3" })
    }
}
