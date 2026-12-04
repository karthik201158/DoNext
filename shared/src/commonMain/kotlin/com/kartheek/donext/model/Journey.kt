package com.kartheek.donext.model

data class Journey(
    val id: String,
    val name: String,
    val description: String? = null,
    val createdAt: Long
) {
    companion object {
        const val OTHER_TASKS_ID = "other_tasks"
        const val OTHER_TASKS_NAME = "Other Tasks"
        
        val OTHER_TASKS = Journey(
            id = OTHER_TASKS_ID,
            name = OTHER_TASKS_NAME,
            description = null,
            createdAt = 0L
        )
    }
}
