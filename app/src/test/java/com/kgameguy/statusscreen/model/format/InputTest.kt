package com.kgameguy.statusscreen.model.format

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InputTest {

    @Test
    fun `a typed weight becomes integer tenths, rounding half up`() {
        assertEquals(1824, parseTenths("182.4"))
        assertEquals(1824, parseTenths("182.44"))
        assertEquals(1825, parseTenths("182.45"))
        assertEquals(1820, parseTenths("182"))
    }

    @Test
    fun `a decimal comma works, as many keyboards produce it`() {
        assertEquals(1824, parseTenths("182,4"))
    }

    @Test
    fun `surrounding whitespace is ignored`() {
        assertEquals(1824, parseTenths("  182.4  "))
    }

    @Test
    fun `junk, zero and negatives are refused`() {
        for (bad in listOf("", "  ", "abc", "182.4.5", "0", "0.0", "-5", "NaN")) {
            assertNull("'$bad' should be refused", parseTenths(bad))
        }
    }

    @Test
    fun `the largest weight the server stores is accepted and one more is refused`() {
        assertEquals(9999, parseTenths("999.9"))
        assertNull(parseTenths("1000"))
        assertNull(parseTenths("1e3"))
    }

    @Test
    fun `squish trims the ends and collapses inner runs of whitespace`() {
        assertEquals("Tuna Sandwich", squish("  Tuna   Sandwich  "))
        assertEquals("a b c", squish("a\tb\n\nc"))
    }

    @Test
    fun `squish leaves a clean name alone and turns blank input into an empty string`() {
        assertEquals("Migraine", squish("Migraine"))
        assertEquals("", squish("   \t\n "))
        assertEquals("", squish(""))
    }
}
