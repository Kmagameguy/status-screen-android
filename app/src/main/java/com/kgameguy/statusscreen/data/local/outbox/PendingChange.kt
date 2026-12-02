package com.kgameguy.statusscreen.data.local.outbox

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "pending_changes",
    indices = [Index(value = ["type", "uuid"], unique = true)],
)
data class PendingChange(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val op: String,
    val uuid: String,
    val error: String? = null,
)
