package com.kgameguy.statusscreen.model.day

import com.kgameguy.statusscreen.model.format.Limits
import org.junit.Assert.assertEquals
import org.junit.Test

class TagNameTest {

    @Test
    fun `a name is cleaned up and accepted`() {
        assertEquals(TagName.Check.Valid("Bad Headache"), TagName.check("  Bad    Headache "))
    }

    @Test
    fun `blank input is refused`() {
        assertEquals(TagName.Check.Blank, TagName.check(""))
        assertEquals(TagName.Check.Blank, TagName.check(" \t\n "))
    }

    @Test
    fun `the longest allowed name is accepted and one more character is refused`() {
        val longest = "x".repeat(Limits.MAX_TAG_NAME_LENGTH)

        assertEquals(TagName.Check.Valid(longest), TagName.check(longest))
        assertEquals(
            TagName.Check.TooLong(Limits.MAX_TAG_NAME_LENGTH),
            TagName.check(longest + "x"),
        )
    }

    @Test
    fun `length is measured after whitespace is collapsed`() {
        val padded = "  " + "x".repeat(Limits.MAX_TAG_NAME_LENGTH) + "   "

        assertEquals(TagName.Check.Valid("x".repeat(Limits.MAX_TAG_NAME_LENGTH)), TagName.check(padded))
    }
}
