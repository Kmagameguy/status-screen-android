package com.kgameguy.statusscreen.data.remote

import com.kgameguy.statusscreen.data.remote.codec.CodecRegistry
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class SyncApi(
    private val client: OkHttpClient = defaultClient(),
    private val codecs: CodecRegistry = CodecRegistry.standard(),
) : SyncRemote {
    private val jsonType = "application/json; charset=utf-8".toMediaType()
    private class HttpResult(val code: Int, val body: String)

    override fun login(baseUrl: String, email: String, password: String, deviceName: String): String {
        val body = buildJsonObject {
            put("email_address", email)
            put("password", password)
            put("device_name", deviceName)
        }
        val result = post("$baseUrl/api/v1/session", body, token = null)

        return when (result.code) {
            201 -> parseObject(result.body).requireString("token")
            401 -> throw LoginException(LoginProblem.BAD_CREDENTIALS)
            429 -> throw LoginException(LoginProblem.TOO_MANY_ATTEMPTS)
            else -> throw LoginException(LoginProblem.UNEXPECTED_STATUS, result.code)
        }
    }

    override fun logout(baseUrl: String, token: String) {
        val request = Request.Builder()
            .url("$baseUrl/api/v1/session")
            .delete()
            .header("Authorization", "Bearer $token")
            .build()
        client.newCall(request).execute().close()
    }

    override fun sync(baseUrl: String, token: String, cursor: String?, changes: List<JsonObject>): SyncResult {
        val body = buildJsonObject {
            put("changes", JsonArray(changes))
            if (cursor != null) {
                put("cursor", cursor)
            }
        }

        val result = post("$baseUrl/api/v1/sync", body, token)

        return when (result.code) {
            200 -> parseSyncResponse(result.body)
            401 -> throw AuthException()
            409 -> throw CursorResetException()
            else -> throw ApiException(result.code)
        }
    }

    private fun parseObject(text: String): JsonObject {
        return Json.parseToJsonElement(text).jsonObject
    }

    private fun parseSyncResponse(text: String): SyncResult {
        val json = parseObject(text)
        return SyncResult(
            cursor   = json.requireString("cursor"),
            remote   = SyncDataMapper.decode(json.getValue("changes").jsonArray, codecs),
            rejected = SyncDataMapper.decodeRejections(json["rejected"] as? JsonArray),
            user     = SyncDataMapper.decodeUser(json["user"] as? JsonObject),
        )
    }

    private fun post(url: String, body: JsonObject, token: String?): HttpResult {
        val builder = Request.Builder()
            .url(url)
            .post(body.toString().toRequestBody(jsonType))
        if (token != null) {
            builder.header("Authorization", "Bearer $token")
        }

        client.newCall(builder.build()).execute().use { response ->
            return HttpResult(response.code, response.body.string())
        }
    }

    companion object {
        fun defaultClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
        }
    }
}
