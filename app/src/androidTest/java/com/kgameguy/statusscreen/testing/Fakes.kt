package com.kgameguy.statusscreen.testing

import com.kgameguy.statusscreen.data.remote.Rejection
import com.kgameguy.statusscreen.data.remote.SyncRemote
import com.kgameguy.statusscreen.data.remote.SyncResult
import com.kgameguy.statusscreen.data.remote.codec.CodecRegistry
import com.kgameguy.statusscreen.data.settings.ProfileStore
import com.kgameguy.statusscreen.data.settings.SessionStore
import com.kgameguy.statusscreen.data.settings.SyncStateStore
import com.kgameguy.statusscreen.data.sync.SyncScheduler
import com.kgameguy.statusscreen.model.entity.SyncRecord
import com.kgameguy.statusscreen.model.settings.Features
import com.kgameguy.statusscreen.model.settings.RemoteSettings
import com.kgameguy.statusscreen.model.sync.RemoteChanges
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.JsonObject
import java.time.ZoneId

fun syncResponse(
    cursor: String,
    remote: RemoteChanges = RemoteChanges(),
    rejected: List<Rejection> = emptyList(),
    user: RemoteSettings? = null,
): SyncResult {
    return SyncResult(cursor, remote, rejected, user)
}

fun remoteChanges(
    records: List<SyncRecord>           = emptyList(),
    deletes: List<Pair<String, String>> = emptyList(),
): RemoteChanges {
    val codecs = CodecRegistry.standard()
    val grouped = records.groupBy { record -> codecs.forRecord(record).type }
    return RemoteChanges(deletes = deletes, upserts = grouped)
}

class SyncCall(val cursor: String?, val changes: List<JsonObject>)

class FakeRemote : SyncRemote {
    val syncCalls   = mutableListOf<SyncCall>()
    val loginCalls  = mutableListOf<String>()
    val logoutCalls = mutableListOf<Pair<String, String>>()

    var loginToken              = "new-token"
    var loginError: Exception?  = null
    var logoutError: Exception? = null

    private val script = ArrayDeque<() -> SyncResult>()

    fun willReturn(response: SyncResult) {
        script.addLast { response }
    }

    fun willThrow(error: Exception) {
        script.addLast { throw error }
    }

    override fun login(baseUrl: String, email: String, password: String, deviceName: String): String {
        loginCalls.add("$baseUrl $email")
        val failure = loginError
        if (failure != null) {
            throw failure
        }
        return loginToken
    }

    override fun logout(baseUrl: String, token: String) {
        logoutCalls.add(baseUrl to token)
        val failure = logoutError
        if (failure != null) {
            throw failure
        }
    }

    override fun sync(baseUrl: String, token: String, cursor: String?, changes: List<JsonObject>): SyncResult {
        syncCalls.add(SyncCall(cursor, changes))
        val next = script.removeFirstOrNull() ?: return syncResponse("cursor-${syncCalls.size}")
        return next()
    }
}

class FakeSessionStore : SessionStore {
    override var token: String?        = "token"
    override var serverUrl: String     = "http://server"
    override var accountEmail: String? = null
    override val loggedIn              = MutableStateFlow(true)

    var clearCalls = 0

    override fun saveLogin(url: String, newToken: String, email: String) {
        serverUrl        = url
        token            = newToken
        accountEmail     = email
        loggedIn.value   = true
    }

    override fun clearToken() {
        token          = null
        loggedIn.value = false
    }

    override fun clear() {
        clearCalls    += 1
        token          = null
        accountEmail   = null
        loggedIn.value = false
    }
}

class FakeSyncStateStore : SyncStateStore {
    override var cursor: String? = null
    override val lastSyncAt      = MutableStateFlow(0L)

    val recorded   = mutableListOf<String?>()
    var clearCalls = 0

    override fun clearCursor() {
        cursor = null
    }

    override fun recordSync(newCursor: String?) {
        recorded.add(newCursor)
        if (newCursor != null) {
            cursor = newCursor
        }
        lastSyncAt.value = recorded.size.toLong()
    }

    override fun clear() {
        clearCalls += 1
        cursor = null
        lastSyncAt.value = 0L
    }
}

class FakeProfileStore : ProfileStore {
    override val dailyCalorieGoal = MutableStateFlow(2000)
    override val zone             = MutableStateFlow<ZoneId>(ZoneId.of("UTC"))
    override val features         = MutableStateFlow(
        Features(calories = true, weight = true, bloodPressure = true, journal = true, tags = true)
    )

    val merged     = mutableListOf<RemoteSettings?>()
    var resetCalls = 0

    override fun merge(remote: RemoteSettings?) {
        merged.add(remote)
    }

    override fun reset() {
        resetCalls += 1
    }
}

class FakeScheduler : SyncScheduler {
    var periodicCalls = 0
    var soonCalls     = 0
    var cancelCalls   = 0

    override fun schedulePeriodic() {
        periodicCalls += 1
    }

    override fun syncSoon() {
        soonCalls += 1
    }

    override fun cancelAll() {
        cancelCalls += 1
    }
}
