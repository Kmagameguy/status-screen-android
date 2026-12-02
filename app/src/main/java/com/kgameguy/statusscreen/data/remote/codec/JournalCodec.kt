package com.kgameguy.statusscreen.data.remote.codec

import com.kgameguy.statusscreen.data.remote.optionalString
import com.kgameguy.statusscreen.data.remote.requireString
import com.kgameguy.statusscreen.model.entity.JournalEntry
import com.kgameguy.statusscreen.model.sync.SyncType
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.put

object JournalCodec : RecordCodec<JournalEntry>(SyncType.JOURNAL, JournalEntry::class.java) {

    override fun writeFields(record: JournalEntry, builder: JsonObjectBuilder) {
        builder.put("note", record.note)
        builder.put("date", record.date)
    }

    override fun readRecord(json: JsonObject, uuid: String, updatedAt: Long): JournalEntry {
        val note = json.optionalString("note") ?: ""
        return JournalEntry(uuid, note, json.requireString("date"), updatedAt)
    }
}
