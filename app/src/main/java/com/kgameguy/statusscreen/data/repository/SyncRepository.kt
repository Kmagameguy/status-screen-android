package com.kgameguy.statusscreen.data.repository

import com.kgameguy.statusscreen.data.sync.Outbox
import com.kgameguy.statusscreen.data.sync.SyncEngine
import com.kgameguy.statusscreen.model.sync.SyncResult
import kotlinx.coroutines.flow.Flow

interface SyncRepository {
    fun observePendingCount(): Flow<Int>

    fun observeFlaggedCount(): Flow<Int>

    suspend fun syncNow(): SyncResult

    suspend fun retryFlagged()
}

class RoomSyncRepository(
    private val engine: SyncEngine,
    private val outbox: Outbox,
) : SyncRepository {

    override fun observePendingCount(): Flow<Int> {
        return outbox.observePendingCount()
    }

    override fun observeFlaggedCount(): Flow<Int> {
        return outbox.observeFlaggedCount()
    }

    override suspend fun syncNow(): SyncResult {
        return engine.sync()
    }

    override suspend fun retryFlagged() {
        outbox.clearFlags()
    }
}
