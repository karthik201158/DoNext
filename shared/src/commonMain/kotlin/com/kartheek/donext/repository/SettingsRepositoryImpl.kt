package com.kartheek.donext.repository

import com.kartheek.donext.shared.db.DoNextDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsRepositoryImpl(
    private val database: DoNextDatabase,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) : SettingsRepository {

    private val dbQueries = database.doNextDatabaseQueries

    private val _motivationalHeadline = MutableStateFlow(SettingsRepository.DEFAULT_MOTIVATIONAL_HEADLINE)
    override val motivationalHeadline: StateFlow<String> = _motivationalHeadline.asStateFlow()

    private val _overdueNotificationTime = MutableStateFlow(SettingsRepository.DEFAULT_OVERDUE_NOTIFICATION_TIME)
    override val overdueNotificationTime: StateFlow<String> = _overdueNotificationTime.asStateFlow()

    init {
        scope.launch {
            loadMotivationalHeadline()
            loadOverdueNotificationTime()
        }
    }

    private suspend fun loadMotivationalHeadline() {
        withContext(Dispatchers.Default) {
            val stored = dbQueries.getSetting(SettingsRepository.KEY_MOTIVATIONAL_HEADLINE).executeAsOneOrNull()
            val text = if (!stored.isNullOrBlank()) stored else SettingsRepository.DEFAULT_MOTIVATIONAL_HEADLINE
            _motivationalHeadline.value = text
        }
    }

    private suspend fun loadOverdueNotificationTime() {
        withContext(Dispatchers.Default) {
            val stored = dbQueries.getSetting(SettingsRepository.KEY_OVERDUE_NOTIFICATION_TIME).executeAsOneOrNull()
            val text = if (!stored.isNullOrBlank()) stored else SettingsRepository.DEFAULT_OVERDUE_NOTIFICATION_TIME
            _overdueNotificationTime.value = text
        }
    }

    override suspend fun getMotivationalHeadline(): String {
        return withContext(Dispatchers.Default) {
            val stored = dbQueries.getSetting(SettingsRepository.KEY_MOTIVATIONAL_HEADLINE).executeAsOneOrNull()
            if (!stored.isNullOrBlank()) stored else SettingsRepository.DEFAULT_MOTIVATIONAL_HEADLINE
        }
    }

    override suspend fun setMotivationalHeadline(headline: String) {
        withContext(Dispatchers.Default) {
            val trimmed = headline.trim()
            val textToSave = if (trimmed.isNotBlank()) trimmed else SettingsRepository.DEFAULT_MOTIVATIONAL_HEADLINE
            dbQueries.setSetting(SettingsRepository.KEY_MOTIVATIONAL_HEADLINE, textToSave)
            _motivationalHeadline.value = textToSave
        }
    }

    override suspend fun resetMotivationalHeadline() {
        withContext(Dispatchers.Default) {
            dbQueries.setSetting(SettingsRepository.KEY_MOTIVATIONAL_HEADLINE, SettingsRepository.DEFAULT_MOTIVATIONAL_HEADLINE)
            _motivationalHeadline.value = SettingsRepository.DEFAULT_MOTIVATIONAL_HEADLINE
        }
    }

    override suspend fun getOverdueNotificationTime(): String {
        return withContext(Dispatchers.Default) {
            val stored = dbQueries.getSetting(SettingsRepository.KEY_OVERDUE_NOTIFICATION_TIME).executeAsOneOrNull()
            if (!stored.isNullOrBlank()) stored else SettingsRepository.DEFAULT_OVERDUE_NOTIFICATION_TIME
        }
    }

    override suspend fun setOverdueNotificationTime(time: String) {
        withContext(Dispatchers.Default) {
            val trimmed = time.trim()
            val timeToSave = if (trimmed.isNotBlank()) trimmed else SettingsRepository.DEFAULT_OVERDUE_NOTIFICATION_TIME
            dbQueries.setSetting(SettingsRepository.KEY_OVERDUE_NOTIFICATION_TIME, timeToSave)
            _overdueNotificationTime.value = timeToSave
        }
    }
}
