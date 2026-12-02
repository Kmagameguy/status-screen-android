package com.kgameguy.statusscreen.data.remote.codec

import com.kgameguy.statusscreen.data.remote.requireInt
import com.kgameguy.statusscreen.data.remote.requireString
import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import com.kgameguy.statusscreen.model.sync.SyncType
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.put

object BloodPressureCodec :
    RecordCodec<BloodPressureReading>(SyncType.BLOOD_PRESSURE, BloodPressureReading::class.java) {

    override fun writeFields(record: BloodPressureReading, builder: JsonObjectBuilder) {
        builder.put("systolic", record.systolic)
        builder.put("diastolic", record.diastolic)
        builder.put("date", record.date)
    }

    override fun readRecord(json: JsonObject, uuid: String, updatedAt: Long): BloodPressureReading {
        return BloodPressureReading(
            uuid      = uuid,
            systolic  = json.requireInt("systolic"),
            diastolic = json.requireInt("diastolic"),
            date      = json.requireString("date"),
            updatedAt = updatedAt,
        )
    }
}
