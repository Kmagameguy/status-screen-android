package com.kgameguy.statusscreen.testing

import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.entity.JournalEntry
import com.kgameguy.statusscreen.model.entity.SyncRecord
import com.kgameguy.statusscreen.model.sync.SyncType
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.entity.WeightEntry

class SamplePair(val original: SyncRecord, val changed: SyncRecord)

object Samples {
    val byType: Map<String, SamplePair> = mapOf(
        SyncType.TAG to SamplePair(
            Tag("t1", "Migraine", 1_000L),
            Tag("t1", "Headache", 2_000L),
        ),
        SyncType.FOOD to SamplePair(
            FoodEntry("f1", "Toast", 90, "2026-11-05", 1_000L),
            FoodEntry("f1", "Toast", 120, "2026-11-05", 2_000L),
        ),
        SyncType.WEIGHT to SamplePair(
            WeightEntry("w1", 2000, "2026-11-05", 1_000L),
            WeightEntry("w1", 1950, "2026-11-05", 2_000L),
        ),
        SyncType.BLOOD_PRESSURE to SamplePair(
            BloodPressureReading("b1", 120, 80, "2026-11-05", 1_000L),
            BloodPressureReading("b1", 130, 85, "2026-11-05", 2_000L),
        ),
        SyncType.JOURNAL to SamplePair(
            JournalEntry("j1", "Fine day", "2026-11-05", 1_000L),
            JournalEntry("j1", "Long day", "2026-11-05", 2_000L),
        ),
        SyncType.DAY_TAG to SamplePair(
            DayTag("d1", "t1", "2026-11-05", 1_000L),
            DayTag("d1", "t1", "2026-11-06", 2_000L),
        ),
    )
}
