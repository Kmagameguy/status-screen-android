package com.kgameguy.statusscreen.data.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kgameguy.statusscreen.data.remote.LoginException
import com.kgameguy.statusscreen.data.remote.LoginProblem
import com.kgameguy.statusscreen.data.sync.SyncEngine
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.testing.FakeProfileStore
import com.kgameguy.statusscreen.testing.FakeRemote
import com.kgameguy.statusscreen.testing.FakeSessionStore
import com.kgameguy.statusscreen.testing.FakeSyncStateStore
import com.kgameguy.statusscreen.testing.TestEnvironment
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
class SessionRepositoryTest {
    private lateinit var env: TestEnvironment
    private lateinit var remote: FakeRemote
    private lateinit var session: FakeSessionStore
    private lateinit var syncState: FakeSyncStateStore
    private lateinit var profile: FakeProfileStore
    private lateinit var repository: RoomSessionRepository

    @Before
    fun setUp() {
        env       = TestEnvironment(ApplicationProvider.getApplicationContext<Context>())
        remote    = FakeRemote()
        session   = FakeSessionStore()
        syncState = FakeSyncStateStore()
        profile   = FakeProfileStore()

        val engine = SyncEngine(
            remote       = remote,
            session      = session,
            syncState    = syncState,
            profile      = profile,
            outbox       = env.outbox,
            registry     = env.registry,
            applier      = env.applier,
            transactions = env.transactions,
        )
        repository = RoomSessionRepository(
            database   = env.db,
            engine     = engine,
            remote     = remote,
            session    = session,
            syncState  = syncState,
            profile    = profile,
            scheduler  = env.scheduler,
            deviceName = "Test phone",
        )
    }

    @After
    fun tearDown() {
        env.close()
    }

    private fun food(uuid: String): FoodEntry {
        return FoodEntry(uuid = uuid, name = "Toast", calories = 90, date = "2026-11-05", updatedAt = 1L)
    }

    @Test
    fun anUnusableAddressIsRefusedWithoutCallingTheServer() {
        runBlocking {
            val result = repository.signIn("not a url", "me@example.com", "secret")

            assertEquals(SignInResult.InvalidServer, result)
            assertTrue(remote.loginCalls.isEmpty())
        }
    }

    @Test
    fun aMissingEmailOrPasswordIsRefusedWithoutCallingTheServer() {
        runBlocking {
            assertEquals(SignInResult.MissingCredentials, repository.signIn("server:1", "  ", "secret"))
            assertEquals(SignInResult.MissingCredentials, repository.signIn("server:1", "me@example.com", ""))
            assertTrue(remote.loginCalls.isEmpty())
        }
    }

    @Test
    fun signingInSavesTheLoginAndSetsUpAFullResync() {
        runBlocking {
            env.db.foodDao().upsert(food("f1"))
            syncState.cursor = "stale"
            session.accountEmail = "me@example.com"

            val result = repository.signIn("172.16.0.1:11232", "me@example.com", "secret")

            assertEquals(SignInResult.Success, result)
            assertEquals("http://172.16.0.1:11232", session.serverUrl)
            assertEquals("new-token", session.token)
            assertNull(syncState.cursor)
            assertEquals(listOf("f1"), env.pending().map { change -> change.uuid })
            assertEquals(1, env.scheduler.periodicCalls)
        }
    }

    @Test
    fun aDifferentAccountNeverInheritsTheDeviceData() {
        runBlocking {
            env.saveFood(food("f1"))
            session.accountEmail = "old@example.com"

            val result = repository.signIn("server:1", "new@example.com", "secret")

            assertEquals(SignInResult.Success, result)
            assertNull(env.db.foodDao().find("f1"))
            assertTrue(env.pending().isEmpty())
            assertEquals(1, session.clearCalls)
            assertEquals(1, syncState.clearCalls)
            assertEquals(1, profile.resetCalls)
            assertEquals("new@example.com", session.accountEmail)
        }
    }

    @Test
    fun theSameAccountKeepsItsDataEvenIfTheEmailIsCapitalisedDifferently() {
        runBlocking {
            env.saveFood(food("f1"))
            session.accountEmail = "Me@Example.com"

            repository.signIn("server:1", "me@example.com", "secret")

            assertEquals("f1", env.db.foodDao().find("f1")?.uuid)
            assertEquals(0, session.clearCalls)
        }
    }

    @Test
    fun wrongCredentialsChangeNothing() {
        runBlocking {
            env.saveFood(food("f1"))
            session.token = "old-token"
            session.accountEmail = "other@example.com"
            remote.loginError = LoginException(LoginProblem.BAD_CREDENTIALS)

            val result = repository.signIn("server:1", "new@example.com", "wrong")

            assertEquals(SignInResult.BadCredentials, result)
            assertEquals("old-token", session.token)
            assertEquals("f1", env.db.foodDao().find("f1")?.uuid)
            assertEquals(0, env.scheduler.periodicCalls)
        }
    }

    @Test
    fun throttlingAndOtherStatusesAreReportedDistinctly() {
        runBlocking {
            remote.loginError = LoginException(LoginProblem.TOO_MANY_ATTEMPTS)
            assertEquals(SignInResult.TooManyAttempts, repository.signIn("server:1", "a@b.c", "x"))

            remote.loginError = LoginException(LoginProblem.UNEXPECTED_STATUS, 502)
            assertEquals(SignInResult.UnexpectedStatus(502), repository.signIn("server:1", "a@b.c", "x"))
        }
    }

    @Test
    fun anUnreachableServerIsReportedWithItsAddress() {
        runBlocking {
            remote.loginError = IOException("no route")

            val result = repository.signIn("server:1", "a@b.c", "x")

            assertEquals(SignInResult.Unreachable("http://server:1", "no route"), result)
        }
    }

    @Test
    fun signingOutRevokesTheTokenStopsSyncingAndRemovesLocalData() {
        runBlocking {
            env.saveFood(food("f1"))
            session.token = "tok"

            repository.signOut()

            assertEquals(listOf("http://server" to "tok"), remote.logoutCalls)
            assertEquals(1, env.scheduler.cancelCalls)
            assertNull(env.db.foodDao().find("f1"))
            assertEquals(1, session.clearCalls)
            assertEquals(1, syncState.clearCalls)
            assertEquals(1, profile.resetCalls)
        }
    }

    @Test
    fun signingOutStillWorksWhenTheServerCannotBeReached() {
        runBlocking {
            env.saveFood(food("f1"))
            remote.logoutError = IOException("no route")

            repository.signOut()

            assertNull(env.db.foodDao().find("f1"))
            assertEquals(1, session.clearCalls)
        }
    }
}
