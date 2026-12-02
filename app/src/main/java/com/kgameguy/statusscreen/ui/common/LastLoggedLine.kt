package com.kgameguy.statusscreen.ui.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kgameguy.statusscreen.R

@Composable
fun LastLoggedLine(value: String, isoDate: String) {
    Text(
        stringResource(R.string.last_logged, value, formatIsoDate(isoDate)),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
