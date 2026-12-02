package com.kgameguy.statusscreen.data.sync.record

import com.kgameguy.statusscreen.data.local.dao.TagDao
import com.kgameguy.statusscreen.data.sync.Outbox
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.sync.SyncType

class TagStore(
    private val dao: TagDao,
    private val outbox: Outbox,
) : RecordStore<Tag> {
    override val tableName: String = "tags"

    override suspend fun find(uuid: String): Tag? {
        return dao.findTag(uuid)
    }

    override suspend fun allUuids(): List<String> {
        return dao.allTagUuids()
    }

    override suspend fun upsert(record: Tag) {
        dao.upsertTag(record)
    }

    override suspend fun delete(uuid: String) {
        for (dayTagUuid in dao.dayTagUuidsForTag(uuid)) {
            outbox.clearFor(SyncType.DAY_TAG, dayTagUuid)
        }
        dao.deleteDayTagsOfTag(uuid)
        dao.deleteTag(uuid)
    }
}
