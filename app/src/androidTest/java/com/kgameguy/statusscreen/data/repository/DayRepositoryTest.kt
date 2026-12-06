package com.kgameguy.statusscreen.data.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.sync.SyncOp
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
class DayRepositoryTest {
    private val date = LocalDate.of(2026, 11, 5)

    private lateinit var env: TestEnvironment

    private val days
        get() = env.days

    @Before
    fun setUp() {
        env = TestEnvironment(ApplicationProvider.getApplicationContext<Context>())
    }

    @After
    fun tearDown() {
        env.close()
    }

    @Test
    fun addingFoodStoresItOnThatDayQueuesItAndRequestsASync() {
        runBlocking {
            days.addFood(date, "Toast", 90)

            val stored = days.observeDay(date).first().foods.single()
            assertEquals("Toast", stored.name)
            assertEquals("2026-11-05", stored.date)
            assertEquals(1_000L, stored.updatedAt)
            assertEquals(stored.uuid, env.pending().single().uuid)
            assertEquals(1, env.scheduler.soonCalls)
        }
    }

    @Test
    fun everyWriteRequestsASync() {
        runBlocking {
            days.addFood(date, "Toast", 90)
            days.saveWeight(date, 2000)
            days.saveBloodPressure(date, 120, 80)
            days.saveJournal(date, "Fine day")
            days.removeWeight(date)
            days.removeBloodPressure(date)
            days.removeJournal(date)
            days.removeFood(days.observeDay(date).first().foods.single().uuid)

            assertEquals(8, env.scheduler.soonCalls)
        }
    }

    @Test
    fun theDayIsAssembledFromAllItsRecords() {
        runBlocking {
            days.saveWeight(date, 2455)
            days.saveJournal(date, "Fine day")
            days.saveBloodPressure(date, 121, 79)

            val day = days.observeDay(date).first()

            assertEquals(2455, day.weight?.tenths)
            assertEquals("Fine day", day.journal?.note)
            assertEquals("121/79", day.bloodPressure?.label)
            assertNull(days.observeDay(date.minusDays(1)).first().weight)
        }
    }

    @Test
    fun suggestionsNeedAtLeastTheMinimumNumberOfCharacters() {
        runBlocking {
            env.db.foodDao().upsert(FoodEntry("f1", "Sandwich", 450, "2026-11-01", 1L))

            assertTrue(days.observeSuggestions("s").first().isEmpty())
            assertEquals("Sandwich", days.observeSuggestions("sa").first().single().name)
        }
    }

    @Test
    fun loggingAWeightTwiceKeepsOneRowAndOneQueuedChange() {
        runBlocking {
            days.saveWeight(date, 2000)
            days.saveWeight(date, 1990)

            val stored = days.observeDay(date).first().weight
            val queued = env.pending()

            assertEquals(1990, stored?.tenths)
            assertEquals(1, queued.size)
            assertEquals(stored?.uuid, queued.single().uuid)
        }
    }

    @Test
    fun loggingABloodPressureTwiceKeepsOneRowAndOneQueuedChange() {
        runBlocking {
            days.saveBloodPressure(date, 120, 80)
            days.saveBloodPressure(date, 130, 85)

            val stored = days.observeDay(date).first().bloodPressure

            assertEquals("130/85", stored?.label)
            assertEquals(1, env.pending().size)
        }
    }

    @Test
    fun loggingAJournalNoteTwiceKeepsOneRowAndOneQueuedChange() {
        runBlocking {
            days.saveJournal(date, "First")
            days.saveJournal(date, "Second")

            val stored = days.observeDay(date).first().journal

            assertEquals("Second", stored?.note)
            assertEquals(1, env.pending().size)
        }
    }

    @Test
    fun editingThenDeletingFoodLeavesOnlyTheDeleteQueued() {
        runBlocking {
            days.addFood(date, "Toast", 90)
            val uuid = days.observeDay(date).first().foods.single().uuid

            days.removeFood(uuid)

            val queued = env.pending().single()
            assertEquals(SyncOp.DELETE, queued.op)
            assertEquals(uuid, queued.uuid)
            assertNull(env.db.foodDao().find(uuid))
        }
    }

    @Test
    fun removingSomethingThatIsNotThereQueuesNothing() {
        runBlocking {
            days.removeWeight(date)
            days.removeBloodPressure(date)
            days.removeJournal(date)

            assertTrue(env.pending().isEmpty())
        }
    }

    @Test
    fun removingAWeightQueuesItsDelete() {
        runBlocking {
            days.saveWeight(date, 2000)
            val uuid = days.observeDay(date).first().weight!!.uuid

            days.removeWeight(date)

            val queued = env.pending().single()
            assertEquals(SyncOp.DELETE, queued.op)
            assertEquals(uuid, queued.uuid)
            assertNull(days.observeDay(date).first().weight)
        }
    }

    @Test
    fun theDayShowsTheLatestWeighInAndBloodPressure() {
        runBlocking {
            days.saveWeight(date.minusDays(5), 2000)
            days.saveWeight(date.minusDays(2), 1990)
            days.saveWeight(date.plusDays(1), 1800)
            days.saveBloodPressure(date.minusDays(3), 118, 76)

            val day = days.observeDay(date).first()

            assertEquals(1990, day.lastWeight?.tenths)
            assertEquals("2026-11-03", day.lastWeight?.date)
            assertEquals("118/76", day.lastBloodPressure?.label)
            assertEquals("2026-11-02", day.lastBloodPressure?.date)
        }
    }

    @Test
    fun aDaysOwnReadingsCountAsItsLastLogged() {
        runBlocking {
            days.saveWeight(date, 2000)
            days.saveBloodPressure(date, 120, 80)

            val day = days.observeDay(date).first()

            assertEquals(2000, day.lastWeight?.tenths)
            assertEquals("120/80", day.lastBloodPressure?.label)
        }
    }

    @Test
    fun loggingTheDayItselfUpdatesLastLoggedImmediately() {
        runBlocking {
            days.saveWeight(date.minusDays(7), 1710)
            assertEquals(1710, days.observeDay(date).first().lastWeight?.tenths)

            days.saveWeight(date, 1640)

            assertEquals(1640, days.observeDay(date).first().lastWeight?.tenths)
        }
    }

    @Test
    fun loggingANewerEntryOnAnEarlierDayUpdatesLastLogged() {
        runBlocking {
            days.saveWeight(date.minusDays(10), 2000)
            assertEquals(2000, days.observeDay(date).first().lastWeight?.tenths)

            days.saveWeight(date.minusDays(1), 1950)

            assertEquals(1950, days.observeDay(date).first().lastWeight?.tenths)
        }
    }
}
