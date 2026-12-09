package com.kartheek.donext.utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter

actual object DateUtils {
    actual fun getCurrentDateIso(): String {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    actual fun getCurrentTimeMillis(): Long {
        return System.currentTimeMillis()
    }
}
