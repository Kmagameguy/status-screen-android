package com.kgameguy.statusscreen.data.sync

import com.kgameguy.statusscreen.data.local.TransactionRunner
import com.kgameguy.statusscreen.data.local.outbox.PendingChange
import com.kgameguy.statusscreen.data.remote.ApiException
import com.kgameguy.statusscreen.data.remote.AuthException
import com.kgameguy.statusscreen.data.remote.CursorResetException
import com.kgameguy.statusscreen.data.remote.SyncRemote
import com.kgameguy.statusscreen.data.remote.SyncDataMapper
import com.kgameguy.statusscreen.data.settings.ProfileStore
import com.kgameguy.statusscreen.data.settings.SessionStore
import com.kgameguy.statusscreen.data.settings.SyncStateStore
import com.kgameguy.statusscreen.model.sync.SyncOp
import com.kgameguy.statusscreen.model.sync.SyncResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import java.io.IOException

class SyncEngine(
    private val remote: SyncRemote,
    private val session: SessionStore,
    private val syncState: SyncStateStore,
    private val profile: ProfileStore,
    private val outbox: Outbox,
    private val registry: SyncRegistry,
    private val applier: RemoteChangeApplier,
    private val transactions: TransactionRunner,
    private val batchLimit: Int = DEFAULT_BATCH_LIMIT,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val mutex = Mutex()

    suspend fun sync(): SyncResult {
        return runExclusive {
            try {
                runSync()
            } catch (error: CancellationException) {
                throw error
            } catch (error: AuthException) {
                session.clearToken()
                SyncResult.AuthFailed
            } catch (error: ApiException) {
                SyncResult.Failed("HTTP ${error.status}")
            } catch (error: IOException) {
                SyncResult.Offline(error.message ?: error.javaClass.simpleName)
            } catch (error: Exception) {
                SyncResult.Failed(error.message ?: error.javaClass.simpleName)
            }
        }
    }

    suspend fun <T> runExclusive(block: suspend () -> T): T {
        return mutex.withLock {
            withContext(ioDispatcher) { block() }
        }
    }

    suspend fun prepareFullResync() {
        runExclusive { resetForFullSync() }
    }

    private suspend fun resetForFullSync() {
        syncState.clearCursor()
        transactions.inTransaction<Unit> {
            for (handler in registry.handlers) {
                for (uuid in handler.store.allUuids()) {
                    outbox.enqueueUpsert(handler.type, uuid)
                }
            }
        }
    }

    private suspend fun runSync(): SyncResult {
        var pushed = 0

        for (round in 1..MAX_ROUNDS) {
            val result = syncRoundWithReset()
            if (result !is SyncResult.Success) {
                return result
            }

            pushed += result.pushed
            if (result.pushed < batchLimit) {
                break
            }
        }
        return SyncResult.Success(pushed)
    }

    private suspend fun syncRoundWithReset(): SyncResult {
        try {
            return syncRound()
        } catch (error: CursorResetException) {
            resetForFullSync()
            return syncRound()
        }
    }

    private suspend fun syncRound(): SyncResult {
        val token   = session.token
        val baseUrl = session.serverUrl
        if (token == null || baseUrl.isBlank()) {
            return SyncResult.NotSignedIn
        }

        val pending  = outbox.next(batchLimit)
        val outgoing = mutableListOf<JsonObject>()
        for (change in pending) {
            val json = buildChange(change)
            if (json != null) {
                outgoing.add(json)
            }
        }

        val response = remote.sync(baseUrl, token, syncState.cursor, outgoing)

        applier.apply(
            sentIds = pending.map { change -> change.id },
            flagged = RejectionPolicy.toFlag(pending, response.rejected),
            remote  = response.remote,
        )

        val drained = pending.size < batchLimit
        profile.merge(response.user)
        syncState.recordSync(if (drained) response.cursor else null)

        return SyncResult.Success(pending.size)
    }

    private suspend fun buildChange(pending: PendingChange): JsonObject? {
        if (pending.op == SyncOp.DELETE) {
            return SyncDataMapper.encodeDelete(pending.type, pending.uuid)
        }

        val handler = registry.forType(pending.type) ?: return null
        return handler.encodeCurrent(pending.uuid)
    }

    companion object {
        const val DEFAULT_BATCH_LIMIT = 500
        private const val MAX_ROUNDS  = 20
    }
}
