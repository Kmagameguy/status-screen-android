package com.kgameguy.statusscreen.data.remote

import com.kgameguy.statusscreen.model.settings.RemoteSettings
import com.kgameguy.statusscreen.model.sync.RemoteChanges
import kotlinx.serialization.json.JsonObject

class SyncResult(
    val cursor: String,
    val remote: RemoteChanges,
    val rejected: List<Rejection>,
    val user: RemoteSettings?,
)

interface SyncRemote {
    fun login(baseUrl: String, email: String, password: String, deviceName: String): String

    fun logout(baseUrl: String, token: String)

    fun sync(baseUrl: String, token: String, cursor: String?, changes: List<JsonObject>): SyncResult
}
