package com.kartheek.donext.model

data class Journey(
    val id: String,
    val name: String,
    val description: String? = null,
    val createdAt: Long,
    val startDate: Long? = null,
    val deadlineDate: Long? = null
) {
    companion object {
        const val OTHER_TASKS_ID = "other_tasks"
        const val OTHER_TASKS_NAME = "Other Tasks"

        const val REPEATED_TASKS_ID = "repeated_tasks"
        const val REPEATED_TASKS_NAME = "Repeated Tasks"
        
        val OTHER_TASKS = Journey(
            id = OTHER_TASKS_ID,
            name = OTHER_TASKS_NAME,
            description = null,
            createdAt = 0L
        )

        val REPEATED_TASKS = Journey(
            id = REPEATED_TASKS_ID,
            name = REPEATED_TASKS_NAME,
            description = null,
            createdAt = 1L
        )
    }
}
