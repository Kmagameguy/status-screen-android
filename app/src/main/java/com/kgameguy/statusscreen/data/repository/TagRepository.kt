package com.kgameguy.statusscreen.data.repository

import com.kgameguy.statusscreen.data.local.TransactionRunner
import com.kgameguy.statusscreen.data.local.dao.TagDao
import com.kgameguy.statusscreen.data.sync.Outbox
import com.kgameguy.statusscreen.data.sync.SyncScheduler
import com.kgameguy.statusscreen.data.sync.record.TagStore
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.sync.SyncType
import java.time.Clock
import java.time.LocalDate
import java.util.UUID

enum class TagResult { DONE, NAME_TAKEN, NOT_FOUND }

interface TagRepository {
    suspend fun create(name: String): TagResult

    suspend fun rename(uuid: String, name: String): TagResult

    suspend fun delete(uuid: String)

    suspend fun setOnDay(tagUuid: String, date: LocalDate, on: Boolean)
}

class RoomTagRepository(
    private val tags: TagDao,
    private val tagStore: TagStore,
    private val outbox: Outbox,
    private val transactions: TransactionRunner,
    private val scheduler: SyncScheduler,
    private val clock: Clock = Clock.systemUTC(),
) : TagRepository {

    override suspend fun create(name: String): TagResult {
        val result = transactions.inTransaction {
            if (tags.countTagsNamed(name, exceptUuid = "") > 0) {
                TagResult.NAME_TAKEN
            } else {
                val uuid = UUID.randomUUID().toString()
                tags.upsertTag(Tag(uuid = uuid, name = name, updatedAt = clock.millis()))
                outbox.enqueueUpsert(SyncType.TAG, uuid)
                TagResult.DONE
            }
        }
        return finish(result)
    }

    override suspend fun rename(uuid: String, name: String): TagResult {
        val result = transactions.inTransaction {
            val existing = tags.findTag(uuid)
            if (existing == null) {
                TagResult.NOT_FOUND
            } else if (tags.countTagsNamed(name, exceptUuid = uuid) > 0) {
                TagResult.NAME_TAKEN
            } else {
                if (existing.name != name) {
                    tags.upsertTag(existing.copy(name = name, updatedAt = clock.millis()))
                    outbox.enqueueUpsert(SyncType.TAG, uuid)
                }
                TagResult.DONE
            }
        }
        return finish(result)
    }

    override suspend fun delete(uuid: String) {
        transactions.inTransaction {
            tagStore.delete(uuid)
            outbox.enqueueDelete(SyncType.TAG, uuid)
        }
        scheduler.syncSoon()
    }

    override suspend fun setOnDay(tagUuid: String, date: LocalDate, on: Boolean) {
        val key = date.toString()

        transactions.inTransaction<Unit> {
            val existing = tags.dayTagsFor(tagUuid, key)

            if (on) {
                if (existing.isEmpty()) {
                    val uuid = UUID.randomUUID().toString()
                    tags.upsertDayTag(DayTag(uuid = uuid, tagUuid = tagUuid, date = key, updatedAt = clock.millis()))
                    outbox.enqueueUpsert(SyncType.DAY_TAG, uuid)
                }
            } else {
                for (dayTag in existing) {
                    tags.deleteDayTag(dayTag.uuid)
                    outbox.enqueueDelete(SyncType.DAY_TAG, dayTag.uuid)
                }
            }
        }
        scheduler.syncSoon()
    }

    private fun finish(result: TagResult): TagResult {
        if (result == TagResult.DONE) {
            scheduler.syncSoon()
        }
        return result
    }
}
