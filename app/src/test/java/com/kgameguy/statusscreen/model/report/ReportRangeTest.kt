package com.kgameguy.statusscreen.model.report

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReportRangeTest {
    private val today = LocalDate.of(2026, 6, 10)

    @Test
    fun `a report defaults to the last 30 days ending today`() {
        val range = ReportRange.resolve(null, null, today)

        assertEquals(today, range.end)
        assertEquals(today.minusDays(29), range.start)
        assertEquals(30, range.dayCount)
    }

    @Test
    fun `a reversed range is swapped`() {
        val range = ReportRange.resolve(LocalDate.of(2026, 6, 10), LocalDate.of(2026, 5, 20), today)

        assertEquals(LocalDate.of(2026, 5, 20), range.start)
        assertEquals(LocalDate.of(2026, 6, 10), range.end)
    }

    @Test
    fun `a future end date is clamped to today`() {
        val range = ReportRange.resolve(today.minusDays(5), today.plusDays(7), today)

        assertEquals(today, range.end)
    }

    @Test
    fun `a range entirely in the future collapses to today`() {
        val range = ReportRange.resolve(today.plusDays(3), today.plusDays(7), today)

        assertEquals(today, range.start)
        assertEquals(today, range.end)
    }

    @Test
    fun `a range longer than the limit is cut to the most recent days and flagged`() {
        val range = ReportRange.resolve(LocalDate.of(2020, 1, 1), today, today)

        assertTrue(range.truncated)
        assertEquals(ReportLimits.MAX_RANGE_DAYS, range.dayCount)
        assertEquals(today, range.end)
    }

    @Test
    fun `a range within the limit is not flagged`() {
        assertFalse(ReportRange.lastDays(365, today).truncated)
    }
}
