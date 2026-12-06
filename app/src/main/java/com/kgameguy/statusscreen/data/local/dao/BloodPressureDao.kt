package com.kgameguy.statusscreen.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import kotlinx.coroutines.flow.Flow

@Dao
interface BloodPressureDao {
    @Query("SELECT * FROM blood_pressure_readings WHERE date = :date LIMIT 1")
    fun observeForDate(date: String): Flow<BloodPressureReading?>

    @Query("SELECT * FROM blood_pressure_readings WHERE date <= :date ORDER BY date DESC LIMIT 1")
    fun observeLatestOnOrBefore(date: String): Flow<BloodPressureReading?>

    @Query("SELECT date FROM blood_pressure_readings WHERE date BETWEEN :start AND :end")
    fun observeDatesBetween(start: String, end: String): Flow<List<String>>

    @Query("SELECT * FROM blood_pressure_readings WHERE date = :date LIMIT 1")
    suspend fun findForDate(date: String): BloodPressureReading?

    @Query("SELECT * FROM blood_pressure_readings WHERE uuid = :uuid")
    suspend fun find(uuid: String): BloodPressureReading?

    @Query("SELECT uuid FROM blood_pressure_readings")
    suspend fun allUuids(): List<String>

    @Upsert
    suspend fun upsert(reading: BloodPressureReading)

    @Query("DELETE FROM blood_pressure_readings WHERE uuid = :uuid")
    suspend fun delete(uuid: String)
}
