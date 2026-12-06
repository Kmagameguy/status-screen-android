package com.kgameguy.statusscreen.model.day

import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.entity.JournalEntry
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.entity.WeightEntry

data class DayData(
    val foods: List<FoodEntry>                   = emptyList(),
    val weight: WeightEntry?                     = null,
    val bloodPressure: BloodPressureReading?     = null,
    val journal: JournalEntry?                   = null,
    val tags: List<Tag>                          = emptyList(),
    val dayTags: List<DayTag>                    = emptyList(),
    val lastWeight: WeightEntry?                 = null,
    val lastBloodPressure: BloodPressureReading? = null,
)
