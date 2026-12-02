package com.kgameguy.statusscreen.data.local

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.entity.WeightEntry
import com.kgameguy.statusscreen.model.report.DayCalories
import com.kgameguy.statusscreen.testing.TestEnvironment
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReportDaoTest {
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
    fun reportDataCoversOnlyTheRangeAndSumsCaloriesPerDayInOrder() {
        runBlocking {
            val foods = env.db.foodDao()
            foods.upsert(FoodEntry("f0", "Old", 999, "2026-10-31", 1L))
            foods.upsert(FoodEntry("f1", "A", 100, "2026-11-01", 1L))
            foods.upsert(FoodEntry("f2", "B", 200, "2026-11-01", 1L))
            foods.upsert(FoodEntry("f3", "C", 50, "2026-11-02", 1L))
            foods.upsert(FoodEntry("f4", "Later", 999, "2026-11-03", 1L))

            val weights = env.db.weightDao()
            weights.upsert(WeightEntry("w0", 2100, "2026-10-31", 1L))
            weights.upsert(WeightEntry("w2", 1990, "2026-11-02", 1L))
            weights.upsert(WeightEntry("w1", 2000, "2026-11-01", 1L))

            val data = env.db.reportDao().loadReportData("2026-11-01", "2026-11-02")

            assertEquals(
                listOf(DayCalories("2026-11-01", 300), DayCalories("2026-11-02", 50)),
                data.dayCalories,
            )
            assertEquals(listOf("w1", "w2"), data.weights.map { entry -> entry.uuid })
        }
    }
}
