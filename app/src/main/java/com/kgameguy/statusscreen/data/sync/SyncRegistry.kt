package com.kgameguy.statusscreen.data.sync

import com.kgameguy.statusscreen.data.local.AppDatabase
import com.kgameguy.statusscreen.data.remote.codec.BloodPressureCodec
import com.kgameguy.statusscreen.data.remote.codec.DayTagCodec
import com.kgameguy.statusscreen.data.remote.codec.FoodCodec
import com.kgameguy.statusscreen.data.remote.codec.JournalCodec
import com.kgameguy.statusscreen.data.remote.codec.TagCodec
import com.kgameguy.statusscreen.data.remote.codec.WeightCodec
import com.kgameguy.statusscreen.data.sync.record.BloodPressureStore
import com.kgameguy.statusscreen.data.sync.record.DayTagStore
import com.kgameguy.statusscreen.data.sync.record.FoodStore
import com.kgameguy.statusscreen.data.sync.record.JournalStore
import com.kgameguy.statusscreen.data.sync.record.RecordSync
import com.kgameguy.statusscreen.data.sync.record.TagStore
import com.kgameguy.statusscreen.data.sync.record.WeightStore

class SyncRegistry(val handlers: List<RecordSync<*>>) {
    private val byType: Map<String, RecordSync<*>> = handlers.associateBy { handler -> handler.type }

    fun forType(type: String): RecordSync<*>? {
        return byType[type]
    }

    companion object {
        fun standard(database: AppDatabase, outbox: Outbox): SyncRegistry {
            return SyncRegistry(
                listOf<RecordSync<*>>(
                    RecordSync(TagCodec, TagStore(database.tagDao(), outbox)),
                    RecordSync(FoodCodec, FoodStore(database.foodDao())),
                    RecordSync(WeightCodec, WeightStore(database.weightDao())),
                    RecordSync(BloodPressureCodec, BloodPressureStore(database.bloodPressureDao())),
                    RecordSync(JournalCodec, JournalStore(database.journalDao())),
                    RecordSync(DayTagCodec, DayTagStore(database.tagDao())),
                )
            )
        }
    }
}
