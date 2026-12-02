package com.kgameguy.statusscreen.data.sync.record

import com.kgameguy.statusscreen.model.entity.SyncRecord

interface RecordStore<T : SyncRecord> {
    val tableName: String

    suspend fun find(uuid: String): T?

    suspend fun allUuids(): List<String>

    suspend fun upsert(record: T)

    suspend fun delete(uuid: String)

    suspend fun findInSameSlot(record: T): T? {
        return null
    }
}
