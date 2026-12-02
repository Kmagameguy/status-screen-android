package com.kgameguy.statusscreen.data.remote

import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.entity.JournalEntry
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.settings.RemoteSettings
import com.kgameguy.statusscreen.model.entity.WeightEntry
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.Instant

class WireFormatGoldenTest {
    private val noon = Instant.parse("2026-11-05T12:00:00Z").toEpochMilli()
    private val server = MockWebServer()
    private val api = SyncApi()

    private val foodWire = """
        {"type":"food_entry","op":"upsert","uuid":"f1","client_updated_at":"2026-11-05T12:00:00Z",
         "name":"Toast","calories":90,"date":"2026-11-05"}
    """.trimIndent()

    private val serverChanges = """
        [
          {"op":"upsert","type":"food_entry","uuid":"f1","updated_at":"2026-11-05T12:00:00.500000Z",
           "name":"Toast","calories":90,"date":"2026-11-05"},
          {"op":"upsert","type":"weight_entry","uuid":"w1","updated_at":"2026-11-05T12:00:00.500000Z",
           "weight":"245.5","date":"2026-11-05"},
          {"op":"upsert","type":"blood_pressure_reading","uuid":"b1","updated_at":"2026-11-05T12:00:00.500000Z",
           "systolic":121,"diastolic":79,"date":"2026-11-05"},
          {"op":"upsert","type":"journal_entry","uuid":"j1","updated_at":"2026-11-05T12:00:00.500000Z",
           "note":null,"date":"2026-11-05"},
          {"op":"upsert","type":"tag","uuid":"t1","updated_at":"2026-11-05T12:00:00.500000Z",
           "name":"Migraine"},
          {"op":"upsert","type":"day_tag","uuid":"d1","updated_at":"2026-11-05T12:00:00.500000Z",
           "tag_uuid":"t1","date":"2026-11-05"},
          {"op":"upsert","type":"medication","uuid":"m1","updated_at":"2026-11-05T12:00:00.500000Z",
           "name":"Aspirin"},
          {"op":"delete","type":"food_entry","uuid":"f0"}
        ]
    """.trimIndent()

    private val serverResponse = """
        {
          "cursor": "7",
          "changes": $serverChanges,
          "rejected": [
            {"type":"food_entry","uuid":"f2","code":"conflict","error":"Not allowed"},
            {"type":"tag","uuid":"t9"}
          ],
          "user": {
            "daily_calorie_goal": 1800,
            "timezone": "America/New_York",
            "calorie_tracking_enabled": true,
            "weight_tracking_enabled": false,
            "blood_pressure_tracking_enabled": true,
            "journaling_enabled": false,
            "tagging_enabled": true
          }
        }
    """.trimIndent()

    @Before
    fun startServer() {
        server.start()
    }

    @After
    fun stopServer() {
        server.shutdown()
    }

    private fun baseUrl(): String {
        return server.url("/").toString().trimEnd('/')
    }

    private fun reply(code: Int, body: String) {
        server.enqueue(MockResponse().setResponseCode(code).setBody(body))
    }

    @Test
    fun `a food entry is sent as exactly these fields`() {
        val wire = WireAdapter.encodeUpsert(FoodEntry("f1", "Toast", 90, "2026-11-05", noon))

        WireAdapter.assertJsonEquals(foodWire, wire)
    }

    @Test
    fun `a weigh-in is sent as a decimal string`() {
        val wire = WireAdapter.encodeUpsert(WeightEntry("w1", 2455, "2026-11-05", noon))

        WireAdapter.assertJsonEquals(
            """{"type":"weight_entry","op":"upsert","uuid":"w1","client_updated_at":"2026-11-05T12:00:00Z",
                "weight":"245.5","date":"2026-11-05"}""",
            wire,
        )
    }

    @Test
    fun `a blood pressure reading is sent as two integers`() {
        val wire = WireAdapter.encodeUpsert(BloodPressureReading("b1", 121, 79, "2026-11-05", noon))

        WireAdapter.assertJsonEquals(
            """{"type":"blood_pressure_reading","op":"upsert","uuid":"b1","client_updated_at":"2026-11-05T12:00:00Z",
                "systolic":121,"diastolic":79,"date":"2026-11-05"}""",
            wire,
        )
    }

    @Test
    fun `a journal entry is sent with its note and date`() {
        val wire = WireAdapter.encodeUpsert(JournalEntry("j1", "Good day", "2026-11-05", noon))

        WireAdapter.assertJsonEquals(
            """{"type":"journal_entry","op":"upsert","uuid":"j1","client_updated_at":"2026-11-05T12:00:00Z",
                "note":"Good day","date":"2026-11-05"}""",
            wire,
        )
    }

    @Test
    fun `a tag is sent with only its name`() {
        val wire = WireAdapter.encodeUpsert(Tag("t1", "Migraine", noon))

        WireAdapter.assertJsonEquals(
            """{"type":"tag","op":"upsert","uuid":"t1","client_updated_at":"2026-11-05T12:00:00Z",
                "name":"Migraine"}""",
            wire,
        )
    }

    @Test
    fun `a day tag names its tag by uuid`() {
        val wire = WireAdapter.encodeUpsert(DayTag("d1", "t1", "2026-11-05", noon))

        WireAdapter.assertJsonEquals(
            """{"type":"day_tag","op":"upsert","uuid":"d1","client_updated_at":"2026-11-05T12:00:00Z",
                "tag_uuid":"t1","date":"2026-11-05"}""",
            wire,
        )
    }

    @Test
    fun `the edit time keeps its milliseconds`() {
        val wire = WireAdapter.encodeUpsert(FoodEntry("f1", "Toast", 90, "2026-11-05", noon + 500))

        WireAdapter.assertJsonEquals(
            """{"type":"food_entry","op":"upsert","uuid":"f1","client_updated_at":"2026-11-05T12:00:00.500Z",
                "name":"Toast","calories":90,"date":"2026-11-05"}""",
            wire,
        )
    }

    @Test
    fun `a delete carries only its type, operation and uuid`() {
        val wire = WireAdapter.encodeDelete("food_entry", "f1")

        WireAdapter.assertJsonEquals("""{"type":"food_entry","op":"delete","uuid":"f1"}""", wire)
    }

    @Test
    fun `a batch of server changes becomes records and deletes, ignoring types the device does not store`() {
        val remote = WireAdapter.decodeChanges(serverChanges)

        assertEquals(FoodEntry("f1", "Toast", 90, "2026-11-05", noon + 500), remote.records<FoodEntry>().single())
        assertEquals(WeightEntry("w1", 2455, "2026-11-05", noon + 500), remote.records<WeightEntry>().single())
        assertEquals(
            BloodPressureReading("b1", 121, 79, "2026-11-05", noon + 500),
            remote.records<BloodPressureReading>().single(),
        )
        assertEquals(JournalEntry("j1", "", "2026-11-05", noon + 500), remote.records<JournalEntry>().single())
        assertEquals(Tag("t1", "Migraine", noon + 500), remote.records<Tag>().single())
        assertEquals(DayTag("d1", "t1", "2026-11-05", noon + 500), remote.records<DayTag>().single())

        assertEquals(listOf("food_entry" to "f0"), remote.deletes)
        assertEquals(
            setOf("food_entry", "weight_entry", "blood_pressure_reading", "journal_entry", "tag", "day_tag"),
            remote.upserts.keys,
        )
    }

    @Test
    fun `rejections keep their code and explanation, defaulting to invalid`() {
        val rejections = WireAdapter.decodeRejections(
            """[{"type":"food_entry","uuid":"f2","code":"conflict","error":"Not allowed"},
                {"type":"tag","uuid":"t9"}]""",
        )

        assertEquals(
            listOf(
                Rejection("food_entry", "f2", "conflict", "Not allowed"),
                Rejection("tag", "t9", "invalid", ""),
            ),
            rejections,
        )
    }

    @Test
    fun `settings are decoded, and null, blank or nonsense values are ignored`() {
        val full = WireAdapter.decodeUser(
            """{"daily_calorie_goal":1800,"timezone":"America/New_York","calorie_tracking_enabled":true,
                "weight_tracking_enabled":false,"blood_pressure_tracking_enabled":true,
                "journaling_enabled":false,"tagging_enabled":true}""",
        )
        val sparse = WireAdapter.decodeUser(
            """{"daily_calorie_goal":0,"timezone":"  ","journaling_enabled":null}""",
        )

        assertEquals(RemoteSettings(1800, "America/New_York", true, false, true, false, true), full)
        assertEquals(RemoteSettings(), sparse)
    }

    @Test
    fun `login posts exactly these fields`() {
        reply(201, """{"token":"wt_abc"}""")

        val token = api.login(baseUrl(), "me@example.com", "secret", "Pixel 7")

        assertEquals("wt_abc", token)
        WireAdapter.assertJsonEquals(
            """{"email_address":"me@example.com","password":"secret","device_name":"Pixel 7"}""",
            server.takeRequest().body.readUtf8(),
        )
    }

    @Test
    fun `a sync request carries the changes and the cursor`() {
        reply(200, """{"cursor":"8","changes":[]}""")

        api.sync(baseUrl(), "wt_abc", "41", WireAdapter.changeList(foodWire))

        WireAdapter.assertJsonEquals(
            """{"changes":[$foodWire],"cursor":"41"}""",
            server.takeRequest().body.readUtf8(),
        )
    }

    @Test
    fun `a first sync request has no cursor at all`() {
        reply(200, """{"cursor":"1","changes":[]}""")

        api.sync(baseUrl(), "wt_abc", null, emptyList())

        WireAdapter.assertJsonEquals("""{"changes":[]}""", server.takeRequest().body.readUtf8())
    }

    @Test
    fun `a complete server response becomes records, deletes, rejections and settings`() {
        reply(200, serverResponse)

        val response = api.sync(baseUrl(), "wt_abc", null, emptyList())

        assertEquals("7", response.cursor)
        assertEquals("Toast", response.remote.records<FoodEntry>().single().name)
        assertEquals(listOf("food_entry" to "f0"), response.remote.deletes)
        assertEquals(
            listOf(
                Rejection("food_entry", "f2", "conflict", "Not allowed"),
                Rejection("tag", "t9", "invalid", ""),
            ),
            response.rejected,
        )
        assertEquals(RemoteSettings(1800, "America/New_York", true, false, true, false, true), response.user)
    }
}
