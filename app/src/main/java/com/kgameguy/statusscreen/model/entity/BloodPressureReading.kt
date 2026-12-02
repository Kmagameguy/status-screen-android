package com.kgameguy.statusscreen.model.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

enum class BpCategory {
    NORMAL,
    ELEVATED,
    STAGE_ONE,
    STAGE_TWO,
}

@Entity(tableName = "blood_pressure_readings", indices = [Index(value = ["date"], unique = true)])
data class BloodPressureReading(
    @PrimaryKey override val uuid: String,
    val systolic: Int,
    val diastolic: Int,
    val date: String,
    override val updatedAt: Long,
) : SyncRecord {
    val label: String
        get() {
            return "$systolic/$diastolic"
        }

    val category: BpCategory
        get() {
            return when {
                systolic >= 140 || diastolic >= 90 -> BpCategory.STAGE_TWO
                systolic >= 130 || diastolic >= 80 -> BpCategory.STAGE_ONE
                systolic >= 120 -> BpCategory.ELEVATED
                else -> BpCategory.NORMAL
            }
        }
}
