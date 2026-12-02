package com.kgameguy.statusscreen.data.local

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kgameguy.statusscreen.model.sync.SyncOp
import com.kgameguy.statusscreen.model.sync.SyncType
import com.kgameguy.statusscreen.testing.TestEnvironment
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OutboxTest {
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
    fun queueingTheSameRecordAgainKeepsOneEntry() {
        runBlocking {
            env.outbox.enqueueUpsert(SyncType.FOOD, "f1")
            env.outbox.enqueueUpsert(SyncType.FOOD, "f1")

            assertEquals(1, env.pending().size)
        }
    }

    @Test
    fun aDeleteReplacesAnEarlierUpsertOfTheSameRecord() {
        runBlocking {
            env.outbox.enqueueUpsert(SyncType.FOOD, "f1")
            env.outbox.enqueueDelete(SyncType.FOOD, "f1")

            val queued = env.pending().single()

            assertEquals(SyncOp.DELETE, queued.op)
        }
    }

    @Test
    fun flaggedChangesAreNotResentUntilTheRecordIsQueuedAgain() {
        runBlocking {
            env.outbox.enqueueUpsert(SyncType.FOOD, "f1")
            env.outbox.flag(env.pending().single().id, "Name can't be blank")

            assertTrue(env.pending().isEmpty())
            assertEquals(1, env.outbox.observeFlaggedCount().first())

            env.outbox.enqueueUpsert(SyncType.FOOD, "f1")

            assertEquals(1, env.pending().size)
            assertEquals(0, env.outbox.observeFlaggedCount().first())
        }
    }

    @Test
    fun retryingFlaggedChangesQueuesThemAgain() {
        runBlocking {
            env.outbox.enqueueUpsert(SyncType.FOOD, "f1")
            env.outbox.flag(env.pending().single().id, "nope")

            env.outbox.clearFlags()

            assertEquals(1, env.pending().size)
        }
    }

    @Test
    fun childRecordsAreSentAfterTheirParentsEvenWhenQueuedFirst() {
        runBlocking {
            env.outbox.enqueueUpsert(SyncType.DAY_TAG, "d1")
            env.outbox.enqueueUpsert(SyncType.TAG, "t1")

            val types = env.pending().map { change -> change.type }

            assertEquals(listOf(SyncType.TAG, SyncType.DAY_TAG), types)
        }
    }

    @Test
    fun hasPendingIgnoresOtherRecords() {
        runBlocking {
            env.outbox.enqueueUpsert(SyncType.FOOD, "f1")

            assertTrue(env.outbox.hasPending(SyncType.FOOD, "f1"))
            assertFalse(env.outbox.hasPending(SyncType.FOOD, "f2"))
            assertFalse(env.outbox.hasPending(SyncType.WEIGHT, "f1"))
        }
    }

    @Test
    fun theBatchLimitIsRespected() {
        runBlocking {
            for (number in 1..5) {
                env.outbox.enqueueUpsert(SyncType.FOOD, "f$number")
            }

            assertEquals(3, env.outbox.next(3).size)
        }
    }
}
