package com.kgameguy.statusscreen.data.remote

import com.kgameguy.statusscreen.model.entity.FoodEntry
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class SyncApiTest {
    private val server = MockWebServer()
    private val api = SyncApi()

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

    private fun reply(code: Int, body: String = "") {
        server.enqueue(MockResponse().setResponseCode(code).setBody(body))
    }

    private fun bodyOf(request: RecordedRequest): JsonObject {
        return Json.parseToJsonElement(request.body.readUtf8()).jsonObject
    }

    private val syncBody = """
        {
          "cursor": "7",
          "changes": [
            {"op": "upsert", "type": "food_entry", "uuid": "f1",
             "updated_at": "2026-11-05T12:00:00.500000Z",
             "name": "Toast", "calories": 90, "date": "2026-11-05"}
          ],
          "rejected": [
            {"type": "food_entry", "uuid": "f2", "code": "invalid", "error": "Name can't be blank"}
          ],
          "user": {"daily_calorie_goal": 1800, "timezone": "America/New_York",
                   "weight_tracking_enabled": false}
        }
    """.trimIndent()

    @Test
    fun `login posts the credentials as JSON and returns the token`() {
        reply(201, """{"token": "wt_abc"}""")

        val token = api.login(baseUrl(), "me@example.com", "secret", "Pixel 7")

        val request = server.takeRequest()
        val body = bodyOf(request)
        assertEquals("wt_abc", token)
        assertEquals("POST", request.method)
        assertEquals("/api/v1/session", request.path)
        assertNull(request.getHeader("Authorization"))
        assertEquals("me@example.com", body.requireString("email_address"))
        assertEquals("secret", body.requireString("password"))
        assertEquals("Pixel 7", body.requireString("device_name"))
    }

    @Test
    fun `login reports wrong credentials, throttling and other statuses distinctly`() {
        reply(401)
        reply(429)
        reply(500)

        val wrong = assertThrows(LoginException::class.java) { api.login(baseUrl(), "a", "b", "d") }
        val throttled = assertThrows(LoginException::class.java) { api.login(baseUrl(), "a", "b", "d") }
        val broken = assertThrows(LoginException::class.java) { api.login(baseUrl(), "a", "b", "d") }

        assertEquals(LoginProblem.BAD_CREDENTIALS, wrong.problem)
        assertEquals(LoginProblem.TOO_MANY_ATTEMPTS, throttled.problem)
        assertEquals(LoginProblem.UNEXPECTED_STATUS, broken.problem)
        assertEquals(500, broken.status)
    }

    @Test
    fun `an unreachable server is an IOException so callers can treat it as offline`() {
        assertThrows(IOException::class.java) {
            api.login("http://localhost:1", "a", "b", "d")
        }
    }

    @Test
    fun `sync sends the token, the changes and the cursor`() {
        reply(200, syncBody)
        val change = buildJsonObject {
            put("type", "food_entry")
            put("op", "upsert")
            put("uuid", "f9")
        }

        api.sync(baseUrl(), "wt_abc", "41", listOf(change))

        val request = server.takeRequest()
        val body = bodyOf(request)
        assertEquals("POST", request.method)
        assertEquals("/api/v1/sync", request.path)
        assertEquals("Bearer wt_abc", request.getHeader("Authorization"))
        assertEquals("41", body.requireString("cursor"))
        assertEquals("f9", body.getValue("changes").jsonArray.single().jsonObject.requireString("uuid"))
    }

    @Test
    fun `a first sync sends no cursor at all`() {
        reply(200, syncBody)

        api.sync(baseUrl(), "wt_abc", null, emptyList())

        val body = bodyOf(server.takeRequest())
        assertFalse("cursor" in body)
        assertEquals(0, body.getValue("changes").jsonArray.size)
    }

    @Test
    fun `a sync response is decoded into records, rejections and settings`() {
        reply(200, syncBody)

        val response = api.sync(baseUrl(), "wt_abc", null, emptyList())

        assertEquals("7", response.cursor)
        assertEquals("Toast", response.remote.records<FoodEntry>().single().name)
        assertEquals("invalid", response.rejected.single().code)
        assertEquals(1800, response.user?.dailyCalorieGoal)
        assertEquals("America/New_York", response.user?.timezone)
        assertEquals(false, response.user?.weight)
        assertNull(response.user?.calories)
    }

    @Test
    fun `sync maps an unauthorized answer to AuthException`() {
        reply(401)

        assertThrows(AuthException::class.java) { api.sync(baseUrl(), "t", null, emptyList()) }
    }

    @Test
    fun `sync maps a conflict to a cursor reset`() {
        reply(409, """{"error": "cursor_reset"}""")

        assertThrows(CursorResetException::class.java) { api.sync(baseUrl(), "t", "5", emptyList()) }
    }

    @Test
    fun `sync reports any other status with its code`() {
        reply(500)

        val error = assertThrows(ApiException::class.java) { api.sync(baseUrl(), "t", null, emptyList()) }

        assertEquals(500, error.status)
    }

    @Test
    fun `logout revokes the token with a DELETE`() {
        reply(204)

        api.logout(baseUrl(), "wt_abc")

        val request = server.takeRequest()
        assertEquals("DELETE", request.method)
        assertEquals("/api/v1/session", request.path)
        assertEquals("Bearer wt_abc", request.getHeader("Authorization"))
        assertTrue(request.body.size == 0L)
    }
}
