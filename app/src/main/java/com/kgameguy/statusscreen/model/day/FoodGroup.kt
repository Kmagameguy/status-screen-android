package com.kgameguy.statusscreen.model.day

import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.format.squish

class FoodGroup(val key: String, val name: String, val entries: List<FoodEntry>) {

    val totalCalories: Int
        get() {
            return entries.sumOf { entry -> entry.calories }
        }

    val isRolledUp: Boolean
        get() {
            return entries.size > 1
        }
}

object FoodGroups {

    fun keyOf(name: String): String {
        return squish(name).lowercase()
    }

    fun group(foods: List<FoodEntry>): List<FoodGroup> {
        val byKey = LinkedHashMap<String, MutableList<FoodEntry>>()
        for (food in foods) {
            byKey.getOrPut(keyOf(food.name)) { mutableListOf() }.add(food)
        }

        return byKey.map { (key, entries) ->
            FoodGroup(key = key, name = squish(entries.first().name), entries = entries)
        }
    }
}
