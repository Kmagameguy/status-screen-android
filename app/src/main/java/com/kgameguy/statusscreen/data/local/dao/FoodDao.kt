package com.kgameguy.statusscreen.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.kgameguy.statusscreen.model.day.FoodSuggestion
import com.kgameguy.statusscreen.model.entity.FoodEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("SELECT * FROM food_entries WHERE date = :date ORDER BY updatedAt, uuid")
    fun observeForDate(date: String): Flow<List<FoodEntry>>

    @Query(
        "SELECT name, calories, MAX(date) AS lastDate FROM food_entries " +
                "WHERE name LIKE :pattern ESCAPE '\\' " +
                "GROUP BY LOWER(name), calories " +
                "ORDER BY lastDate DESC, name COLLATE NOCASE " +
                "LIMIT :limit"
    )
    fun observeSuggestions(pattern: String, limit: Int): Flow<List<FoodSuggestion>>

    @Query("SELECT DISTINCT date FROM food_entries WHERE date BETWEEN :start AND :end")
    fun observeDatesBetween(start: String, end: String): Flow<List<String>>

    @Query("SELECT * FROM food_entries WHERE uuid = :uuid")
    suspend fun find(uuid: String): FoodEntry?

    @Query("SELECT uuid FROM food_entries")
    suspend fun allUuids(): List<String>

    @Upsert
    suspend fun upsert(food: FoodEntry)

    @Query("DELETE FROM food_entries WHERE uuid = :uuid")
    suspend fun delete(uuid: String)
}
