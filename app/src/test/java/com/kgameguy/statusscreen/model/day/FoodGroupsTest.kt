package com.kgameguy.statusscreen.model.day

import com.kgameguy.statusscreen.model.entity.FoodEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodGroupsTest {

    private fun food(uuid: String, name: String, calories: Int): FoodEntry {
        return FoodEntry(uuid, name, calories, "2026-11-05", 0L)
    }

    @Test
    fun `the same food logged twice becomes one group with the summed calories`() {
        val groups = FoodGroups.group(listOf(food("a", "Toast", 90), food("b", "Toast", 110)))

        val group = groups.single()
        assertTrue(group.isRolledUp)
        assertEquals(200, group.totalCalories)
        assertEquals(listOf("a", "b"), group.entries.map { entry -> entry.uuid })
    }

    @Test
    fun `a food logged once stays a plain row`() {
        val group = FoodGroups.group(listOf(food("a", "Toast", 90))).single()

        assertFalse(group.isRolledUp)
        assertEquals(90, group.totalCalories)
    }

    @Test
    fun `names match ignoring case and extra whitespace, and the first spelling is shown`() {
        val groups = FoodGroups.group(
            listOf(food("a", "Chicken Sandwich", 450), food("b", "  chicken   sandwich ", 450)),
        )

        assertEquals(1, groups.size)
        assertEquals("Chicken Sandwich", groups.single().name)
    }

    @Test
    fun `different foods stay separate and keep the order they were first logged`() {
        val groups = FoodGroups.group(
            listOf(
                food("a", "Toast", 90),
                food("b", "Eggs", 140),
                food("c", "Toast", 90),
                food("d", "Coffee", 5),
            ),
        )

        assertEquals(listOf("Toast", "Eggs", "Coffee"), groups.map { group -> group.name })
        assertEquals(listOf(2, 1, 1), groups.map { group -> group.entries.size })
        assertEquals(180, groups.first().totalCalories)
    }

    @Test
    fun `the group totals add up to the day total`() {
        val foods = listOf(food("a", "Toast", 90), food("b", "Eggs", 140), food("c", "Toast", 110))

        val total = FoodGroups.group(foods).sumOf { group -> group.totalCalories }

        assertEquals(foods.sumOf { entry -> entry.calories }, total)
    }

    @Test
    fun `no foods gives no groups`() {
        assertTrue(FoodGroups.group(emptyList()).isEmpty())
    }
}
