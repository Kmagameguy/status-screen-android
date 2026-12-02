package com.kgameguy.statusscreen.model.day

import org.junit.Assert.assertEquals
import org.junit.Test

class FoodSearchTest {

    @Test
    fun `a search pattern matches the text anywhere in a name`() {
        assertEquals("%tuna%", FoodSearch.containsPattern("tuna"))
    }

    @Test
    fun `wildcard characters typed by the user match themselves`() {
        assertEquals("%100\\%%", FoodSearch.containsPattern("100%"))
        assertEquals("%a\\_b%", FoodSearch.containsPattern("a_b"))
        assertEquals("%a\\\\b%", FoodSearch.containsPattern("a\\b"))
    }
}
