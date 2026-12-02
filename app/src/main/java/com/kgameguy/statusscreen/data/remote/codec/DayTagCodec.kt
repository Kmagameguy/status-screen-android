package com.kgameguy.statusscreen.data.remote.codec

import com.kgameguy.statusscreen.data.remote.requireString
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.sync.SyncType
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.put

object DayTagCodec :
    RecordCodec<DayTag>(SyncType.DAY_TAG, DayTag::class.java, parentType = SyncType.TAG) {

    override fun writeFields(record: DayTag, builder: JsonObjectBuilder) {
        builder.put("tag_uuid", record.tagUuid)
        builder.put("date", record.date)
    }

    override fun readRecord(json: JsonObject, uuid: String, updatedAt: Long): DayTag {
        return DayTag(
            uuid      = uuid,
            tagUuid   = json.requireString("tag_uuid"),
            date      = json.requireString("date"),
            updatedAt = updatedAt,
        )
    }
}
