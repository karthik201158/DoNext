package com.kartheek.donext.repository

import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val motivationalHeadline: StateFlow<String>
    val overdueNotificationTime: StateFlow<String>

    suspend fun getMotivationalHeadline(): String
    suspend fun setMotivationalHeadline(headline: String)
    suspend fun resetMotivationalHeadline()

    suspend fun getOverdueNotificationTime(): String
    suspend fun setOverdueNotificationTime(time: String)

    companion object {
        const val KEY_MOTIVATIONAL_HEADLINE = "motivational_headline"
        const val DEFAULT_MOTIVATIONAL_HEADLINE = "Complete 1% every day without questioning, you will see the results"

        const val KEY_OVERDUE_NOTIFICATION_TIME = "overdue_notification_time"
        const val DEFAULT_OVERDUE_NOTIFICATION_TIME = "06:00 PM"
    }
}
