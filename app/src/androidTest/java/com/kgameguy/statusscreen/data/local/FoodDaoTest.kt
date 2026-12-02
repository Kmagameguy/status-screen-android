package com.kgameguy.statusscreen.data.local

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kgameguy.statusscreen.model.day.FoodSearch
import com.kgameguy.statusscreen.model.day.FoodSuggestion
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.testing.TestEnvironment
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FoodDaoTest {
    private lateinit var env: TestEnvironment

    private val dao
        get() = env.db.foodDao()

    @Before
    fun setUp() {
        env = TestEnvironment(ApplicationProvider.getApplicationContext<Context>())
    }

    @After
    fun tearDown() {
        env.close()
    }

    private fun foodNamed(uuid: String, name: String, calories: Int, date: String): FoodEntry {
        return FoodEntry(uuid = uuid, name = name, calories = calories, date = date, updatedAt = 1L)
    }

    private suspend fun suggestionsFor(query: String): List<FoodSuggestion> {
        val pattern = FoodSearch.containsPattern(query)
        return dao.observeSuggestions(pattern, FoodSearch.MAX_RESULTS).first()
    }

    @Test
    fun suggestionsMatchAnywhereInTheNameIgnoringCase() {
        runBlocking {
            dao.upsert(foodNamed("f1", "Chicken Sandwich", 450, "2026-11-01"))
            dao.upsert(foodNamed("f2", "Tacos", 600, "2026-11-01"))

            val found = suggestionsFor("SAND")

            assertEquals(listOf("Chicken Sandwich"), found.map { suggestion -> suggestion.name })
        }
    }

    @Test
    fun theSameNameAndCaloriesAppearOnceAtTheirMostRecentUse() {
        runBlocking {
            dao.upsert(foodNamed("f1", "Toast", 90, "2026-11-01"))
            dao.upsert(foodNamed("f2", "toast", 90, "2026-11-04"))

            val found = suggestionsFor("toast")

            assertEquals(1, found.size)
            assertEquals("2026-11-04", found.single().lastDate)
        }
    }

    @Test
    fun theSameNameWithDifferentCaloriesAreSeparateChoices() {
        runBlocking {
            dao.upsert(foodNamed("f1", "Hot Dog", 400, "2026-11-01"))
            dao.upsert(foodNamed("f2", "Hot Dog", 600, "2026-11-02"))

            val found = suggestionsFor("hot dog")

            assertEquals(setOf(400, 600), found.map { suggestion -> suggestion.calories }.toSet())
        }
    }

    @Test
    fun theMostRecentlyUsedSuggestionComesFirst() {
        runBlocking {
            dao.upsert(foodNamed("f1", "Apple", 95, "2026-11-01"))
            dao.upsert(foodNamed("f2", "Apple Pie", 300, "2026-11-04"))

            val found = suggestionsFor("apple")

            assertEquals(listOf("Apple Pie", "Apple"), found.map { suggestion -> suggestion.name })
        }
    }

    @Test
    fun percentAndUnderscoreInTheQueryAreTakenLiterally() {
        runBlocking {
            dao.upsert(foodNamed("f1", "100% Juice", 120, "2026-11-01"))
            dao.upsert(foodNamed("f2", "Tacos", 600, "2026-11-01"))
            dao.upsert(foodNamed("f3", "a_b", 10, "2026-11-01"))
            dao.upsert(foodNamed("f4", "axb", 10, "2026-11-01"))

            assertEquals(listOf("100% Juice"), suggestionsFor("%").map { suggestion -> suggestion.name })
            assertEquals(listOf("a_b"), suggestionsFor("a_b").map { suggestion -> suggestion.name })
        }
    }

    @Test
    fun suggestionsAreCappedAtTheLimit() {
        runBlocking {
            for (number in 1..20) {
                dao.upsert(foodNamed("f$number", "Snack $number", number, "2026-11-01"))
            }

            assertEquals(FoodSearch.MAX_RESULTS, suggestionsFor("snack").size)
        }
    }
}
