package com.kgameguy.statusscreen.model.day

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

object CalendarMonth {
    fun cells(month: YearMonth, firstDayOfWeek: DayOfWeek): List<LocalDate?> {
        val first = month.atDay(1)
        val leading = (first.dayOfWeek.value - firstDayOfWeek.value + 7) % 7

        val cells = mutableListOf<LocalDate?>()
        repeat(leading) { cells.add(null) }
        for (day in 1..month.lengthOfMonth()) {
            cells.add(month.atDay(day))
        }
        while (cells.size % 7 != 0) {
            cells.add(null)
        }
        return cells
    }

    fun weekdays(firstDayOfWeek: DayOfWeek): List<DayOfWeek> {
        return (0 until 7).map { offset -> firstDayOfWeek.plus(offset.toLong()) }
    }
}
