package com.kgameguy.statusscreen.ui.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.format.Limits
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.ui.common.SectionCard

@Composable
internal fun TagsCard(
    tags: List<Tag>,
    dayTags: List<DayTag>,
    message: String?,
    onToggle: (String, Boolean) -> Unit,
    onCreate: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onDelete: (String) -> Unit,
) {
    val activeTagUuids = dayTags.map { dayTag -> dayTag.tagUuid }.toSet()
    var newName by rememberSaveable { mutableStateOf("") }
    var managing by rememberSaveable { mutableStateOf(false) }

    SectionCard(stringResource(R.string.tags_title)) {
        if (tags.isEmpty()) {
            Text(
                stringResource(R.string.tags_empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement   = Arrangement.spacedBy(4.dp),
            ) {
                tags.forEach { tag ->
                    key(tag.uuid) {
                        val selected = tag.uuid in activeTagUuids
                        FilterChip(
                            selected = selected,
                            onClick = { onToggle(tag.uuid, !selected) },
                            label = { Text(tag.name) },
                        )
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value         = newName,
                onValueChange = { typed -> newName = typed.take(Limits.MAX_TAG_NAME_LENGTH) },
                modifier      = Modifier.weight(1f),
                singleLine    = true,
                placeholder   = { Text(stringResource(R.string.tags_new_hint)) },
            )
            Button(onClick = {
                onCreate(newName)
                newName = ""
            }) { Text(stringResource(R.string.action_add)) }
        }

        if (message != null) {
            Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        if (tags.isNotEmpty()) {
            TextButton(onClick = { managing = true }) { Text(stringResource(R.string.tags_manage)) }
        }
    }

    if (managing) {
        ManageTagsDialog(
            tags      = tags,
            message   = message,
            onRename  = onRename,
            onDelete  = onDelete,
            onDismiss = { managing = false },
        )
    }
}
