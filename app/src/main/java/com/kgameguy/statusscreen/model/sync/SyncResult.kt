package com.kgameguy.statusscreen.model.sync

sealed interface SyncResult {
    data class Success(val pushed: Int) : SyncResult
    object NotSignedIn : SyncResult
    object AuthFailed : SyncResult

    data class Offline(val detail: String) : SyncResult

    data class Failed(val detail: String) : SyncResult
}
