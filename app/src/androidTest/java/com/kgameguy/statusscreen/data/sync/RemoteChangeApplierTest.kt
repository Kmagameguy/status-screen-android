package com.kgameguy.statusscreen.data.sync

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.entity.JournalEntry
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.entity.WeightEntry
import com.kgameguy.statusscreen.model.sync.SyncType
import com.kgameguy.statusscreen.testing.TestEnvironment
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class RemoteChangeApplierTest {
    private val day = "2026-11-05"

    private lateinit var env: TestEnvironment

    @Before
    fun setUp() {
        env = TestEnvironment(ApplicationProvider.getApplicationContext<Context>())
    }

    @After
    fun tearDown() {
        env.close()
    }

    private fun food(uuid: String, calories: Int = 90, updatedAt: Long = 1L): FoodEntry {
        return FoodEntry(uuid = uuid, name = "Toast", calories = calories, date = day, updatedAt = updatedAt)
    }

    private fun weight(uuid: String, tenths: Int = 2000): WeightEntry {
        return WeightEntry(uuid = uuid, tenths = tenths, date = day, updatedAt = 1L)
    }

    private fun journal(uuid: String, note: String = "Fine day"): JournalEntry {
        return JournalEntry(uuid = uuid, note = note, date = day, updatedAt = 1L)
    }

    private fun tag(uuid: String, name: String): Tag {
        return Tag(uuid = uuid, name = name, updatedAt = 1L)
    }

    private fun dayTag(uuid: String, tagUuid: String): DayTag {
        return DayTag(uuid = uuid, tagUuid = tagUuid, date = day, updatedAt = 1L)
    }

    @Test
    fun acceptedRowsAreClearedAndRefusedRowsAreKeptAndFlagged() {
        runBlocking {
            env.saveFood(food("f1"))
            env.saveFood(food("f2"))
            val sent = env.pending()
            val refusedId = sent.first { change -> change.uuid == "f2" }.id

            env.serverSends(sent = sent, flagged = mapOf(refusedId to "Calories is too high"))

            assertTrue(env.pending().isEmpty())
            assertEquals(1, env.outbox.observeFlaggedCount().first())
            assertEquals("f2", env.db.foodDao().find("f2")?.uuid)
        }
    }

    @Test
    fun anEditMadeWhileASyncWasInFlightSurvivesTheServersOlderEcho() {
        runBlocking {
            env.saveFood(food("f1", calories = 90))
            val sent = env.pending()

            env.saveFood(food("f1", calories = 500, updatedAt = 2L))

            env.serverSends(sent = sent, records = listOf(food("f1", calories = 90)))

            assertEquals(500, env.db.foodDao().find("f1")?.calories)
            assertEquals(1, env.pending().size)
        }
    }

    @Test
    fun aRecordWithUnsentChangesIsNeverOverwrittenByTheServer() {
        runBlocking {
            env.saveFood(food("f1", calories = 500))

            env.serverSends(records = listOf(food("f1", calories = 90)))

            assertEquals(500, env.db.foodDao().find("f1")?.calories)
        }
    }

    @Test
    fun aServerVersionReplacesTheLocalOneWhenNothingIsWaitingToBeSent() {
        runBlocking {
            env.db.foodDao().upsert(food("f1", calories = 90))

            env.serverSends(records = listOf(food("f1", calories = 120)))

            assertEquals(120, env.db.foodDao().find("f1")?.calories)
        }
    }

    @Test
    fun aServerDeleteWinsOverALocalEditAndDropsItsQueuedChange() {
        runBlocking {
            env.saveFood(food("f1"))

            env.serverSends(deletes = listOf(SyncType.FOOD to "f1"))

            assertNull(env.db.foodDao().find("f1"))
            assertTrue(env.pending().isEmpty())
        }
    }

    @Test
    fun anUnknownTypeInAServerDeleteIsIgnored() {
        runBlocking {
            env.saveFood(food("f1"))

            env.serverSends(deletes = listOf("medication" to "f1"))

            assertEquals("f1", env.db.foodDao().find("f1")?.uuid)
        }
    }

    @Test
    fun deletesAreAppliedBeforeUpsertsSoADaysWeighInCanBeReplaced() {
        runBlocking {
            env.db.weightDao().upsert(weight("old"))

            env.serverSends(
                deletes = listOf(SyncType.WEIGHT to "old"),
                records = listOf(weight("new", tenths = 1900)),
            )

            val stored = env.db.weightDao().findForDate(day)
            assertEquals("new", stored?.uuid)
            assertEquals(1900, stored?.tenths)
        }
    }

    @Test
    fun aServerWeighInReplacesADifferentSyncedOneForTheSameDay() {
        runBlocking {
            env.db.weightDao().upsert(weight("local"))

            env.serverSends(records = listOf(weight("remote", tenths = 1900)))

            assertEquals("remote", env.db.weightDao().findForDate(day)?.uuid)
        }
    }

    @Test
    fun anUnsentLocalWeighInBeatsAServerOneForTheSameDay() {
        runBlocking {
            env.days.saveWeight(LocalDate.parse(day), 2000)

            env.serverSends(records = listOf(weight("remote", tenths = 1900)))

            assertEquals(2000, env.db.weightDao().findForDate(day)?.tenths)
        }
    }

    @Test
    fun aServerJournalNoteReplacesADifferentSyncedOneForTheSameDay() {
        runBlocking {
            env.db.journalDao().upsert(journal("local"))

            env.serverSends(
                deletes = listOf(SyncType.JOURNAL to "local"),
                records = listOf(journal("remote", note = "From the web")),
            )

            val stored = env.db.journalDao().findForDate(day)
            assertEquals("remote", stored?.uuid)
            assertEquals("From the web", stored?.note)
        }
    }

    @Test
    fun anUnsentLocalJournalNoteBeatsAServerOneForTheSameDay() {
        runBlocking {
            env.days.saveJournal(LocalDate.parse(day), "Mine")

            env.serverSends(records = listOf(journal("remote", note = "Theirs")))

            assertEquals("Mine", env.db.journalDao().findForDate(day)?.note)
        }
    }

    @Test
    fun aServerTagDeleteTakesItsDayTagsAndTheirQueuedChangesWithIt() {
        runBlocking {
            env.db.tagDao().upsertTag(tag("t1", "Migraine"))
            env.tags.setOnDay("t1", LocalDate.parse(day), on = true)

            env.serverSends(deletes = listOf(SyncType.TAG to "t1"))

            assertNull(env.db.tagDao().findTag("t1"))
            assertTrue(env.db.tagDao().observeDayTags(day).first().isEmpty())
            assertTrue(env.pending().isEmpty())
        }
    }

    @Test
    fun tagsCanTradeNamesInOneResponseWithoutCrashing() {
        runBlocking {
            env.db.tagDao().upsertTag(tag("u1", "x"))

            env.serverSends(records = listOf(tag("u2", "x"), tag("u1", "y")))

            assertEquals("y", env.db.tagDao().findTag("u1")?.name)
            assertEquals("x", env.db.tagDao().findTag("u2")?.name)
        }
    }

    @Test
    fun anUnsentLocalTagAndAServerTagWithTheSameNameBothSurviveUntilTheServerSettlesIt() {
        runBlocking {
            env.tags.create("Migraine")

            env.serverSends(records = listOf(tag("server-tag", "Migraine")))

            assertEquals(2, env.db.tagDao().observeTags().first().size)
        }
    }

    @Test
    fun aDayTagMayArriveBeforeItsTagWithoutFailing() {
        runBlocking {
            env.serverSends(records = listOf(dayTag("d1", "not-yet-here")))

            assertEquals(1, env.db.tagDao().observeDayTags(day).first().size)
        }
    }
}
