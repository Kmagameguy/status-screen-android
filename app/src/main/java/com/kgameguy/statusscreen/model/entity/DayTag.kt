package com.kgameguy.statusscreen.model.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "day_tags", indices = [Index(value = ["tagUuid", "date"])])
data class DayTag(
    @PrimaryKey override val uuid: String,
    val tagUuid: String,
    val date: String,
    override val updatedAt: Long,
) : SyncRecord
