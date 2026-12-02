package com.kgameguy.statusscreen.data.settings

import kotlinx.coroutines.flow.StateFlow

interface SyncStateInfo {
    val lastSyncAt: StateFlow<Long>
}

interface SyncStateStore : SyncStateInfo {
    val cursor: String?

    fun clearCursor()

    fun recordSync(newCursor: String?)

    fun clear()
}
