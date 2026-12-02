package com.kgameguy.statusscreen.data.local

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.sync.SyncType
import com.kgameguy.statusscreen.testing.TestEnvironment
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionRunnerTest {
    private lateinit var env: TestEnvironment

    @Before
    fun setUp() {
        env = TestEnvironment(ApplicationProvider.getApplicationContext<Context>())
    }

    @After
    fun tearDown() {
        env.close()
    }

    private fun food(uuid: String): FoodEntry {
        return FoodEntry(uuid = uuid, name = "Toast", calories = 90, date = "2026-11-05", updatedAt = 1L)
    }

    @Test
    fun aBlockThatThrowsRollsBackWritesMadeThroughEveryDao() {
        runBlocking {
            try {
                env.transactions.inTransaction {
                    env.db.foodDao().upsert(food("f1"))
                    env.outbox.enqueueUpsert(SyncType.FOOD, "f1")
                    throw IllegalStateException("boom")
                }
            } catch (expected: IllegalStateException) {
                // no-op
            }

            assertNull(env.db.foodDao().find("f1"))
            assertTrue(env.pending().isEmpty())
        }
    }

    @Test
    fun aBlockThatFinishesCommitsEverythingAndReturnsItsResult() {
        runBlocking {
            val result = env.transactions.inTransaction {
                env.db.foodDao().upsert(food("f1"))
                env.outbox.enqueueUpsert(SyncType.FOOD, "f1")
                "done"
            }

            assertEquals("done", result)
            assertEquals("f1", env.db.foodDao().find("f1")?.uuid)
            assertEquals(1, env.pending().size)
        }
    }
}
