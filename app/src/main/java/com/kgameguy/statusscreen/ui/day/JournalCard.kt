package com.kgameguy.statusscreen.ui.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.model.entity.JournalEntry
import com.kgameguy.statusscreen.model.format.Limits
import com.kgameguy.statusscreen.ui.common.SectionCard
import com.kgameguy.statusscreen.ui.common.SquishButton

@Composable
internal fun JournalCard(journal: JournalEntry?, onSave: (String) -> Unit, onRemove: () -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var input by rememberSaveable { mutableStateOf("") }
    var confirmRemove by rememberSaveable { mutableStateOf(false) }

    SectionCard(stringResource(R.string.journal_title)) {
        if (journal != null && !editing) {
            Text(journal.note)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = {
                    input = journal.note
                    editing = true
                }) { Text(stringResource(R.string.action_edit)) }
                TextButton(onClick = { confirmRemove = true }) {
                    Text(stringResource(R.string.action_remove))
                }
            }
        } else {
            OutlinedTextField(
                value         = input,
                onValueChange = { typed -> input = typed.take(Limits.MAX_NOTE_LENGTH) },
                modifier      = Modifier.fillMaxWidth(),
                minLines      = 4,
                placeholder   = { Text(stringResource(R.string.journal_hint)) },
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (editing) {
                    TextButton(onClick = { editing = false }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
                SquishButton(onClick = {
                    if (input.isNotBlank()) {
                        onSave(input)
                        input   = ""
                        editing = false
                    }
                }) {
                    Text(stringResource(if (journal == null) R.string.journal_save else R.string.journal_update))
                }
            }
        }
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(stringResource(R.string.journal_remove_title)) },
            text = { Text(stringResource(R.string.journal_remove_body)) },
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
