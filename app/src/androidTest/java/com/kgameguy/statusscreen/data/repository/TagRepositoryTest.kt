package com.kgameguy.statusscreen.data.repository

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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class TagRepositoryTest {
    private val date = LocalDate.of(2026, 11, 5)

    private lateinit var env: TestEnvironment

    private val tags
        get() = env.tags

    @Before
    fun setUp() {
        env = TestEnvironment(ApplicationProvider.getApplicationContext<Context>())
    }

    @After
    fun tearDown() {
        env.close()
    }

    private suspend fun onlyTagUuid(): String {
        return env.db.tagDao().observeTags().first().single().uuid
    }

    @Test
    fun creatingATagRequestsASyncButARefusedOneDoesNot() {
        runBlocking {
            assertEquals(TagResult.DONE, tags.create("Migraine"))
            assertEquals(1, env.scheduler.soonCalls)

            assertEquals(TagResult.NAME_TAKEN, tags.create("migraine"))
            assertEquals(1, env.scheduler.soonCalls)
        }
    }

    @Test
    fun aTagNameThatDiffersOnlyByCaseIsRefused() {
        runBlocking {
            assertEquals(TagResult.DONE, tags.create("Migraine"))
            assertEquals(TagResult.NAME_TAKEN, tags.create("migraine"))

            assertEquals(1, env.db.tagDao().observeTags().first().size)
        }
    }

    @Test
    fun aTagMayBeRenamedToADifferentCapitalisationOfItsOwnName() {
        runBlocking {
            tags.create("Migraine")
            val uuid = onlyTagUuid()

            assertEquals(TagResult.DONE, tags.rename(uuid, "MIGRAINE"))

            assertEquals("MIGRAINE", env.db.tagDao().findTag(uuid)?.name)
        }
    }

    @Test
    fun aTagCannotBeRenamedOntoAnotherTagsName() {
        runBlocking {
            tags.create("Migraine")
            tags.create("Allergies")
            val allergies = env.db.tagDao().observeTags().first().first { tag -> tag.name == "Allergies" }

            assertEquals(TagResult.NAME_TAKEN, tags.rename(allergies.uuid, "migraine"))

            assertEquals("Allergies", env.db.tagDao().findTag(allergies.uuid)?.name)
        }
    }

    @Test
    fun renamingATagThatIsGoneIsReported() {
        runBlocking {
            assertEquals(TagResult.NOT_FOUND, tags.rename("nope", "Anything"))
        }
    }

    @Test
    fun dayTagChangesAreSentAfterTagChangesEvenWhenQueuedFirst() {
        runBlocking {
            tags.create("Migraine")
            val tagUuid = onlyTagUuid()
            tags.setOnDay(tagUuid, date, on = true)
            tags.rename(tagUuid, "Headache")

            val types = env.pending().map { change -> change.type }

            assertEquals(listOf(SyncType.TAG, SyncType.DAY_TAG), types)
        }
    }

    @Test
    fun togglingATagOnADayQueuesTheDayTag() {
        runBlocking {
            tags.create("Migraine")
            val tagUuid = onlyTagUuid()

            tags.setOnDay(tagUuid, date, on = true)

            assertEquals(1, env.db.tagDao().observeDayTags(date.toString()).first().size)
            val queued = env.pending().map { change -> change.type to change.op }
            assertTrue((SyncType.DAY_TAG to SyncOp.UPSERT) in queued)
        }
    }

    @Test
    fun togglingADayTagOnAndOffQueuesAnUpsertThenAReplacingDelete() {
        runBlocking {
            tags.create("Migraine")
            val tagUuid = onlyTagUuid()

            tags.setOnDay(tagUuid, date, on = true)
            assertEquals(1, env.db.tagDao().observeDayTags(date.toString()).first().size)

            tags.setOnDay(tagUuid, date, on = false)
            assertTrue(env.db.tagDao().observeDayTags(date.toString()).first().isEmpty())

            val dayTagChanges = env.pending().filter { change -> change.type == SyncType.DAY_TAG }
            assertEquals(listOf(SyncOp.DELETE), dayTagChanges.map { change -> change.op })
        }
    }

    @Test
    fun turningADayTagOnTwiceDoesNotDuplicateIt() {
        runBlocking {
            tags.create("Migraine")
            val tagUuid = onlyTagUuid()

            tags.setOnDay(tagUuid, date, on = true)
            tags.setOnDay(tagUuid, date, on = true)

            assertEquals(1, env.db.tagDao().observeDayTags(date.toString()).first().size)
        }
    }

    @Test
    fun deletingATagRemovesItsDaysLocallyButQueuesOnlyTheTagDelete() {
        runBlocking {
            tags.create("Migraine")
            val tagUuid = onlyTagUuid()
            tags.setOnDay(tagUuid, date, on = true)

            tags.delete(tagUuid)

            assertTrue(env.db.tagDao().observeTags().first().isEmpty())
            assertTrue(env.db.tagDao().observeDayTags(date.toString()).first().isEmpty())

            val queued = env.pending().map { change -> change.type to change.op }
            assertEquals(listOf(SyncType.TAG to SyncOp.DELETE), queued)
        }
    }
}
