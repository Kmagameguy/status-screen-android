package com.kgameguy.statusscreen.ui.sync

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import com.kgameguy.statusscreen.R

@Composable
fun SyncStatusBar(
    state: SyncUiState,
    onSyncNow: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val status = lastSyncText(state.lastSyncAt)
    val statusLine = if (state.pendingCount > 0) {
        stringResource(R.string.sync_status_waiting, status, state.pendingCount)
    } else {
        status
    }

    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                statusLine,
                modifier = Modifier.weight(1f),
                style    = MaterialTheme.typography.bodySmall,
                color    = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onSyncNow, enabled = !state.syncing) {
                Text(stringResource(if (state.syncing) R.string.sync_syncing else R.string.sync_now))
            }
            actions()
        }

        if (state.flaggedCount > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    pluralStringResource(R.plurals.sync_flagged, state.flaggedCount, state.flaggedCount),
                    modifier = Modifier.weight(1f),
                    style    = MaterialTheme.typography.bodySmall,
                    color    = MaterialTheme.colorScheme.error,
                )
                TextButton(onClick = onRetry) { Text(stringResource(R.string.sync_retry)) }
            }
        }

        val notice = state.notice
        if (notice != null) {
            Text(
                notice.text(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun lastSyncText(at: Long): String {
    if (at == 0L) {
        return stringResource(R.string.sync_never)
    }

    val now = System.currentTimeMillis()
    if (now - at < 60_000) {
        return stringResource(R.string.sync_just_now)
    }

    val relative = DateUtils.getRelativeTimeSpanString(at, now, DateUtils.MINUTE_IN_MILLIS).toString()
    return stringResource(R.string.sync_relative, relative)
}
