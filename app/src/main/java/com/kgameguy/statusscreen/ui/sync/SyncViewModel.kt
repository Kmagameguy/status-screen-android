package com.kgameguy.statusscreen.ui.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kgameguy.statusscreen.data.repository.SyncRepository
import com.kgameguy.statusscreen.data.settings.SessionInfo
import com.kgameguy.statusscreen.data.settings.SyncStateInfo
import com.kgameguy.statusscreen.model.sync.SyncResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SyncNotice {
    object AuthFailed : SyncNotice
    data class Offline(val detail: String) : SyncNotice
    data class Failed(val detail: String) : SyncNotice
}

data class SyncUiState(
    val lastSyncAt: Long,
    val pendingCount: Int = 0,
    val flaggedCount: Int = 0,
    val syncing: Boolean = false,
    val notice: SyncNotice? = null,
)

class SyncViewModel(
    private val sync: SyncRepository,
    session: SessionInfo,
    syncState: SyncStateInfo,
) : ViewModel() {

    private data class Progress(
        val syncing: Boolean = false,
        val notice: SyncNotice? = null,
    )

    private val progress = MutableStateFlow(Progress())

    val state: StateFlow<SyncUiState> = combine(
        syncState.lastSyncAt,
        sync.observePendingCount(),
        sync.observeFlaggedCount(),
        progress,
    ) { lastSyncAt, pending, flagged, current ->
        SyncUiState(
            lastSyncAt   = lastSyncAt,
            pendingCount = pending,
            flaggedCount = flagged,
            syncing      = current.syncing,
            notice       = current.notice,
        )
    }.stateIn(
        scope   = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SyncUiState(lastSyncAt = syncState.lastSyncAt.value),
    )

    init {
        session.loggedIn
            .drop(1)
            .filter { signedIn -> signedIn }
            .onEach { syncNow() }
            .launchIn(viewModelScope)
    }

    fun syncNow() {
        if (progress.value.syncing) {
            return
        }

        progress.update { current -> current.copy(syncing = true) }
        viewModelScope.launch {
            val result = sync.syncNow()
            progress.update { current -> current.copy(syncing = false, notice = noticeFor(result)) }
        }
    }

    fun syncOnOpen() {
        syncNow()
    }

    fun retryFlagged() {
        viewModelScope.launch {
            sync.retryFlagged()
            syncNow()
        }
    }

    fun clearNotice() {
        progress.update { current -> current.copy(notice = null) }
    }

    private fun noticeFor(result: SyncResult): SyncNotice? {
        return when (result) {
            is SyncResult.Success -> null
            SyncResult.NotSignedIn -> null
            SyncResult.AuthFailed -> SyncNotice.AuthFailed
            is SyncResult.Offline -> SyncNotice.Offline(result.detail)
            is SyncResult.Failed -> SyncNotice.Failed(result.detail)
        }
    }
}
