package com.kartheek.donext.utils

expect object DateUtils {
    fun getCurrentDateIso(): String
    fun getCurrentTimeMillis(): Long
}
