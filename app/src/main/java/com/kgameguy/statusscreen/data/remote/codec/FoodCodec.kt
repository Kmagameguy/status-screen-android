package com.kgameguy.statusscreen.data.remote.codec

import com.kgameguy.statusscreen.data.remote.requireInt
import com.kgameguy.statusscreen.data.remote.requireString
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.sync.SyncType
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.put

object FoodCodec : RecordCodec<FoodEntry>(SyncType.FOOD, FoodEntry::class.java) {

    override fun writeFields(record: FoodEntry, builder: JsonObjectBuilder) {
        builder.put("name", record.name)
        builder.put("calories", record.calories)
        builder.put("date", record.date)
    }

    override fun readRecord(json: JsonObject, uuid: String, updatedAt: Long): FoodEntry {
        return FoodEntry(
            uuid      = uuid,
            name      = json.requireString("name"),
            calories  = json.requireInt("calories"),
            date      = json.requireString("date"),
            updatedAt = updatedAt,
        )
    }
}
