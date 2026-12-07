package com.kartheek.donext.domain

import com.kartheek.donext.model.Task

object MyDayTaskFilter {

    fun isTaskEligibleForMyDay(task: Task, todayIso: String): Boolean {
        val date = task.scheduledDate
        if (!date.isNullOrBlank()) {
            if (date > todayIso) {
                // Rule 1: Do not display Tasks with future deadline dates.
                return false
            }
            // Tasks with deadline today or past (overdue) stay visible in My Day whether incomplete or completed.
            return true
        }
        return task.isIncludedInToday
    }

    fun calculateOverdueDays(taskDateIso: String?, todayIso: String): Long {
        if (taskDateIso.isNullOrBlank()) return 0L
        if (taskDateIso >= todayIso) return 0L
        return try {
            val parts1 = taskDateIso.split("-")
            val parts2 = todayIso.split("-")
            if ((parts1.size != 3) || (parts2.size != 3)) return 0L
            val days1 = toEpochDays(parts1[0].toInt(), parts1[1].toInt(), parts1[2].toInt())
            val days2 = toEpochDays(parts2[0].toInt(), parts2[1].toInt(), parts2[2].toInt())
            (days2 - days1).coerceAtLeast(0L)
        } catch (_: Exception) {
            0L
        }
    }

    fun calculateOverdueText(task: Task, todayIso: String): String? {
        if (task.isCompleted) return null
        val days = calculateOverdueDays(task.scheduledDate, todayIso)
        return if (days > 0L) {
            if (days == 1L) "Overdue by 1 day" else "Overdue by $days days"
        } else {
            null
        }
    }

    private fun toEpochDays(year: Int, month: Int, day: Int): Long {
        var y = year.toLong()
        var m = month.toLong()
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val doy = (153 * (m - 3) + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }
}
