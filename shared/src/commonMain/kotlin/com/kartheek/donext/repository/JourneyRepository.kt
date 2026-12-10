package com.kartheek.donext.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.kartheek.donext.model.Journey
import com.kartheek.donext.shared.db.DoNextDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface JourneyRepository {
    fun getAllJourneys(): Flow<List<Journey>>
    fun getJourneyById(id: String): Flow<Journey?>
    suspend fun insertJourney(journey: Journey)
    suspend fun updateJourney(journey: Journey)
    suspend fun updateJourneyStartDate(journeyId: String, startDate: Long)
    suspend fun deleteJourney(id: String)
}

class JourneyRepositoryImpl(
    private val database: DoNextDatabase
) : JourneyRepository {

    private val queries = database.doNextDatabaseQueries

    override fun getAllJourneys(): Flow<List<Journey>> =
        queries.selectAllJourneys()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { dbJourneys ->
                val journeys = dbJourneys.map { dbJourney ->
                    Journey(
                        id = dbJourney.id,
                        name = dbJourney.name,
                        description = dbJourney.description,
                        createdAt = dbJourney.createdAt,
                        startDate = dbJourney.startDate,
                        deadlineDate = dbJourney.deadlineDate
                    )
                }
                if (journeys.none { it.id == Journey.OTHER_TASKS_ID }) {
                    listOf(Journey.OTHER_TASKS) + journeys
                } else {
                    journeys
                }
            }

    override fun getJourneyById(id: String): Flow<Journey?> =
        if (id == Journey.OTHER_TASKS_ID) {
            flowOf(Journey.OTHER_TASKS)
        } else if (id == Journey.REPEATED_TASKS_ID) {
            flowOf(Journey.REPEATED_TASKS)
        } else {
            queries.selectJourneyById(id)
                .asFlow()
                .mapToOneOrNull(Dispatchers.IO)
                .map { dbJourney ->
                    dbJourney?.let {
                        Journey(
                            id = it.id,
                            name = it.name,
                            description = it.description,
                            createdAt = it.createdAt,
                            startDate = it.startDate,
                            deadlineDate = it.deadlineDate
                        )
                    }
                }
        }

    override suspend fun insertJourney(journey: Journey) = withContext(Dispatchers.IO) {
        queries.insertJourney(
            id = journey.id,
            name = journey.name,
            description = journey.description,
            createdAt = journey.createdAt,
            startDate = journey.startDate,
            deadlineDate = journey.deadlineDate
        )
    }

    override suspend fun updateJourney(journey: Journey) = withContext(Dispatchers.IO) {
        if (journey.id == Journey.OTHER_TASKS_ID || journey.id == Journey.REPEATED_TASKS_ID) return@withContext
        queries.insertJourney(
            id = journey.id,
            name = journey.name,
            description = journey.description,
            createdAt = journey.createdAt,
            startDate = journey.startDate,
            deadlineDate = journey.deadlineDate
        )
    }

    override suspend fun updateJourneyStartDate(journeyId: String, startDate: Long) = withContext(Dispatchers.IO) {
        if (journeyId == Journey.OTHER_TASKS_ID || journeyId == Journey.REPEATED_TASKS_ID) return@withContext
        queries.updateJourneyStartDate(startDate, journeyId)
    }

    override suspend fun deleteJourney(id: String) = withContext(Dispatchers.IO) {
        if (id == Journey.OTHER_TASKS_ID || id == Journey.REPEATED_TASKS_ID) return@withContext
        queries.transaction {
            queries.deleteTasksByJourneyId(id)
            queries.deleteJourney(id)
        }
    }
}
