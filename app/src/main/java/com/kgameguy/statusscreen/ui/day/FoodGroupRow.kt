package com.kgameguy.statusscreen.ui.day

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.model.day.FoodGroup
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.format.formatCount

@Composable
internal fun FoodGroupRow(group: FoodGroup, onRemove: (String) -> Unit) {
    if (group.isRolledUp) {
        RolledUpFoodRow(group, onRemove)
    } else {
        FoodEntryRow(group.entries.single(), onRemove)
    }
}

@Composable
private fun FoodEntryRow(
    food: FoodEntry,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier,
    muted: Boolean = false,
) {
    val color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified
    var confirmRemove by rememberSaveable(food.uuid) { mutableStateOf(false) }

    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(food.name, modifier = Modifier.weight(1f), color = color)
        Text(stringResource(R.string.calories_amount, formatCount(food.calories)), color = color)
        TextButton(onClick = { confirmRemove = true }) {
            Text(stringResource(R.string.action_remove))
        }
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(stringResource(R.string.calories_remove_title)) },
            text = { Text(stringResource(R.string.calories_remove_body, food.name)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemove = false
                    onRemove(food.uuid)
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

@Composable
private fun RolledUpFoodRow(group: FoodGroup, onRemove: (String) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val toggleLabel = stringResource(if (expanded) R.string.calories_collapse else R.string.calories_expand)

    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(onClickLabel = toggleLabel, role = Role.Button) { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.calories_group_label, group.name, group.entries.size),
                modifier = Modifier.weight(1f),
            )
            Text(stringResource(R.string.calories_amount, formatCount(group.totalCalories)))
            CaretSlot(expanded)
        }

        if (expanded) {
            for (food in group.entries) {
                key(food.uuid) {
                    FoodEntryRow(food, onRemove, modifier = Modifier.padding(start = 16.dp), muted = true)
                }
            }
        }
    }
}

@Composable
private fun CaretSlot(expanded: Boolean) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = ButtonDefaults.MinWidth)
            .padding(ButtonDefaults.TextButtonContentPadding)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(R.string.action_remove),
            modifier = Modifier.alpha(0f),
            style = MaterialTheme.typography.labelLarge,
        )
        Text(if (expanded) "▴" else "▾", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
