package com.kgameguy.statusscreen.model.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.kgameguy.statusscreen.model.format.formatTenths

@Entity(tableName = "weight_entries", indices = [Index(value = ["date"], unique = true)])
data class WeightEntry(
    @PrimaryKey override val uuid: String,
    val tenths: Int,
    val date: String,
    override val updatedAt: Long,
) : SyncRecord {
    val label: String
        get() {
            return formatTenths(tenths)
        }
}
