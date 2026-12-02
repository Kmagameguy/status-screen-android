package com.kgameguy.statusscreen.model.day

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class CalendarMonthTest {
    private val november = YearMonth.of(2026, 11)

    @Test
    fun `a month starting on the first weekday has no leading blanks`() {
        val cells = CalendarMonth.cells(november, DayOfWeek.SUNDAY)

        assertEquals(LocalDate.of(2026, 11, 1), cells.first())
    }

    @Test
    fun `blanks before the first day push it under the right weekday`() {
        val cells = CalendarMonth.cells(november, DayOfWeek.MONDAY)

        assertEquals(List(6) { null }, cells.take(6))
        assertEquals(LocalDate.of(2026, 11, 1), cells[6])
    }

    @Test
    fun `the grid is always whole weeks`() {
        for (firstDay in DayOfWeek.values()) {
            for (month in 1..12) {
                val cells = CalendarMonth.cells(YearMonth.of(2026, month), firstDay)

                assertEquals("$firstDay $month", 0, cells.size % 7)
            }
        }
    }

    @Test
    fun `every day of the month appears once, in order`() {
        val days = CalendarMonth.cells(november, DayOfWeek.SUNDAY).filterNotNull()

        assertEquals((1..30).map { day -> LocalDate.of(2026, 11, day) }, days)
    }

    @Test
    fun `trailing cells after the last day are blank`() {
        val cells = CalendarMonth.cells(november, DayOfWeek.SUNDAY)

        assertEquals(35, cells.size)
        assertEquals(LocalDate.of(2026, 11, 30), cells[29])
        assertNull(cells[30])
    }

    @Test
    fun `a four week month fits exactly`() {
        assertEquals(28, CalendarMonth.cells(YearMonth.of(2026, 2), DayOfWeek.SUNDAY).size)
    }

    @Test
    fun `weekdays start from the chosen first day and wrap around`() {
        assertEquals(
            listOf(
                DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY,
                DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
            ),
            CalendarMonth.weekdays(DayOfWeek.WEDNESDAY),
        )
    }
}
