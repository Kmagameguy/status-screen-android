package com.kgameguy.statusscreen.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.kgameguy.statusscreen.model.entity.JournalEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries WHERE date = :date LIMIT 1")
    fun observeForDate(date: String): Flow<JournalEntry?>

    @Query("SELECT date FROM journal_entries WHERE date BETWEEN :start AND :end")
    fun observeDatesBetween(start: String, end: String): Flow<List<String>>

    @Query("SELECT * FROM journal_entries WHERE date = :date LIMIT 1")
    suspend fun findForDate(date: String): JournalEntry?

    @Query("SELECT * FROM journal_entries WHERE uuid = :uuid")
    suspend fun find(uuid: String): JournalEntry?

    @Query("SELECT uuid FROM journal_entries")
    suspend fun allUuids(): List<String>

    @Upsert
    suspend fun upsert(entry: JournalEntry)

    @Query("DELETE FROM journal_entries WHERE uuid = :uuid")
    suspend fun delete(uuid: String)
}
