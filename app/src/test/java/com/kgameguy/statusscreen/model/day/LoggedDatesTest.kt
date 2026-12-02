package com.kgameguy.statusscreen.model.day

import com.kgameguy.statusscreen.model.settings.Features
import org.junit.Assert.assertEquals
import org.junit.Test

class LoggedDatesTest {
    private val logged = LoggedDates(
        calories      = setOf("2026-11-01"),
        weight        = setOf("2026-11-02"),
        bloodPressure = setOf("2026-11-03"),
        journal       = setOf("2026-11-04"),
        tags          = setOf("2026-11-05", "2026-11-01"),
    )

    @Test
    fun `with every feature on, every date counts once`() {
        val all = Features(calories = true, weight = true, bloodPressure = true, journal = true, tags = true)

        assertEquals(
            setOf("2026-11-01", "2026-11-02", "2026-11-03", "2026-11-04", "2026-11-05"),
            logged.forFeatures(all),
        )
    }

    @Test
    fun `dates that only a turned-off feature has are left out`() {
        val noWeightOrJournal = Features(calories = true, weight = false, bloodPressure = true, journal = false, tags = true)

        assertEquals(
            setOf("2026-11-01", "2026-11-03", "2026-11-05"),
            logged.forFeatures(noWeightOrJournal),
        )
    }

    @Test
    fun `with every feature off nothing counts`() {
        val none = Features(calories = false, weight = false, bloodPressure = false, journal = false, tags = false)

        assertEquals(emptySet<String>(), logged.forFeatures(none))
    }
}
