package com.kgameguy.statusscreen.model.day

data class FoodSuggestion(
    val name: String,
    val calories: Int,
    val lastDate: String,
)

object FoodSearch {
    const val MIN_QUERY_LENGTH = 2
    const val MAX_RESULTS = 8

    fun containsPattern(query: String): String {
        return "%" + escape(query) + "%"
    }

    fun escape(text: String): String {
        return text
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
    }
}
