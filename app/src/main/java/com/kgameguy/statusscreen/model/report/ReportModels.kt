package com.kgameguy.statusscreen.model.report

import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import com.kgameguy.statusscreen.model.entity.BpCategory
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.entity.JournalEntry
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.entity.WeightEntry

object ReportLimits {
    const val DEFAULT_RANGE_DAYS = 30
    const val MAX_RANGE_DAYS     = 366
}

data class ReportOptions(
    val calories: Boolean      = true,
    val weight: Boolean        = true,
    val bloodPressure: Boolean = true,
    val tags: Boolean          = true,
    val journal: Boolean       = false,
)

data class DayCalories(val date: String, val total: Int)

class ReportData(
    val dayCalories: List<DayCalories>             = emptyList(),
    val weights: List<WeightEntry>                 = emptyList(),
    val bloodPressures: List<BloodPressureReading> = emptyList(),
    val journals: List<JournalEntry>               = emptyList(),
    val dayTags: List<DayTag>                      = emptyList(),
    val tags: List<Tag>                            = emptyList(),
)

class CalorieSummary(
    val avgDaily: Int,
    val loggedDays: Int,
    val daysOver: Int,
    val daysAtOrUnder: Int,
    val highestDate: String,
    val highestTotal: Int,
)

class CalorieSection(val goal: Int, val summary: CalorieSummary?)

class WeightSection(val entries: List<WeightEntry>) {
    val first: WeightEntry?
        get() {
            return entries.firstOrNull()
        }

    val last: WeightEntry?
        get() {
            return entries.lastOrNull()
        }

    val changeTenths: Int?
        get() {
            if (entries.size < 2) {
                return null
            }
            return entries.last().tenths - entries.first().tenths
        }

    val minTenths: Int?
        get() {
            return entries.minOfOrNull { entry -> entry.tenths }
        }

    val maxTenths: Int?
        get() {
            return entries.maxOfOrNull { entry -> entry.tenths }
        }
}

class BpAverage(val systolic: Int, val diastolic: Int) {
    val label: String
        get() {
            return "$systolic/$diastolic"
        }
}

class CategoryShare(val category: BpCategory, val count: Int, val percentage: Int)

class BloodPressureSection(
    val count: Int,
    val average: BpAverage?,
    val mostSevere: BloodPressureReading?,
    val leastSevere: BloodPressureReading?,
    val distribution: List<CategoryShare>,
)

class TagSummary(val name: String, val dates: List<String>) {
    val days: Int
        get() {
            return dates.size
        }
}

class JournalLine(val date: String, val note: String, val tags: List<String>)

class Report(
    val range: ResolvedRange,
    val daysLogged: Int,
    val isBlank: Boolean,
    val calories: CalorieSection?,
    val weight: WeightSection?,
    val bloodPressure: BloodPressureSection?,
    val tags: List<TagSummary>?,
    val journal: List<JournalLine>?,
)
