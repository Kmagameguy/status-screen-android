package com.kgameguy.statusscreen.model.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "tags", indices = [Index(value = ["name"])])
data class Tag(
    @PrimaryKey override val uuid: String,
    val name: String,
    override val updatedAt: Long,
) : SyncRecord
