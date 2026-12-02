package com.kgameguy.statusscreen.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.entity.JournalEntry
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.entity.WeightEntry
import com.kgameguy.statusscreen.model.report.DayCalories
import com.kgameguy.statusscreen.model.report.ReportData

@Dao
abstract class ReportDao {
    @Query(
        "SELECT date, SUM(calories) AS total FROM food_entries " +
                "WHERE date BETWEEN :start AND :end GROUP BY date ORDER BY date"
    )
    abstract suspend fun dayCaloriesBetween(start: String, end: String): List<DayCalories>

    @Query("SELECT * FROM weight_entries WHERE date BETWEEN :start AND :end ORDER BY date")
    abstract suspend fun weightsBetween(start: String, end: String): List<WeightEntry>

    @Query("SELECT * FROM blood_pressure_readings WHERE date BETWEEN :start AND :end ORDER BY date")
    abstract suspend fun bloodPressuresBetween(start: String, end: String): List<BloodPressureReading>

    @Query("SELECT * FROM journal_entries WHERE date BETWEEN :start AND :end ORDER BY date")
    abstract suspend fun journalsBetween(start: String, end: String): List<JournalEntry>

    @Query("SELECT * FROM day_tags WHERE date BETWEEN :start AND :end ORDER BY date")
    abstract suspend fun dayTagsBetween(start: String, end: String): List<DayTag>

    @Query("SELECT * FROM tags")
    abstract suspend fun allTags(): List<Tag>

    @Transaction
    open suspend fun loadReportData(start: String, end: String): ReportData {
        return ReportData(
            dayCalories    = dayCaloriesBetween(start, end),
            weights        = weightsBetween(start, end),
            bloodPressures = bloodPressuresBetween(start, end),
            journals       = journalsBetween(start, end),
            dayTags        = dayTagsBetween(start, end),
            tags           = allTags(),
        )
    }
}
