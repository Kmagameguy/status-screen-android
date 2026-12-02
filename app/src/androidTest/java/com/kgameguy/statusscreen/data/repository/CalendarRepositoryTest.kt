package com.kgameguy.statusscreen.data.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kgameguy.statusscreen.testing.TestEnvironment
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class CalendarRepositoryTest {
    private val start = LocalDate.of(2026, 11, 1)
    private val end = LocalDate.of(2026, 11, 30)

    private lateinit var env: TestEnvironment

    @Before
    fun setUp() {
        env = TestEnvironment(ApplicationProvider.getApplicationContext<Context>())
    }

    @After
    fun tearDown() {
        env.close()
    }

    @Test
    fun everyFeatureReportsItsOwnDays() {
        runBlocking {
            env.days.addFood(LocalDate.of(2026, 11, 1), "Toast", 90)
            env.days.saveWeight(LocalDate.of(2026, 11, 2), 2000)
            env.days.saveBloodPressure(LocalDate.of(2026, 11, 3), 120, 80)
            env.days.saveJournal(LocalDate.of(2026, 11, 4), "Fine day")
            env.tags.create("Migraine")
            val tagUuid = env.db.tagDao().observeTags().first().single().uuid
            env.tags.setOnDay(tagUuid, LocalDate.of(2026, 11, 5), on = true)

            val logged = env.calendar.observeLoggedDates(start, end).first()

            assertEquals(setOf("2026-11-01"), logged.calories)
            assertEquals(setOf("2026-11-02"), logged.weight)
            assertEquals(setOf("2026-11-03"), logged.bloodPressure)
            assertEquals(setOf("2026-11-04"), logged.journal)
            assertEquals(setOf("2026-11-05"), logged.tags)
        }
    }

    @Test
    fun daysOutsideTheRangeAreLeftOut() {
        runBlocking {
            env.days.addFood(LocalDate.of(2026, 10, 31), "Old", 100)
            env.days.addFood(LocalDate.of(2026, 11, 1), "First", 100)
            env.days.addFood(LocalDate.of(2026, 11, 30), "Last", 100)
            env.days.addFood(LocalDate.of(2026, 12, 1), "Later", 100)

            val logged = env.calendar.observeLoggedDates(start, end).first()

            assertEquals(setOf("2026-11-01", "2026-11-30"), logged.calories)
        }
    }

    @Test
    fun aDayWithSeveralFoodsIsListedOnce() {
        runBlocking {
            env.days.addFood(LocalDate.of(2026, 11, 3), "Toast", 90)
            env.days.addFood(LocalDate.of(2026, 11, 3), "Toast", 90)
            env.days.addFood(LocalDate.of(2026, 11, 3), "Eggs", 140)

            val logged = env.calendar.observeLoggedDates(start, end).first()

            assertEquals(setOf("2026-11-03"), logged.calories)
        }
    }

    @Test
    fun anEmptyMonthHasNothingLogged() {
        runBlocking {
            val logged = env.calendar.observeLoggedDates(start, end).first()

            assertTrue(logged.calories.isEmpty())
            assertTrue(logged.weight.isEmpty())
            assertTrue(logged.bloodPressure.isEmpty())
            assertTrue(logged.journal.isEmpty())
            assertTrue(logged.tags.isEmpty())
        }
    }

    @Test
    fun removingTheLastEntryOfADayUnmarksIt() {
        runBlocking {
            env.days.saveWeight(LocalDate.of(2026, 11, 2), 2000)
            assertEquals(setOf("2026-11-02"), env.calendar.observeLoggedDates(start, end).first().weight)

            env.days.removeWeight(LocalDate.of(2026, 11, 2))

            assertTrue(env.calendar.observeLoggedDates(start, end).first().weight.isEmpty())
        }
    }
}
