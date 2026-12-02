package com.kgameguy.statusscreen.data.sync.record

import com.kgameguy.statusscreen.data.local.dao.JournalDao
import com.kgameguy.statusscreen.model.entity.JournalEntry

class JournalStore(private val dao: JournalDao) : RecordStore<JournalEntry> {
    override val tableName: String = "journal_entries"

    override suspend fun find(uuid: String): JournalEntry? {
        return dao.find(uuid)
    }

    override suspend fun allUuids(): List<String> {
        return dao.allUuids()
    }

    override suspend fun upsert(record: JournalEntry) {
        dao.upsert(record)
    }

    override suspend fun delete(uuid: String) {
        dao.delete(uuid)
    }

    override suspend fun findInSameSlot(record: JournalEntry): JournalEntry? {
        return dao.findForDate(record.date)
    }
}
