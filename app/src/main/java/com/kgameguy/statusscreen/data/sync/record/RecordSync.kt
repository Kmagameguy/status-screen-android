package com.kgameguy.statusscreen.data.sync.record

import com.kgameguy.statusscreen.data.remote.codec.RecordCodec
import com.kgameguy.statusscreen.model.entity.SyncRecord
import kotlinx.serialization.json.JsonObject

class RecordSync<T : SyncRecord>(
    val codec: RecordCodec<T>,
    val store: RecordStore<T>,
) {
    val type: String
        get() {
            return codec.type
        }

    val parentType: String?
        get() {
            return codec.parentType
        }

    val tableName: String
        get() {
            return store.tableName
        }

    suspend fun encodeCurrent(uuid: String): JsonObject? {
        val record = store.find(uuid) ?: return null
        return codec.encode(record)
    }
}
