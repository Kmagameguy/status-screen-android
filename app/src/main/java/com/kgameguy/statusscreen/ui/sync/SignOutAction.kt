package com.kgameguy.statusscreen.ui.sync

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import com.kgameguy.statusscreen.R

@Composable
fun SignOutAction(unsyncedCount: Int, onConfirm: () -> Unit) {
    var confirming by rememberSaveable { mutableStateOf(false) }

    TextButton(onClick = { confirming = true }) { Text(stringResource(R.string.sync_sign_out)) }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.sync_sign_out_title)) },
            text = {
                Text(
                    if (unsyncedCount > 0) {
                        pluralStringResource(R.plurals.sync_sign_out_unsynced, unsyncedCount, unsyncedCount)
                    } else {
                        stringResource(R.string.sync_sign_out_clean)
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    onConfirm()
                }) { Text(stringResource(R.string.sync_sign_out)) }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}
