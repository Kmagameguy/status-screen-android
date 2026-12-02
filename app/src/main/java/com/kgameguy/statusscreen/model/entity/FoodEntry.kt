package com.kgameguy.statusscreen.model.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "food_entries", indices = [Index(value = ["date"])])
data class FoodEntry(
    @PrimaryKey override val uuid: String,
    val name: String,
    val calories: Int,
    val date: String,
    override val updatedAt: Long,
) : SyncRecord
