package com.kgameguy.statusscreen.data.repository

import com.kgameguy.statusscreen.data.local.TransactionRunner
import com.kgameguy.statusscreen.data.local.dao.BloodPressureDao
import com.kgameguy.statusscreen.data.local.dao.FoodDao
import com.kgameguy.statusscreen.data.local.dao.JournalDao
import com.kgameguy.statusscreen.data.local.dao.TagDao
import com.kgameguy.statusscreen.data.local.dao.WeightDao
import com.kgameguy.statusscreen.data.sync.Outbox
import com.kgameguy.statusscreen.data.sync.SyncScheduler
import com.kgameguy.statusscreen.model.day.DayData
import com.kgameguy.statusscreen.model.day.FoodSearch
import com.kgameguy.statusscreen.model.day.FoodSuggestion
import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.entity.JournalEntry
import com.kgameguy.statusscreen.model.entity.SyncRecord
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.entity.WeightEntry
import com.kgameguy.statusscreen.model.sync.SyncType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import java.time.Clock
import java.time.LocalDate
import java.util.UUID

interface DayRepository {
    fun observeDay(date: LocalDate): Flow<DayData>

    fun observeSuggestions(query: String): Flow<List<FoodSuggestion>>

    suspend fun addFood(date: LocalDate, name: String, calories: Int)
    suspend fun removeFood(uuid: String)
    suspend fun saveWeight(date: LocalDate, tenths: Int)
    suspend fun removeWeight(date: LocalDate)
    suspend fun saveBloodPressure(date: LocalDate, systolic: Int, diastolic: Int)
    suspend fun removeBloodPressure(date: LocalDate)
    suspend fun saveJournal(date: LocalDate, note: String)
    suspend fun removeJournal(date: LocalDate)
}

private class Vitals(
    val foods: List<FoodEntry>,
    val weight: WeightEntry?,
    val bloodPressure: BloodPressureReading?,
    val previousWeight: WeightEntry?,
    val previousBloodPressure: BloodPressureReading?,
)

private class Notes(
    val journal: JournalEntry?,
    val tags: List<Tag>,
    val dayTags: List<DayTag>,
)

class RoomDayRepository(
    private val foods: FoodDao,
    private val weights: WeightDao,
    private val bloodPressures: BloodPressureDao,
    private val journals: JournalDao,
    private val tags: TagDao,
    private val outbox: Outbox,
    private val transactions: TransactionRunner,
    private val scheduler: SyncScheduler,
    private val clock: Clock = Clock.systemUTC(),
) : DayRepository {

    override fun observeDay(date: LocalDate): Flow<DayData> {
        val key = date.toString()

        val vitals = combine(
            foods.observeForDate(key),
            weights.observeForDate(key),
            bloodPressures.observeForDate(key),
            weights.observeLatestBefore(key),
            bloodPressures.observeLatestBefore(key),
        ) { foodList, weight, bloodPressure, previousWeight, previousBloodPressure ->
            Vitals(foodList, weight, bloodPressure, previousWeight, previousBloodPressure)
        }

        val notes = combine(
            journals.observeForDate(key),
            tags.observeTags(),
            tags.observeDayTags(key),
        ) { journal, tagList, dayTags -> Notes(journal, tagList, dayTags) }

        return combine(vitals, notes) { first, second ->
            DayData(
                foods         = first.foods,
                weight        = first.weight,
                bloodPressure = first.bloodPressure,
                journal       = second.journal,
                tags          = second.tags,
                dayTags       = second.dayTags,
                previousWeight        = first.previousWeight,
                previousBloodPressure = first.previousBloodPressure,
            )
        }
    }

    override fun observeSuggestions(query: String): Flow<List<FoodSuggestion>> {
        if (query.length < FoodSearch.MIN_QUERY_LENGTH) {
            return flowOf(emptyList())
        }
        return foods.observeSuggestions(FoodSearch.containsPattern(query), FoodSearch.MAX_RESULTS)
    }

    override suspend fun addFood(date: LocalDate, name: String, calories: Int) {
        val food = FoodEntry(
            uuid      = UUID.randomUUID().toString(),
            name      = name,
            calories  = calories,
            date      = date.toString(),
            updatedAt = clock.millis(),
        )
        transactions.inTransaction {
            foods.upsert(food)
            outbox.enqueueUpsert(SyncType.FOOD, food.uuid)
        }
        scheduler.syncSoon()
    }

    override suspend fun removeFood(uuid: String) {
        transactions.inTransaction {
            foods.delete(uuid)
            outbox.enqueueDelete(SyncType.FOOD, uuid)
        }
        scheduler.syncSoon()
    }

    override suspend fun saveWeight(date: LocalDate, tenths: Int) {
        val key = date.toString()
        val now = clock.millis()

        saveOnePerDay(
            type     = SyncType.WEIGHT,
            existing = { weights.findForDate(key) },
            store    = { entry -> weights.upsert(entry) },
            build    = { uuid -> WeightEntry(uuid = uuid, tenths = tenths, date = key, updatedAt = now) },
        )
    }

    override suspend fun removeWeight(date: LocalDate) {
        val key = date.toString()

        removeOnePerDay(
            type     = SyncType.WEIGHT,
            existing = { weights.findForDate(key) },
            delete   = { uuid -> weights.delete(uuid) },
        )
    }

    override suspend fun saveBloodPressure(date: LocalDate, systolic: Int, diastolic: Int) {
        val key = date.toString()
        val now = clock.millis()

        saveOnePerDay(
            type     = SyncType.BLOOD_PRESSURE,
            existing = { bloodPressures.findForDate(key) },
            store    = { reading -> bloodPressures.upsert(reading) },
            build    = { uuid ->
                BloodPressureReading(
                    uuid      = uuid,
                    systolic  = systolic,
                    diastolic = diastolic,
                    date      = key,
                    updatedAt = now,
                )
            },
        )
    }

    override suspend fun removeBloodPressure(date: LocalDate) {
        val key = date.toString()

        removeOnePerDay(
            type     = SyncType.BLOOD_PRESSURE,
            existing = { bloodPressures.findForDate(key) },
            delete   = { uuid -> bloodPressures.delete(uuid) },
        )
    }

    override suspend fun saveJournal(date: LocalDate, note: String) {
        val key = date.toString()
        val now = clock.millis()

        saveOnePerDay(
            type     = SyncType.JOURNAL,
            existing = { journals.findForDate(key) },
            store    = { entry -> journals.upsert(entry) },
            build    = { uuid -> JournalEntry(uuid = uuid, note = note, date = key, updatedAt = now) },
        )
    }

    override suspend fun removeJournal(date: LocalDate) {
        val key = date.toString()

        removeOnePerDay(
            type     = SyncType.JOURNAL,
            existing = { journals.findForDate(key) },
            delete   = { uuid -> journals.delete(uuid) },
        )
    }

    private suspend fun <T : SyncRecord> saveOnePerDay(
        type: String,
        existing: suspend () -> T?,
        store: suspend (T) -> Unit,
        build: (uuid: String) -> T,
    ) {
        transactions.inTransaction {
            val uuid = existing()?.uuid ?: UUID.randomUUID().toString()
            store(build(uuid))
            outbox.enqueueUpsert(type, uuid)
        }
        scheduler.syncSoon()
    }

    private suspend fun <T : SyncRecord> removeOnePerDay(
        type: String,
        existing: suspend () -> T?,
        delete: suspend (uuid: String) -> Unit,
    ) {
        transactions.inTransaction<Unit> {
            val record = existing()
            if (record != null) {
                delete(record.uuid)
                outbox.enqueueDelete(type, record.uuid)
            }
        }
        scheduler.syncSoon()
    }
}
