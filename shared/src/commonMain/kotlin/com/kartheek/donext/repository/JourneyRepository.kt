package com.kartheek.donext.repository

import com.kartheek.donext.model.Journey
import com.kartheek.donext.shared.db.DoNextDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

interface JourneyRepository {
    fun getAllJourneys(): Flow<List<Journey>>
    fun getJourneyById(id: String): Flow<Journey?>
    suspend fun insertJourney(journey: Journey)
    suspend fun deleteJourney(id: String)
}

class JourneyRepositoryImpl(
    private val database: DoNextDatabase
) : JourneyRepository {

    private val queries = database.doNextDatabaseQueries

    override fun getAllJourneys(): Flow<List<Journey>> = flow {
        val dbJourneys = queries.selectAllJourneys().executeAsList().map { dbJourney ->
            Journey(
                id = dbJourney.id,
                name = dbJourney.name,
                description = dbJourney.description,
                createdAt = dbJourney.createdAt
            )
        }
        val journeys = if (dbJourneys.none { it.id == Journey.OTHER_TASKS_ID }) {
            listOf(Journey.OTHER_TASKS) + dbJourneys
        } else {
            dbJourneys
        }
        emit(journeys)
    }.flowOn(Dispatchers.IO)

    override fun getJourneyById(id: String): Flow<Journey?> = flow {
        if (id == Journey.OTHER_TASKS_ID) {
            emit(Journey.OTHER_TASKS)
            return@flow
        }
        val dbJourney = queries.selectJourneyById(id).executeAsOneOrNull()
        val journey = dbJourney?.let {
            Journey(
                id = it.id,
                name = it.name,
                description = it.description,
                createdAt = it.createdAt
            )
        }
        emit(journey)
    }.flowOn(Dispatchers.IO)

    override suspend fun insertJourney(journey: Journey) = withContext(Dispatchers.IO) {
        queries.insertJourney(
            id = journey.id,
            name = journey.name,
            description = journey.description,
            createdAt = journey.createdAt
        )
    }

    override suspend fun deleteJourney(id: String) = withContext(Dispatchers.IO) {
        if (id == Journey.OTHER_TASKS_ID) return@withContext
        queries.transaction {
            queries.deleteTasksByJourneyId(id)
            queries.deleteJourney(id)
        }
    }
}
