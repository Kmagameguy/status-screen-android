package com.kgameguy.statusscreen.ui.sync

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kgameguy.statusscreen.R

@Composable
fun SyncNotice.text(): String {
    return when (this) {
        SyncNotice.AuthFailed -> stringResource(R.string.sync_auth_failed)
        is SyncNotice.Offline -> stringResource(R.string.sync_offline, detail)
        is SyncNotice.Failed -> stringResource(R.string.sync_failed, detail)
    }
}
