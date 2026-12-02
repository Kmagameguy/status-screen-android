package com.kgameguy.statusscreen.testing

import android.content.Context
import com.kgameguy.statusscreen.data.local.AppDatabase
import com.kgameguy.statusscreen.data.local.RoomTransactionRunner
import com.kgameguy.statusscreen.data.local.outbox.PendingChange
import com.kgameguy.statusscreen.data.remote.codec.CodecRegistry
import com.kgameguy.statusscreen.data.repository.RoomCalendarRepository
import com.kgameguy.statusscreen.data.repository.RoomDayRepository
import com.kgameguy.statusscreen.data.repository.RoomTagRepository
import com.kgameguy.statusscreen.data.sync.Outbox
import com.kgameguy.statusscreen.data.sync.RemoteChangeApplier
import com.kgameguy.statusscreen.data.sync.SyncRegistry
import com.kgameguy.statusscreen.data.sync.record.TagStore
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.entity.SyncRecord
import com.kgameguy.statusscreen.model.sync.SyncType
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class TestEnvironment(context: Context, nowMillis: Long = 1_000L) {
    val db: AppDatabase = inMemoryTestDatabase(context)
    val transactions    = RoomTransactionRunner(db)
    val codecs          = CodecRegistry.standard()
    val outbox          = Outbox(db.outboxDao(), codecs.dependentTypes)
    val registry        = SyncRegistry.standard(db, outbox)
    val applier         = RemoteChangeApplier(registry, outbox, transactions)
    val scheduler       = FakeScheduler()
    val clock: Clock    = Clock.fixed(Instant.ofEpochMilli(nowMillis), ZoneOffset.UTC)

    val days = RoomDayRepository(
        foods          = db.foodDao(),
        weights        = db.weightDao(),
        bloodPressures = db.bloodPressureDao(),
        journals       = db.journalDao(),
        tags           = db.tagDao(),
        outbox         = outbox,
        transactions   = transactions,
        scheduler      = scheduler,
        clock          = clock,
    )

    val tags = RoomTagRepository(
        tags         = db.tagDao(),
        tagStore     = TagStore(db.tagDao(), outbox),
        outbox       = outbox,
        transactions = transactions,
        scheduler    = scheduler,
        clock        = clock,
    )

    val calendar = RoomCalendarRepository(
        foods          = db.foodDao(),
        weights        = db.weightDao(),
        bloodPressures = db.bloodPressureDao(),
        journals       = db.journalDao(),
        tags           = db.tagDao(),
    )

    suspend fun pending(): List<PendingChange> {
        return outbox.next(100)
    }

    suspend fun saveFood(food: FoodEntry) {
        db.foodDao().upsert(food)
        outbox.enqueueUpsert(SyncType.FOOD, food.uuid)
    }

    suspend fun serverSends(
        records: List<SyncRecord>           = emptyList(),
        deletes: List<Pair<String, String>> = emptyList(),
        sent: List<PendingChange>           = emptyList(),
        flagged: Map<Long, String>          = emptyMap(),
    ) {
        applier.apply(sent.map { change -> change.id }, flagged, remoteChanges(records, deletes))
    }

    fun close() {
        db.close()
    }
}
