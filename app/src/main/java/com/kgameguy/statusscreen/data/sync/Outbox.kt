package com.kgameguy.statusscreen.data.sync

import com.kgameguy.statusscreen.data.local.outbox.OutboxDao
import com.kgameguy.statusscreen.data.local.outbox.PendingChange
import com.kgameguy.statusscreen.model.sync.SyncOp
import kotlinx.coroutines.flow.Flow

class Outbox(
    private val dao: OutboxDao,
    private val dependentTypes: List<String>,
) {

    fun observePendingCount(): Flow<Int> {
        return dao.observePendingCount()
    }

    fun observeFlaggedCount(): Flow<Int> {
        return dao.observeFlaggedCount()
    }

    suspend fun enqueueUpsert(type: String, uuid: String) {
        dao.insert(PendingChange(type = type, op = SyncOp.UPSERT, uuid = uuid))
    }

    suspend fun enqueueDelete(type: String, uuid: String) {
        dao.insert(PendingChange(type = type, op = SyncOp.DELETE, uuid = uuid))
    }

    suspend fun next(limit: Int): List<PendingChange> {
        return dao.pendingOrdered(limit, dependentTypes)
    }

    suspend fun hasPending(type: String, uuid: String): Boolean {
        return dao.countFor(type, uuid) > 0
    }

    suspend fun clear(ids: List<Long>) {
        dao.clear(ids)
    }

    suspend fun clearFor(type: String, uuid: String) {
        dao.clearFor(type, uuid)
    }

    suspend fun flag(id: Long, error: String) {
        dao.flag(id, error)
    }

    suspend fun clearFlags() {
        dao.clearFlags()
    }
}
