package com.kgameguy.statusscreen.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.kgameguy.statusscreen.model.entity.WeightEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_entries WHERE date = :date LIMIT 1")
    fun observeForDate(date: String): Flow<WeightEntry?>

    @Query("SELECT * FROM weight_entries WHERE date <= :date ORDER BY date DESC LIMIT 1")
    fun observeLatestOnOrBefore(date: String): Flow<WeightEntry?>

    @Query("SELECT date FROM weight_entries WHERE date BETWEEN :start AND :end")
    fun observeDatesBetween(start: String, end: String): Flow<List<String>>

    @Query("SELECT * FROM weight_entries WHERE date = :date LIMIT 1")
    suspend fun findForDate(date: String): WeightEntry?

    @Query("SELECT * FROM weight_entries WHERE uuid = :uuid")
    suspend fun find(uuid: String): WeightEntry?

    @Query("SELECT uuid FROM weight_entries")
    suspend fun allUuids(): List<String>

    @Upsert
    suspend fun upsert(weight: WeightEntry)

    @Query("DELETE FROM weight_entries WHERE uuid = :uuid")
    suspend fun delete(uuid: String)
}
