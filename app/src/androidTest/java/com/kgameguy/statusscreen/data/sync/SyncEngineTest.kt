package com.kgameguy.statusscreen.data.sync

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kgameguy.statusscreen.data.remote.ApiException
import com.kgameguy.statusscreen.data.remote.AuthException
import com.kgameguy.statusscreen.data.remote.CursorResetException
import com.kgameguy.statusscreen.data.remote.Rejection
import com.kgameguy.statusscreen.data.remote.requireString
import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.entity.JournalEntry
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.entity.WeightEntry
import com.kgameguy.statusscreen.model.settings.RemoteSettings
import com.kgameguy.statusscreen.model.sync.SyncOp
import com.kgameguy.statusscreen.model.sync.SyncResult
import com.kgameguy.statusscreen.testing.FakeProfileStore
import com.kgameguy.statusscreen.testing.FakeRemote
import com.kgameguy.statusscreen.testing.FakeSessionStore
import com.kgameguy.statusscreen.testing.FakeSyncStateStore
import com.kgameguy.statusscreen.testing.Samples
import com.kgameguy.statusscreen.testing.TestEnvironment
import com.kgameguy.statusscreen.testing.remoteChanges
import com.kgameguy.statusscreen.testing.syncResponse
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class SyncEngineTest {
    private val day = "2026-11-05"

    private lateinit var env: TestEnvironment
    private lateinit var remote: FakeRemote
    private lateinit var session: FakeSessionStore
    private lateinit var syncState: FakeSyncStateStore
    private lateinit var profile: FakeProfileStore

    @Before
    fun setUp() {
        env       = TestEnvironment(ApplicationProvider.getApplicationContext<Context>())
        remote    = FakeRemote()
        session   = FakeSessionStore()
        syncState = FakeSyncStateStore()
        profile   = FakeProfileStore()
    }

    @After
    fun tearDown() {
        env.close()
    }

    private fun engine(batchLimit: Int = SyncEngine.DEFAULT_BATCH_LIMIT): SyncEngine {
        return SyncEngine(
            remote       = remote,
            session      = session,
            syncState    = syncState,
            profile      = profile,
            outbox       = env.outbox,
            registry     = env.registry,
            applier      = env.applier,
            transactions = env.transactions,
            batchLimit   = batchLimit,
        )
    }

    private fun food(uuid: String, calories: Int = 90): FoodEntry {
        return FoodEntry(uuid = uuid, name = "Toast", calories = calories, date = day, updatedAt = 1L)
    }

    @Test
    fun acceptedChangesAreSentClearedAndTheCursorAdvances() {
        runBlocking {
            env.saveFood(food("f1"))
            remote.willReturn(syncResponse("c1"))

            val result = engine().sync()

            assertEquals(SyncResult.Success(1), result)
            assertEquals("f1", remote.syncCalls.single().changes.single().requireString("uuid"))
            assertTrue(env.pending().isEmpty())
            assertEquals("c1", syncState.cursor)
        }
    }

    @Test
    fun theServersChangesAndSettingsAreApplied() {
        runBlocking {
            val incoming = remoteChanges(listOf(food("from-web", calories = 300)))
            val user = RemoteSettings(dailyCalorieGoal = 1800)
            remote.willReturn(syncResponse("c1", remote = incoming, user = user))

            engine().sync()

            assertEquals(300, env.db.foodDao().find("from-web")?.calories)
            assertEquals(1800, profile.merged.single()?.dailyCalorieGoal)
        }
    }

    @Test
    fun theCursorDoesNotAdvanceWhileABacklogIsStillDraining() {
        runBlocking {
            syncState.cursor = "old"
            for (number in 1..3) {
                env.saveFood(food("f$number"))
            }
            remote.willReturn(syncResponse("c1"))
            remote.willReturn(syncResponse("c2"))

            val result = engine(batchLimit = 2).sync()

            assertEquals(SyncResult.Success(3), result)
            assertEquals(listOf<String?>("old", "old"), remote.syncCalls.map { call -> call.cursor })
            assertEquals(listOf<String?>(null, "c2"), syncState.recorded)
            assertEquals("c2", syncState.cursor)
            assertTrue(env.pending().isEmpty())
        }
    }

    @Test
    fun aBacklogIsSentInBatchesNoLargerThanTheLimit() {
        runBlocking {
            for (number in 1..5) {
                env.saveFood(food("f$number"))
            }

            engine(batchLimit = 2).sync()

            assertEquals(listOf(2, 2, 1), remote.syncCalls.map { call -> call.changes.size })
        }
    }

    @Test
    fun aCursorResetForgetsTheCursorAndResendsEverythingWeHold() {
        runBlocking {
            env.db.foodDao().upsert(food("f1"))
            syncState.cursor = "stale"
            remote.willThrow(CursorResetException())
            remote.willReturn(syncResponse("fresh"))

            val result = engine().sync()

            assertEquals(SyncResult.Success(1), result)
            assertEquals(listOf<String?>("stale", null), remote.syncCalls.map { call -> call.cursor })
            assertEquals("f1", remote.syncCalls.last().changes.single().requireString("uuid"))
            assertEquals("fresh", syncState.cursor)
        }
    }

    @Test
    fun aRevokedLoginClearsTheTokenButKeepsTheData() {
        runBlocking {
            env.saveFood(food("f1"))
            remote.willThrow(AuthException())

            val result = engine().sync()

            assertEquals(SyncResult.AuthFailed, result)
            assertNull(session.token)
            assertEquals(1, env.pending().size)
            assertEquals("f1", env.db.foodDao().find("f1")?.uuid)
        }
    }

    @Test
    fun beingOfflineLeavesTheOutboxAndCursorUntouched() {
        runBlocking {
            syncState.cursor = "old"
            env.saveFood(food("f1"))
            remote.willThrow(IOException("no route"))

            val result = engine().sync()

            assertEquals(SyncResult.Offline("no route"), result)
            assertEquals(1, env.pending().size)
            assertEquals("old", syncState.cursor)
            assertTrue(syncState.recorded.isEmpty())
            assertTrue(profile.merged.isEmpty())
        }
    }

    @Test
    fun anUnexpectedServerErrorIsReportedAndNothingIsLost() {
        runBlocking {
            env.saveFood(food("f1"))
            remote.willThrow(ApiException(500))

            val result = engine().sync()

            assertEquals(SyncResult.Failed("HTTP 500"), result)
            assertEquals(1, env.pending().size)
        }
    }

    @Test
    fun withoutALoginNothingIsSent() {
        runBlocking {
            session.token = null
            env.saveFood(food("f1"))

            val result = engine().sync()

            assertEquals(SyncResult.NotSignedIn, result)
            assertTrue(remote.syncCalls.isEmpty())
        }
    }

    @Test
    fun changesTheServerWillNeverAcceptAreKeptAndFlaggedButRepairedOnesAreDropped() {
        runBlocking {
            env.saveFood(food("f1"))
            env.saveFood(food("f2"))
            val refused = listOf(
                Rejection("food_entry", "f1", "invalid", "Name can't be blank"),
                Rejection("food_entry", "f2", "superseded", "the server has a newer version"),
            )
            remote.willReturn(syncResponse("c1", rejected = refused))

            engine().sync()

            assertTrue(env.pending().isEmpty())
            assertEquals(1, env.outbox.observeFlaggedCount().first())
            assertEquals("f1", env.db.foodDao().find("f1")?.uuid)
        }
    }

    @Test
    fun aDeletedRecordIsSentAsADeleteWithoutLookingItUp() {
        runBlocking {
            env.saveFood(food("f1"))
            env.days.removeFood("f1")
            remote.willReturn(syncResponse("c1"))

            engine().sync()

            val change = remote.syncCalls.single().changes.single()
            assertEquals(SyncOp.DELETE, change.requireString("op"))
            assertEquals("f1", change.requireString("uuid"))
        }
    }

    @Test
    fun aFullResyncReannouncesEveryLocalRecordAndClearsFlags() {
        runBlocking {
            val dao = env.db
            dao.foodDao().upsert(food("f1"))
            dao.weightDao().upsert(WeightEntry("w1", 2000, day, 1L))
            dao.bloodPressureDao().upsert(BloodPressureReading("b1", 120, 80, day, 1L))
            dao.journalDao().upsert(JournalEntry("j1", "Fine day", day, 1L))
            dao.tagDao().upsertTag(Tag("t1", "Migraine", 1L))
            dao.tagDao().upsertDayTag(DayTag("d1", "t1", day, 1L))
            env.saveFood(food("f2"))
            env.outbox.flag(env.pending().single().id, "refused earlier")
            syncState.cursor = "stale"

            engine().prepareFullResync()

            val queued = env.pending()
            assertEquals(setOf("f1", "w1", "b1", "j1", "t1", "d1", "f2"), queued.map { change -> change.uuid }.toSet())
            assertTrue(queued.all { change -> change.op == SyncOp.UPSERT })
            assertEquals(0, env.outbox.observeFlaggedCount().first())
            assertNull(syncState.cursor)
        }
    }

    @Test
    fun aFullResyncReannouncesEveryTypeWeHold() {
        runBlocking {
            env.serverSends(records = env.registry.handlers.map { handler -> Samples.byType.getValue(handler.type).original })

            engine().prepareFullResync()

            val queued = env.pending().map { change -> change.type to change.uuid }.toSet()
            val expected = env.registry.handlers
                .map { handler -> handler.type to Samples.byType.getValue(handler.type).original.uuid }
                .toSet()
            assertEquals(expected, queued)
        }
    }
}
