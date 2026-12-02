package com.kgameguy.statusscreen.data.sync

import com.kgameguy.statusscreen.data.local.TransactionRunner
import com.kgameguy.statusscreen.data.sync.record.RecordSync
import com.kgameguy.statusscreen.model.entity.SyncRecord
import com.kgameguy.statusscreen.model.sync.RemoteChanges

/**
 * Merges one server response into the local database, atomically.
 *
 * The rules, in order:
 *  1. Changes the server accepted leave the outbox; refused ones stay, flagged with the reason.
 *  2. Server deletes always win over local edits.
 *  3. Server upserts never overwrite a record that still has unsent local changes.
 *  4. A server record that lands in an occupied slot (same day) replaces the old record,
 *     unless that old record has unsent changes of its own.
 */
class RemoteChangeApplier(
    private val registry: SyncRegistry,
    private val outbox: Outbox,
    private val transactions: TransactionRunner,
) {

    suspend fun apply(sentIds: List<Long>, flagged: Map<Long, String>, remote: RemoteChanges) {
        transactions.inTransaction<Unit> {
            val accepted = sentIds.filter { id -> id !in flagged }
            outbox.clear(accepted)
            for ((id, error) in flagged) {
                outbox.flag(id, error)
            }

            for ((type, uuid) in remote.deletes) {
                val handler = registry.forType(type)
                if (handler != null) {
                    applyDelete(handler, uuid)
                }
            }

            for (handler in registry.handlers) {
                val records = remote.upserts[handler.type]
                if (records != null) {
                    applyUpserts(handler, records)
                }
            }
        }
    }

    private suspend fun applyDelete(handler: RecordSync<*>, uuid: String) {
        handler.store.delete(uuid)
        outbox.clearFor(handler.type, uuid)
    }

    private suspend fun <T : SyncRecord> applyUpserts(handler: RecordSync<T>, records: List<SyncRecord>) {
        for (record in records) {
            val typed = handler.codec.cast(record) ?: continue
            applyUpsert(handler, typed)
        }
    }

    private suspend fun <T : SyncRecord> applyUpsert(handler: RecordSync<T>, record: T) {
        if (outbox.hasPending(handler.type, record.uuid)) {
            return
        }

        val sameSlot = handler.store.findInSameSlot(record)
        if (sameSlot != null && sameSlot.uuid != record.uuid) {
            if (outbox.hasPending(handler.type, sameSlot.uuid)) {
                return
            }
            handler.store.delete(sameSlot.uuid)
        }

        handler.store.upsert(record)
    }
}
