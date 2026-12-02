package com.kgameguy.statusscreen.model.entity

import org.junit.Assert.assertEquals
import org.junit.Test

class WeightEntryTest {

    @Test
    fun `a weight label always shows one decimal place`() {
        assertEquals("245.5", WeightEntry("w", 2455, "2026-11-05", 0).label)
        assertEquals("0.5", WeightEntry("w", 5, "2026-11-05", 0).label)
        assertEquals("100.0", WeightEntry("w", 1000, "2026-11-05", 0).label)
    }
}
