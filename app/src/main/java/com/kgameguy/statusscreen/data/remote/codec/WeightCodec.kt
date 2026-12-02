package com.kgameguy.statusscreen.data.remote.codec

import com.kgameguy.statusscreen.data.remote.optionalString
import com.kgameguy.statusscreen.data.remote.requireString
import com.kgameguy.statusscreen.model.entity.WeightEntry
import com.kgameguy.statusscreen.model.format.parseTenths
import com.kgameguy.statusscreen.model.sync.SyncType
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.put

object WeightCodec : RecordCodec<WeightEntry>(SyncType.WEIGHT, WeightEntry::class.java) {

    override fun writeFields(record: WeightEntry, builder: JsonObjectBuilder) {
        builder.put("weight", record.label)
        builder.put("date", record.date)
    }

    override fun readRecord(json: JsonObject, uuid: String, updatedAt: Long): WeightEntry? {
        val tenths = parseTenths(json.optionalString("weight") ?: "")
        if (tenths == null) {
            return null
        }
        return WeightEntry(uuid, tenths, json.requireString("date"), updatedAt)
    }
}
