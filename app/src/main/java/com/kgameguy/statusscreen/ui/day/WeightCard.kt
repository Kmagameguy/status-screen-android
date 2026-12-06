package com.kgameguy.statusscreen.ui.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.model.entity.WeightEntry
import com.kgameguy.statusscreen.model.format.parseTenths
import com.kgameguy.statusscreen.ui.common.LastLoggedLine
import com.kgameguy.statusscreen.ui.common.SectionCard
import com.kgameguy.statusscreen.ui.common.SquishButton

@Composable
internal fun WeightCard(weight: WeightEntry?, last: WeightEntry?, onSave: (Int) -> Unit, onRemove: () -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var input by rememberSaveable { mutableStateOf("") }
    var confirmRemove by rememberSaveable { mutableStateOf(false) }

    SectionCard(stringResource(R.string.weight_title)) {
        if (weight != null && !editing) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.weight_value, weight.label),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Row {
                    TextButton(onClick = {
                        input = weight.label
                        editing = true
                    }) { Text(stringResource(R.string.action_edit)) }
                    TextButton(onClick = { confirmRemove = true }) {
                        Text(stringResource(R.string.action_remove))
                    }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value           = input,
                    onValueChange   = { typed -> input = typed },
                    modifier        = Modifier.weight(1f),
                    singleLine      = true,
                    placeholder     = { Text(stringResource(R.string.weight_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                SquishButton(onClick = {
                    val tenths = parseTenths(input)
                    if (tenths != null) {
                        onSave(tenths)
                        input   = ""
                        editing = false
                    }
                }) {
                    Text(
                        stringResource(if (weight == null) R.string.weight_log else R.string.action_update)
                    )
                }
            }
            if (editing) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { editing = false }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            }
        }

        if (last != null) {
            LastLoggedLine(
                value   = stringResource(R.string.weight_value, last.label),
                isoDate = last.date,
            )
        }
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(stringResource(R.string.weight_remove_title)) },
            text = { Text(stringResource(R.string.weight_remove_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemove = false
                    onRemove()
                }) { Text(stringResource(R.string.action_remove)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}
