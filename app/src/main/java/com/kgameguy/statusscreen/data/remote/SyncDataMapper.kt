package com.kgameguy.statusscreen.data.remote

import com.kgameguy.statusscreen.data.remote.codec.CodecRegistry
import com.kgameguy.statusscreen.model.entity.SyncRecord
import com.kgameguy.statusscreen.model.settings.RemoteSettings
import com.kgameguy.statusscreen.model.sync.RemoteChanges
import com.kgameguy.statusscreen.model.sync.SyncOp
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

object SyncDataMapper {

    fun encodeDelete(type: String, uuid: String): JsonObject {
        return buildJsonObject {
            put("type", type)
            put("op", SyncOp.DELETE)
            put("uuid", uuid)
        }
    }

    fun decode(changes: JsonArray, codecs: CodecRegistry): RemoteChanges {
        val deletes = mutableListOf<Pair<String, String>>()
        val upserts = mutableMapOf<String, MutableList<SyncRecord>>()

        for (element in changes) {
            val change = element.jsonObject
            val type = change.requireString("type")

            if (change.requireString("op") == SyncOp.DELETE) {
                deletes.add(type to change.requireString("uuid"))
                continue
            }

            val codec = codecs.forType(type) ?: continue
            val record = codec.decode(change) ?: continue
            upserts.getOrPut(type) { mutableListOf() }.add(record)
        }

        return RemoteChanges(deletes = deletes, upserts = upserts)
    }

    fun decodeRejections(array: JsonArray?): List<Rejection> {
        if (array == null) {
            return emptyList()
        }

        val rejections = mutableListOf<Rejection>()
        for (element in array) {
            val json = element.jsonObject
            rejections.add(
                Rejection(
                    type  = json.optionalString("type") ?: "",
                    uuid  = json.optionalString("uuid") ?: "",
                    code  = json.optionalString("code") ?: "invalid",
                    error = json.optionalString("error") ?: "",
                )
            )
        }
        return rejections
    }

    fun decodeUser(json: JsonObject?): RemoteSettings? {
        if (json == null) {
            return null
        }

        val goal = json.optionalInt("daily_calorie_goal")
        val timezone = json.optionalString("timezone")

        return RemoteSettings(
            dailyCalorieGoal = if (goal != null && goal > 0) goal else null,
            timezone         = if (timezone != null && timezone.isNotBlank()) timezone else null,
            calories         = json.optionalBoolean("calorie_tracking_enabled"),
            weight           = json.optionalBoolean("weight_tracking_enabled"),
            bloodPressure    = json.optionalBoolean("blood_pressure_tracking_enabled"),
            journal          = json.optionalBoolean("journaling_enabled"),
            tags             = json.optionalBoolean("tagging_enabled"),
        )
    }
}
