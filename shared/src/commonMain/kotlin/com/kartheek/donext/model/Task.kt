package com.kartheek.donext.model

enum class Priority { HIGH, MEDIUM, LOW }

enum class RepeatFrequency { NONE, DAILY, WEEKLY, MONTHLY }

data class Task(
    val id: String,
    val title: String,
    val description: String? = null,
    val journeyId: String = Journey.OTHER_TASKS_ID,
    val scheduledDate: String? = null,
    val scheduledTime: String? = null,
    val isIncludedInToday: Boolean = true,
    val isCompleted: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val priority: Priority? = null,
    val repeatFrequency: RepeatFrequency? = RepeatFrequency.NONE
)
