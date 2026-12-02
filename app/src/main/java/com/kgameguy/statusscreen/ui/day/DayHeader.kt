package com.kgameguy.statusscreen.ui.day

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.kgameguy.statusscreen.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val shortDate = DateTimeFormatter.ofPattern("MMM d")
private val longDate = DateTimeFormatter.ofPattern("MMMM d")
private val weekdayYear = DateTimeFormatter.ofPattern("EEEE, yyyy")

@Composable
internal fun DayHeader(
    date: LocalDate,
    canGoForward: Boolean,
    calendarOpen: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleCalendar: () -> Unit,
) {
    val toggleLabel = stringResource(if (calendarOpen) R.string.calendar_hide else R.string.calendar_show)

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            TextButton(onClick = onPrevious) {
                Text(stringResource(R.string.day_previous, date.minusDays(1).format(shortDate)))
            }
        }
        Column(
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .clickable(onClickLabel = toggleLabel, role = Role.Button, onClick = onToggleCalendar)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(date.format(longDate), style = MaterialTheme.typography.titleLarge)
                Text(
                    if (calendarOpen) " ▴" else " ▾",
                    modifier = Modifier.clearAndSetSemantics {},
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                date.format(weekdayYear),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            if (canGoForward) {
                TextButton(onClick = onNext) {
                    Text(stringResource(R.string.day_next, date.plusDays(1).format(shortDate)))
                }
            }
        }
    }
}
