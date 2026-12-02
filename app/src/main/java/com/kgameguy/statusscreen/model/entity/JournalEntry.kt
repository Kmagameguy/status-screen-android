package com.kgameguy.statusscreen.model.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "journal_entries", indices = [Index(value = ["date"], unique = true)])
data class JournalEntry(
    @PrimaryKey override val uuid: String,
    val note: String,
    val date: String,
    override val updatedAt: Long,
) : SyncRecord
