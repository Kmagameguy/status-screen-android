package com.kgameguy.statusscreen.ui.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.model.day.FoodGroups
import com.kgameguy.statusscreen.model.day.FoodSuggestion
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.format.squish
import com.kgameguy.statusscreen.ui.common.SectionCard
import com.kgameguy.statusscreen.ui.common.SquishButton

@Composable
internal fun CaloriesCard(
    foods: List<FoodEntry>,
    goal: Int,
    suggestions: List<FoodSuggestion>,
    onQueryChange: (String) -> Unit,
    onAdd: (String, Int) -> Unit,
    onRemove: (String) -> Unit,
) {
    val eaten = foods.sumOf { food -> food.calories }
    val remaining = goal - eaten
    val over = remaining < 0
    val summaryColor = if (over) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    val groups = FoodGroups.group(foods)

    var name by rememberSaveable { mutableStateOf("") }
    var calories by rememberSaveable { mutableStateOf("") }
    var suggestionsOpen by remember { mutableStateOf(false) }

    SectionCard(stringResource(R.string.calories_title)) {
        CaloriesBar(eaten, goal, remaining)

        HorizontalDivider()

        if (foods.isEmpty()) {
            Text(
                stringResource(R.string.calories_empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        groups.forEach { group ->
            key(group.key) {
                FoodGroupRow(group, onRemove)
            }
        }

        HorizontalDivider()

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = name,
                onValueChange = { typed ->
                    name = typed
                    suggestionsOpen = true
                    onQueryChange(typed)
                },
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { focus ->
                        if (!focus.isFocused) {
                            suggestionsOpen = false
                        }
                    },
                singleLine  = true,
                placeholder = { Text(stringResource(R.string.calories_name_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
            OutlinedTextField(
                value           = calories,
                onValueChange   = { typed -> calories = typed },
                modifier        = Modifier.width(88.dp),
                singleLine      = true,
                placeholder     = { Text(stringResource(R.string.calories_amount_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            SquishButton(onClick = {
                val parsedCalories = calories.toIntOrNull()
                val cleaned = squish(name)
                if (cleaned.isNotEmpty() && parsedCalories != null && parsedCalories >= 0) {
                    onAdd(cleaned, parsedCalories)
                    name            = ""
                    calories        = ""
                    suggestionsOpen = false
                    onQueryChange("")
                }
            }) { Text(stringResource(R.string.action_add)) }
        }

        if (suggestionsOpen && suggestions.isNotEmpty()) {
            FoodSuggestionList(
                suggestions = suggestions,
                onPick = { picked ->
                    name            = picked.name
                    calories        = picked.calories.toString()
                    suggestionsOpen = false
                    onQueryChange("")
                },
            )
        }
    }
}
