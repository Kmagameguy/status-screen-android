package com.kgameguy.statusscreen.data.sync

import com.kgameguy.statusscreen.data.local.outbox.PendingChange
import com.kgameguy.statusscreen.data.remote.Rejection
import com.kgameguy.statusscreen.model.sync.SyncOp
import com.kgameguy.statusscreen.model.sync.SyncType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RejectionPolicyTest {
    private fun pending(id: Long, uuid: String): PendingChange {
        return PendingChange(id = id, type = SyncType.FOOD, op = SyncOp.UPSERT, uuid = uuid)
    }

    private fun rejection(uuid: String, code: String, error: String = ""): Rejection {
        return Rejection(type = SyncType.FOOD, uuid = uuid, code = code, error = error)
    }

    @Test
    fun `keeps changes the server will never accept, with its explanation`() {
        val flagged = RejectionPolicy.toFlag(
            listOf(pending(1, "a")),
            listOf(rejection("a", "invalid", "Name can't be blank")),
        )

        assertEquals(mapOf(1L to "Name can't be blank"), flagged)
    }

    @Test
    fun `lets changes drop when the pull in the same response repairs them`() {
        val sent = listOf(pending(1, "a"), pending(2, "b"))

        val flagged = RejectionPolicy.toFlag(sent, listOf(rejection("a", "superseded"), rejection("b", "deleted")))

        assertTrue(flagged.isEmpty())
    }

    @Test
    fun `treats an unknown code as permanent so nothing is lost silently`() {
        val flagged = RejectionPolicy.toFlag(listOf(pending(1, "a")), listOf(rejection("a", "something_new", "huh")))

        assertEquals(setOf(1L), flagged.keys)
    }

    @Test
    fun `falls back to the code when the server gave no explanation`() {
        val flagged = RejectionPolicy.toFlag(listOf(pending(1, "a")), listOf(rejection("a", "conflict")))

        assertEquals("conflict", flagged[1L])
    }

    @Test
    fun `ignores rejections for changes that were not in this batch`() {
        val flagged = RejectionPolicy.toFlag(listOf(pending(1, "a")), listOf(rejection("zzz", "invalid", "x")))

        assertTrue(flagged.isEmpty())
    }
}
