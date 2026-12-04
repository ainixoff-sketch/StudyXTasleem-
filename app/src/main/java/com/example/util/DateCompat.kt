package com.example.util

import java.util.Calendar
import java.util.TimeZone

/**
 * API-24-compatible local date helpers replacing java.time.LocalDate
 * so Android 7.0/7.1 devices (minSdk = 24) work without core library desugaring.
 */
object DateCompat {
    private const val MILLIS_PER_DAY = 86_400_000L

    fun todayEpochDay(): Long {
        val local = Calendar.getInstance()
        val utcMidnight = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }
        return utcMidnight.timeInMillis / MILLIS_PER_DAY
    }

    fun epochDayPlusDays(days: Long): Long = todayEpochDay() + days

    /** Returns 0 for Monday through 6 for Sunday. */
    fun todayDayOfWeekIndex(): Int {
        val dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        return when (dow) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }
}
