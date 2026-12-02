package com.kgameguy.statusscreen.data.remote

import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.entity.WeightEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class SyncDataMapperTest {
    private val noon = Instant.parse("2026-11-05T12:00:00Z").toEpochMilli()

    @Test
    fun `deletions are reported with their type, including types the device doesn't store`() {
        val remote = WireAdapter.decodeChanges(
            """[{"op":"delete","type":"food_entry","uuid":"f1"},
                {"op":"delete","type":"medication","uuid":"m1"}]""",
        )

        assertEquals(listOf("food_entry" to "f1", "medication" to "m1"), remote.deletes)
    }

    @Test
    fun `a weigh-in the device can't read is skipped rather than breaking the sync`() {
        val remote = WireAdapter.decodeChanges(
            """[{"op":"upsert","type":"weight_entry","uuid":"w1","updated_at":"2026-11-05T12:00:00.500000Z",
                 "weight":"not a number","date":"2026-11-05"},
                {"op":"upsert","type":"food_entry","uuid":"f1","updated_at":"2026-11-05T12:00:00.500000Z",
                 "name":"Toast","calories":90,"date":"2026-11-05"}]""",
        )

        assertTrue(remote.records<WeightEntry>().isEmpty())
        assertEquals(1, remote.records<FoodEntry>().size)
    }

    @Test
    fun `a weigh-in with no weight at all is skipped too`() {
        val remote = WireAdapter.decodeChanges(
            """[{"op":"upsert","type":"weight_entry","uuid":"w1","updated_at":"2026-11-05T12:00:00.500000Z",
                 "date":"2026-11-05"}]""",
        )

        assertTrue(remote.records<WeightEntry>().isEmpty())
    }

    @Test
    fun `a weigh-in sent as a bare number is still understood`() {
        val remote = WireAdapter.decodeChanges(
            """[{"op":"upsert","type":"weight_entry","uuid":"w1","updated_at":"2026-11-05T12:00:00.500000Z",
                 "weight":245.5,"date":"2026-11-05"}]""",
        )

        assertEquals(WeightEntry("w1", 2455, "2026-11-05", noon + 500), remote.records<WeightEntry>().single())
    }

    @Test
    fun `a response with no rejected list means none were rejected`() {
        assertTrue(SyncDataMapper.decodeRejections(null).isEmpty())
    }

    @Test
    fun `settings the server didn't send stay null so the current values are kept`() {
        val settings = WireAdapter.decodeUser("""{"daily_calorie_goal":1800}""")

        assertEquals(1800, settings?.dailyCalorieGoal)
        assertNull(settings?.timezone)
        assertNull(settings?.weight)
    }

    @Test
    fun `a response with no settings block has no settings`() {
        assertNull(SyncDataMapper.decodeUser(null))
    }
}
