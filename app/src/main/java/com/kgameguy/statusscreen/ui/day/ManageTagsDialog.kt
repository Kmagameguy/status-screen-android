package com.kgameguy.statusscreen.ui.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.model.format.Limits
import com.kgameguy.statusscreen.model.entity.Tag

@Composable
internal fun ManageTagsDialog(
    tags: List<Tag>,
    message: String?,
    onRename: (String, String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.tags_manage)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                tags.forEach { tag ->
                    key(tag.uuid) {
                        TagRow(tag = tag, onRename = onRename, onDelete = onDelete)
                    }
                }
                if (message != null) {
                    Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_done)) }
        },
    )
}

private enum class TagRowMode { VIEW, RENAME, CONFIRM_DELETE }

@Composable
private fun TagRow(tag: Tag, onRename: (String, String) -> Unit, onDelete: (String) -> Unit) {
    var mode by rememberSaveable { mutableStateOf(TagRowMode.VIEW) }
    var name by rememberSaveable { mutableStateOf(tag.name) }

    when (mode) {
        TagRowMode.VIEW -> {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(tag.name, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    name = tag.name
                    mode = TagRowMode.RENAME
                }) { Text(stringResource(R.string.action_rename)) }
                TextButton(onClick = { mode = TagRowMode.CONFIRM_DELETE }) {
                    Text(stringResource(R.string.action_delete))
                }
            }
        }
        TagRowMode.RENAME -> {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value         = name,
                    onValueChange = { typed -> name = typed.take(Limits.MAX_TAG_NAME_LENGTH) },
                    modifier      = Modifier.weight(1f),
                    singleLine    = true,
                )
                TextButton(onClick = {
                    onRename(tag.uuid, name)
                    mode = TagRowMode.VIEW
                }) { Text(stringResource(R.string.action_save)) }
                TextButton(onClick = { mode = TagRowMode.VIEW }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        }
        TagRowMode.CONFIRM_DELETE -> {
            Column {
                Text(stringResource(R.string.tags_delete_confirm, tag.name))
                Row {
                    TextButton(onClick = { onDelete(tag.uuid) }) {
                        Text(stringResource(R.string.action_delete))
                    }
                    TextButton(onClick = { mode = TagRowMode.VIEW }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            }
        }
    }
}
