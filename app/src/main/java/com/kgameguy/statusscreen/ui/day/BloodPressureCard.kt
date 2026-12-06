package com.kgameguy.statusscreen.ui.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.unit.dp
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import com.kgameguy.statusscreen.ui.common.LastLoggedLine
import com.kgameguy.statusscreen.ui.common.SectionCard
import com.kgameguy.statusscreen.ui.common.SquishButton
import com.kgameguy.statusscreen.ui.common.color
import com.kgameguy.statusscreen.ui.common.labelRes

@Composable
internal fun BloodPressureCard(
    reading: BloodPressureReading?,
    last: BloodPressureReading?,
    onSave: (Int, Int) -> Unit,
    onRemove: () -> Unit,
) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var systolic by rememberSaveable { mutableStateOf("") }
    var diastolic by rememberSaveable { mutableStateOf("") }
    var confirmRemove by rememberSaveable { mutableStateOf(false) }

    SectionCard(stringResource(R.string.bp_title)) {
        if (reading != null && !editing) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        stringResource(R.string.bp_value, reading.label),
                        style = MaterialTheme.typography.headlineMedium,
                        color = reading.category.color(),
                    )
                    Text(
                        stringResource(reading.category.labelRes()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row {
                    TextButton(onClick = {
                        systolic = reading.systolic.toString()
                        diastolic = reading.diastolic.toString()
                        editing = true
                    }) { Text(stringResource(R.string.action_edit)) }
                    TextButton(onClick = {  confirmRemove = true }) {
                        Text(stringResource(R.string.action_remove))
                    }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = systolic,
                    onValueChange = { typed -> systolic = typed },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text(stringResource(R.string.bp_systolic)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(
                    value = diastolic,
                    onValueChange = { typed -> diastolic = typed },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text(stringResource(R.string.bp_diastolic)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (editing) {
                    TextButton(onClick = { editing = false }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
                SquishButton(
                    onClick = {
                        val parsedSystolic = systolic.toIntOrNull()
                        val parsedDiastolic = diastolic.toIntOrNull()
                        if (parsedSystolic != null && parsedDiastolic != null &&
                            parsedSystolic in 1..300 && parsedDiastolic in 1..300
                        ) {
                            onSave(parsedSystolic, parsedDiastolic)
                            systolic = ""
                            diastolic = ""
                            editing = false
                        }
                    },
                ) {
                    Text(stringResource(if (reading == null) R.string.bp_log else R.string.action_update))
                }
            }
        }

        if (last != null) {
            LastLoggedLine(
                value   = stringResource(R.string.bp_value, last.label),
                isoDate = last.date,
            )
        }
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(stringResource(R.string.bp_remove_title)) },
            text = { Text(stringResource(R.string.bp_remove_body)) },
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
