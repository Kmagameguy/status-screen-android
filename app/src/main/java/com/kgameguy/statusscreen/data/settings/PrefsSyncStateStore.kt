package com.kgameguy.statusscreen.data.settings

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Clock

class PrefsSyncStateStore(
    private val prefs: SharedPreferences,
    private val clock: Clock = Clock.systemUTC(),
) : SyncStateStore {
    private val lastSyncState = MutableStateFlow(prefs.getLong(KEY_LAST_SYNC, 0L))

    override val lastSyncAt: StateFlow<Long> = lastSyncState.asStateFlow()

    override val cursor: String?
        get() {
            return prefs.getString(KEY_CURSOR, null)
        }

    override fun clearCursor() {
        prefs.edit { remove(KEY_CURSOR) }
    }

    override fun recordSync(newCursor: String?) {
        val now = clock.millis()

        prefs.edit {
            if (newCursor != null) {
                putString(KEY_CURSOR, newCursor)
            }
            putLong(KEY_LAST_SYNC, now)
        }
        lastSyncState.value = now
    }

    override fun clear() {
        prefs.edit {
            remove(KEY_CURSOR)
            remove(KEY_LAST_SYNC)
        }
        lastSyncState.value = 0L
    }

    private companion object {
        const val KEY_CURSOR    = "cursor"
        const val KEY_LAST_SYNC = "last_sync_at"
    }
}
