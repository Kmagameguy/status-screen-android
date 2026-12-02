package com.kgameguy.statusscreen.model.format

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattingTest {

    @Test
    fun `weights format with a sign and one decimal`() {
        assertEquals("-2.5", formatTenths(-25))
        assertEquals("0.5", formatTenths(5))
        assertEquals("+2.5", formatSignedTenths(25))
        assertEquals("0.0", formatSignedTenths(0))
        assertEquals("-2.5", formatSignedTenths(-25))
    }
}
