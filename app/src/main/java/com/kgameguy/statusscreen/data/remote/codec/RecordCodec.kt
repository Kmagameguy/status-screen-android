package com.kgameguy.statusscreen.data.remote.codec

import com.kgameguy.statusscreen.data.remote.requireString
import com.kgameguy.statusscreen.model.entity.SyncRecord
import com.kgameguy.statusscreen.model.sync.SyncOp
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant

abstract class RecordCodec<T : SyncRecord>(
    val type: String,
    private val recordClass: Class<T>,
    val parentType: String? = null,
) {

    protected abstract fun writeFields(record: T, builder: JsonObjectBuilder)

    protected abstract fun readRecord(json: JsonObject, uuid: String, updatedAt: Long): T?

    fun accepts(record: SyncRecord): Boolean {
        return recordClass.isInstance(record)
    }

    fun cast(record: SyncRecord): T? {
        if (!recordClass.isInstance(record)) {
            return null
        }
        return recordClass.cast(record)
    }

    fun encode(record: T): JsonObject {
        return buildJsonObject {
            put("type", type)
            put("op", SyncOp.UPSERT)
            put("uuid", record.uuid)
            put("client_updated_at", Instant.ofEpochMilli(record.updatedAt).toString())
            writeFields(record, this)
        }
    }

    fun encodeAny(record: SyncRecord): JsonObject {
        val typedRecord = cast(record) ?: throw IllegalArgumentException("Not a $type record: $record")
        return encode(typedRecord)
    }

    fun decode(change: JsonObject): T? {
        val updatedAt = Instant.parse(change.requireString("updated_at")).toEpochMilli()
        return readRecord(change, change.requireString("uuid"), updatedAt)
    }
}
