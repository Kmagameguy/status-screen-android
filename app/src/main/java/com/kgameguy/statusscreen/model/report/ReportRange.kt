package com.kgameguy.statusscreen.model.report

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class ResolvedRange(val start: LocalDate, val end: LocalDate, val truncated: Boolean) {
    val dayCount: Int
        get() {
            return (ChronoUnit.DAYS.between(start, end) + 1).toInt()
        }
}

object ReportRange {

    fun resolve(requestedStart: LocalDate?, requestedEnd: LocalDate?, today: LocalDate): ResolvedRange {
        var end = requestedEnd ?: today
        var start = requestedStart ?: end.minusDays((ReportLimits.DEFAULT_RANGE_DAYS - 1).toLong())

        if (start.isAfter(end)) {
            val swap = start
            start = end
            end = swap
        }
        if (end.isAfter(today)) {
            end = today
        }
        if (start.isAfter(end)) {
            start = end
        }

        val earliest = end.minusDays((ReportLimits.MAX_RANGE_DAYS - 1).toLong())
        var truncated = false
        if (start.isBefore(earliest)) {
            start = earliest
            truncated = true
        }
        return ResolvedRange(start, end, truncated)
    }

    fun lastDays(days: Int, today: LocalDate): ResolvedRange {
        return resolve(today.minusDays((days - 1).toLong()), today, today)
    }
}
