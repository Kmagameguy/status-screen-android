package com.kgameguy.statusscreen.model.settings

data class Features(
    val calories: Boolean,
    val weight: Boolean,
    val bloodPressure: Boolean,
    val journal: Boolean,
    val tags: Boolean,
) {
    val allDisabled: Boolean
        get() {
            return !calories && !weight && !bloodPressure && !journal && !tags
        }
}
