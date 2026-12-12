package com.kartheek.donext.domain

import com.kartheek.donext.model.Priority
import com.kartheek.donext.model.Task
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MyDayTaskFilterTest {

    private val todayIso = "2025-02-23"

    private fun createTask(
        id: String = "1",
        title: String = "Test Task",
        scheduledDate: String? = null,
        isIncludedInToday: Boolean = true,
        isCompleted: Boolean = false
    ) = Task(
        id = id,
        title = title,
        description = null,
        journeyId = "other_tasks",
        scheduledDate = scheduledDate,
        scheduledTime = null,
        isIncludedInToday = isIncludedInToday,
        isCompleted = isCompleted,
        createdAt = 1000L,
        updatedAt = 1000L,
        priority = Priority.HIGH
    )

    @Test
    fun futureTask_isNotEligible() {
        val task = createTask(scheduledDate = "2025-02-25")
        assertFalse(MyDayTaskFilter.isTaskEligibleForMyDay(task, todayIso))
    }

    @Test
    fun futureTask_becomesEligibleWhenDateArrives() {
        val task = createTask(scheduledDate = "2025-02-24")
        // Before deadline (2025-02-23)
        assertFalse(MyDayTaskFilter.isTaskEligibleForMyDay(task, "2025-02-23"))
        // On deadline date (2025-02-24)
        assertTrue(MyDayTaskFilter.isTaskEligibleForMyDay(task, "2025-02-24"))
        // After deadline date / overdue (2025-02-25)
        assertTrue(MyDayTaskFilter.isTaskEligibleForMyDay(task, "2025-02-25"))
    }

    @Test
    fun todayTask_isEligible() {
        val task = createTask(scheduledDate = todayIso)
        assertTrue(MyDayTaskFilter.isTaskEligibleForMyDay(task, todayIso))
    }

    @Test
    fun overdueIncompleteTask_isEligible() {
        val task = createTask(scheduledDate = "2025-02-20", isCompleted = false)
        assertTrue(MyDayTaskFilter.isTaskEligibleForMyDay(task, todayIso))
    }

    @Test
    fun overdueCompletedTask_isEligible() {
        val task = createTask(scheduledDate = "2025-02-20", isCompleted = true, isIncludedInToday = false)
        assertTrue(MyDayTaskFilter.isTaskEligibleForMyDay(task, todayIso))
    }

    @Test
    fun taskWithoutDate_includedInToday_isEligible() {
        val task = createTask(scheduledDate = null, isIncludedInToday = true)
        assertTrue(MyDayTaskFilter.isTaskEligibleForMyDay(task, todayIso))
    }

    @Test
    fun taskWithoutDate_notIncludedInToday_isNotEligible() {
        val task = createTask(scheduledDate = null, isIncludedInToday = false)
        assertFalse(MyDayTaskFilter.isTaskEligibleForMyDay(task, todayIso))
    }

    @Test
    fun calculateOverdueDays_returnsCorrectDifference() {
        assertEquals(1L, MyDayTaskFilter.calculateOverdueDays("2025-02-22", todayIso))
        assertEquals(5L, MyDayTaskFilter.calculateOverdueDays("2025-02-18", todayIso))
        assertEquals(0L, MyDayTaskFilter.calculateOverdueDays(todayIso, todayIso))
        assertEquals(0L, MyDayTaskFilter.calculateOverdueDays("2025-02-24", todayIso))
    }

    @Test
    fun calculateOverdueText_returnsFormattedString() {
        val task1 = createTask(scheduledDate = "2025-02-22", isCompleted = false)
        assertEquals("Overdue by 1 day", MyDayTaskFilter.calculateOverdueText(task1, todayIso))

        val task2 = createTask(scheduledDate = "2025-02-20", isCompleted = false)
        assertEquals("Overdue by 3 days", MyDayTaskFilter.calculateOverdueText(task2, todayIso))

        val taskCompleted = createTask(scheduledDate = "2025-02-20", isCompleted = true)
        assertNull(MyDayTaskFilter.calculateOverdueText(taskCompleted, todayIso))
    }
}
