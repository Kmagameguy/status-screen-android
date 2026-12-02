package com.kgameguy.statusscreen.ui.day

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.ui.sync.SignOutAction
import com.kgameguy.statusscreen.ui.sync.SyncStatusBar
import com.kgameguy.statusscreen.ui.sync.SyncViewModel

@Composable
fun DayTopBar(sync: SyncViewModel, onOpenReport: () -> Unit, onSignOut: () -> Unit) {
    val state by sync.state.collectAsStateWithLifecycle()

    SyncStatusBar(
        state     = state,
        onSyncNow = sync::syncNow,
        onRetry   = sync::retryFlagged,
    ) {
        TextButton(onClick = onOpenReport) { Text(stringResource(R.string.sync_report)) }
        SignOutAction(unsyncedCount = state.pendingCount + state.flaggedCount, onConfirm = onSignOut)
    }
}
