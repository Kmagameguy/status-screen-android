package com.kgameguy.statusscreen.model.entity

import org.junit.Assert.assertEquals
import org.junit.Test

class BloodPressureReadingTest {

    private fun category(systolic: Int, diastolic: Int): BpCategory {
        return BloodPressureReading("b", systolic, diastolic, "2026-11-05", 0).category
    }

    @Test
    fun `blood pressure categories match the server's thresholds`() {
        assertEquals(BpCategory.NORMAL, category(119, 79))
        assertEquals(BpCategory.ELEVATED, category(120, 79))
        assertEquals(BpCategory.ELEVATED, category(129, 79))
        assertEquals(BpCategory.STAGE_ONE, category(130, 79))
        assertEquals(BpCategory.STAGE_ONE, category(129, 80))
        assertEquals(BpCategory.STAGE_ONE, category(130, 80))
        assertEquals(BpCategory.STAGE_TWO, category(140, 79))
        assertEquals(BpCategory.STAGE_TWO, category(119, 90))
        assertEquals(BpCategory.STAGE_TWO, category(140, 90))
    }

    @Test
    fun `either number alone can push a reading into a higher category`() {
        assertEquals(BpCategory.STAGE_ONE, category(110, 85))
        assertEquals(BpCategory.STAGE_TWO, category(110, 95))
    }

    @Test
    fun `a blood pressure label is systolic over diastolic`() {
        assertEquals("120/80", BloodPressureReading("b", 120, 80, "2026-11-05", 0).label)
    }
}
