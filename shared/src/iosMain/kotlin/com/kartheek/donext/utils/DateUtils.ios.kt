package com.kartheek.donext.utils

import platform.Foundation.NSDate
import platform.Foundation.NSISO8601DateFormatter
import platform.Foundation.date
import platform.Foundation.timeIntervalSince1970

actual object DateUtils {
    actual fun getCurrentDateIso(): String {
        val formatter = NSISO8601DateFormatter()
        formatter.formatOptions = platform.Foundation.NSISO8601DateFormatWithFullDate
        return formatter.stringFromDate(NSDate.date())
    }

    actual fun getCurrentTimeMillis(): Long {
        return (NSDate.date().timeIntervalSince1970 * 1000).toLong()
    }
}
