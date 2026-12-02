package com.kgameguy.statusscreen.model.day

import com.kgameguy.statusscreen.model.settings.Features

class LoggedDates(
    val calories: Set<String>      = emptySet(),
    val weight: Set<String>        = emptySet(),
    val bloodPressure: Set<String> = emptySet(),
    val journal: Set<String>       = emptySet(),
    val tags: Set<String>          = emptySet(),
) {
    fun forFeatures(features: Features): Set<String> {
        val dates = mutableSetOf<String>()
        if (features.calories) {
            dates.addAll(calories)
        }
        if (features.weight) {
            dates.addAll(weight)
        }
        if (features.bloodPressure) {
            dates.addAll(bloodPressure)
        }
        if (features.journal) {
            dates.addAll(journal)
        }
        if (features.tags) {
            dates.addAll(tags)
        }
        return dates
    }
}
