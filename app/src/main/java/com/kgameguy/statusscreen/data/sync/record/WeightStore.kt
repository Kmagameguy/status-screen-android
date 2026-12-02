package com.kgameguy.statusscreen.data.sync.record

import com.kgameguy.statusscreen.data.local.dao.WeightDao
import com.kgameguy.statusscreen.model.entity.WeightEntry

class WeightStore(private val dao: WeightDao) : RecordStore<WeightEntry> {
    override val tableName: String = "weight_entries"

    override suspend fun find(uuid: String): WeightEntry? {
        return dao.find(uuid)
    }

    override suspend fun allUuids(): List<String> {
        return dao.allUuids()
    }

    override suspend fun upsert(record: WeightEntry) {
        dao.upsert(record)
    }

    override suspend fun delete(uuid: String) {
        dao.delete(uuid)
    }

    override suspend fun findInSameSlot(record: WeightEntry): WeightEntry? {
        return dao.findForDate(record.date)
    }
}
