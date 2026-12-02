package com.kgameguy.statusscreen.model.settings

data class RemoteSettings(
    val dailyCalorieGoal: Int?  = null,
    val timezone: String?       = null,
    val calories: Boolean?      = null,
    val weight: Boolean?        = null,
    val bloodPressure: Boolean? = null,
    val journal: Boolean?       = null,
    val tags: Boolean?          = null,
)
