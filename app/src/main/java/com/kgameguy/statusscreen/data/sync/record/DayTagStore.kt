package com.kgameguy.statusscreen.data.sync.record

import com.kgameguy.statusscreen.data.local.dao.TagDao
import com.kgameguy.statusscreen.model.entity.DayTag

class DayTagStore(private val dao: TagDao) : RecordStore<DayTag> {
    override val tableName: String = "day_tags"

    override suspend fun find(uuid: String): DayTag? {
        return dao.findDayTag(uuid)
    }

    override suspend fun allUuids(): List<String> {
        return dao.allDayTagUuids()
    }

    override suspend fun upsert(record: DayTag) {
        dao.upsertDayTag(record)
    }

    override suspend fun delete(uuid: String) {
        dao.deleteDayTag(uuid)
    }
}
