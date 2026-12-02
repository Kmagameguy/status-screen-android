package com.kgameguy.statusscreen.data.sync

import android.content.Context
import androidx.room3.useReaderConnection
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kgameguy.statusscreen.data.remote.requireString
import com.kgameguy.statusscreen.data.sync.record.RecordSync
import com.kgameguy.statusscreen.testing.SamplePair
import com.kgameguy.statusscreen.testing.Samples
import com.kgameguy.statusscreen.testing.TestEnvironment
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecordSyncTest {
    private val notSynced = setOf("pending_changes")

    private lateinit var env: TestEnvironment

    @Before
    fun setUp() {
        env = TestEnvironment(ApplicationProvider.getApplicationContext<Context>())
    }

    @After
    fun tearDown() {
        env.close()
    }

    private fun sample(handler: RecordSync<*>): SamplePair {
        return Samples.byType.getValue(handler.type)
    }

    private suspend fun userTables(): Set<String> {
        val names = mutableSetOf<String>()
        env.db.useReaderConnection { connection ->
            connection.usePrepared("SELECT name FROM sqlite_master WHERE type = 'table'") { statement ->
                while (statement.step()) {
                    val name = statement.getText(0)
                    val infrastructure = name.startsWith("sqlite_") ||
                            name.startsWith("android_") ||
                            name.startsWith("room_")
                    if (!infrastructure) {
                        names.add(name)
                    }
                }
            }
        }
        return names
    }

    @Test
    fun everyTableIsEitherSyncedByAHandlerOrKnownNotToBe() {
        runBlocking {
            val synced = env.registry.handlers.map { handler -> handler.tableName }.toSet()
            val tables = userTables()

            val undecided = tables - synced - notSynced
            assertTrue("These tables have no sync handler: $undecided", undecided.isEmpty())

            val missing = synced - tables
            assertTrue("These handlers name tables that don't exist: $missing", missing.isEmpty())
        }
    }

    @Test
    fun noTwoHandlersShareATable() {
        val tables = env.registry.handlers.map { handler -> handler.tableName }

        assertEquals(tables.size, tables.toSet().size)
    }

    @Test
    fun everyRegisteredTypeHasATestSample() {
        val registered = env.registry.handlers.map { handler -> handler.type }.toSet()

        assertEquals(registered, Samples.byType.keys)
    }

    @Test
    fun theRegistryAndTheCodecsAgreeOnTheTypes() {
        assertEquals(
            env.codecs.all.map { codec -> codec.type },
            env.registry.handlers.map { handler -> handler.type },
        )
    }

    @Test
    fun everyTypeSurvivesTheTripToTheServerAndBack() {
        for (handler in env.registry.handlers) {
            val original = sample(handler).original

            val sent = handler.codec.encodeAny(original)
            val echoed = JsonObject(sent + ("updated_at" to sent.getValue("client_updated_at")))

            assertEquals(handler.type, original, handler.codec.decode(echoed))
        }
    }

    @Test
    fun everyTypeCanBeStoredFoundEncodedAndListed() {
        runBlocking {
            for (handler in env.registry.handlers) {
                val original = sample(handler).original

                env.serverSends(records = listOf(original))

                assertEquals(handler.type, original, handler.store.find(original.uuid))
                assertTrue(handler.type, original.uuid in handler.store.allUuids())
                assertEquals(original.uuid, handler.encodeCurrent(original.uuid)?.requireString("uuid"))
            }
        }
    }

    @Test
    fun aServerVersionReplacesTheLocalOneWhenNothingIsWaitingToBeSent() {
        runBlocking {
            for (handler in env.registry.handlers) {
                val pair = sample(handler)

                env.serverSends(records = listOf(pair.original))
                env.serverSends(records = listOf(pair.changed))

                assertEquals(handler.type, pair.changed, handler.store.find(pair.original.uuid))
            }
        }
    }

    @Test
    fun aRecordWithUnsentChangesIsNeverOverwrittenByTheServer() {
        runBlocking {
            for (handler in env.registry.handlers) {
                val pair = sample(handler)
                env.serverSends(records = listOf(pair.original))
                env.outbox.enqueueUpsert(handler.type, pair.original.uuid)

                env.serverSends(records = listOf(pair.changed))

                assertEquals(handler.type, pair.original, handler.store.find(pair.original.uuid))
            }
        }
    }

    @Test
    fun aServerDeleteRemovesTheRecordAndDropsItsQueuedChange() {
        runBlocking {
            for (handler in env.registry.handlers) {
                val original = sample(handler).original
                env.serverSends(records = listOf(original))
                env.outbox.enqueueUpsert(handler.type, original.uuid)

                env.serverSends(deletes = listOf(handler.type to original.uuid))

                assertNull(handler.type, handler.store.find(original.uuid))
                assertFalse(handler.type, env.outbox.hasPending(handler.type, original.uuid))
            }
        }
    }

    @Test
    fun anUnknownTypeIsNotAnError() {
        assertNull(env.registry.forType("medication"))
        assertNotNull(env.registry.forType(env.registry.handlers.first().type))
    }
}
