package com.kgameguy.statusscreen.data.repository

import com.kgameguy.statusscreen.data.local.dao.BloodPressureDao
import com.kgameguy.statusscreen.data.local.dao.FoodDao
import com.kgameguy.statusscreen.data.local.dao.JournalDao
import com.kgameguy.statusscreen.data.local.dao.TagDao
import com.kgameguy.statusscreen.data.local.dao.WeightDao
import com.kgameguy.statusscreen.model.day.LoggedDates
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

interface CalendarRepository {
    fun observeLoggedDates(start: LocalDate, end: LocalDate): Flow<LoggedDates>
}

class RoomCalendarRepository(
    private val foods: FoodDao,
    private val weights: WeightDao,
    private val bloodPressures: BloodPressureDao,
    private val journals: JournalDao,
    private val tags: TagDao,
) : CalendarRepository {

    override fun observeLoggedDates(start: LocalDate, end: LocalDate): Flow<LoggedDates> {
        val from = start.toString()
        val to = end.toString()

        return combine(
            foods.observeDatesBetween(from, to),
            weights.observeDatesBetween(from, to),
            bloodPressures.observeDatesBetween(from, to),
            journals.observeDatesBetween(from, to),
            tags.observeDayTagDatesBetween(from, to),
        ) { calorieDates, weightDates, bloodPressureDates, journalDates, tagDates ->
            LoggedDates(
                calories      = calorieDates.toSet(),
                weight        = weightDates.toSet(),
                bloodPressure = bloodPressureDates.toSet(),
                journal       = journalDates.toSet(),
                tags          = tagDates.toSet(),
            )
        }
    }
}
