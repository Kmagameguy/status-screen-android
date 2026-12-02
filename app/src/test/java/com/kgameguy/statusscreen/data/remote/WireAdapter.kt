package com.kgameguy.statusscreen.data.remote

import com.kgameguy.statusscreen.data.remote.codec.CodecRegistry
import com.kgameguy.statusscreen.model.entity.SyncRecord
import com.kgameguy.statusscreen.model.settings.RemoteSettings
import com.kgameguy.statusscreen.model.sync.RemoteChanges
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals

object WireAdapter {
    private val codecs = CodecRegistry.standard()

    fun encodeUpsert(record: SyncRecord): String {
        return codecs.forRecord(record).encodeAny(record).toString()
    }

    fun encodeDelete(type: String, uuid: String): String {
        return SyncDataMapper.encodeDelete(type, uuid).toString()
    }

    fun decodeChanges(json: String): RemoteChanges {
        return SyncDataMapper.decode(Json.parseToJsonElement(json).jsonArray, codecs)
    }

    fun decodeRejections(json: String): List<Rejection> {
        return SyncDataMapper.decodeRejections(Json.parseToJsonElement(json).jsonArray)
    }

    fun decodeUser(json: String): RemoteSettings? {
        return SyncDataMapper.decodeUser(Json.parseToJsonElement(json).jsonObject)
    }

    fun changeList(vararg wire: String): List<JsonObject> {
        return wire.map { text -> Json.parseToJsonElement(text).jsonObject }
    }

    fun assertJsonEquals(expected: String, actual: String) {
        assertEquals(Json.parseToJsonElement(expected), Json.parseToJsonElement(actual))
    }
}
