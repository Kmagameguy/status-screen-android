package com.kgameguy.statusscreen.data.remote.codec

import com.kgameguy.statusscreen.data.remote.requireString
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.sync.SyncType
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.put

object TagCodec : RecordCodec<Tag>(SyncType.TAG, Tag::class.java) {

    override fun writeFields(record: Tag, builder: JsonObjectBuilder) {
        builder.put("name", record.name)
    }

    override fun readRecord(json: JsonObject, uuid: String, updatedAt: Long): Tag {
        return Tag(uuid, json.requireString("name"), updatedAt)
    }
}
