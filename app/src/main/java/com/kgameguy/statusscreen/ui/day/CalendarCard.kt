package com.kgameguy.statusscreen.ui.day

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.model.day.CalendarMonth
import com.kgameguy.statusscreen.ui.common.SectionCard
import com.kgameguy.statusscreen.ui.common.mediumText
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields

@Composable
internal fun CalendarCard(
    state: CalendarUiState,
    selected: LocalDate,
    today: LocalDate,
    onPickDate: (LocalDate) -> Unit,
    onToday: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0].let {
        java.util.Locale.forLanguageTag(it.toLanguageTag())
    }
    val firstDayOfWeek = remember(locale) { WeekFields.of(locale).firstDayOfWeek }
    val weekdays = remember(firstDayOfWeek) { CalendarMonth.weekdays(firstDayOfWeek) }
    val weeks = remember(state.month, firstDayOfWeek) {
        CalendarMonth.cells(state.month, firstDayOfWeek).chunked(7)
    }
    val monthTitle = remember(state.month, locale) {
        state.month.format(DateTimeFormatter.ofPattern("LLLL yyyy", locale))
    }
    val canGoForward = state.month < YearMonth.from(today)

    SectionCard(stringResource(R.string.calendar_title)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val previousLabel = stringResource(R.string.calendar_previous_month)
            val nextLabel = stringResource(R.string.calendar_next_month)

            TextButton(
                onClick = onPreviousMonth,
                modifier = Modifier.semantics { contentDescription = previousLabel },
            ) { Text("‹") }
            Text(
                monthTitle,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )
            TextButton(
                onClick = onNextMonth,
                enabled = canGoForward,
                modifier = Modifier.semantics { contentDescription = nextLabel },
            ) { Text("›") }
        }

        Row(Modifier.fillMaxWidth()) {
            for (weekday in weekdays) {
                Text(
                    weekday.getDisplayName(TextStyle.NARROW, locale),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            for (week in weeks) {
                Row(Modifier.fillMaxWidth()) {
                    for (date in week) {
                        if (date == null) {
                            Box(Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            DayCell(
                                date     = date,
                                selected = date == selected,
                                isToday  = date == today,
                                logged   = date.toString() in state.loggedDates,
                                enabled  = date <= today,
                                onClick  = { onPickDate(date) },
                            )
                        }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onToday, enabled = selected != today) {
                Text(stringResource(R.string.calendar_today))
            }
        }
    }
}

@Composable
private fun RowScope.DayCell(
    date: LocalDate,
    selected: Boolean,
    isToday: Boolean,
    logged: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val textColor = when {
        selected -> colors.onPrimary
        enabled -> colors.onSurface
        else -> colors.onSurface.copy(alpha = 0.38f)
    }
    val dotColor = when {
        !logged -> Color.Transparent
        selected -> colors.onPrimary
        else -> colors.primary
    }

    val dateText = date.mediumText()
    val description = if (logged) stringResource(R.string.calendar_day_logged, dateText) else dateText

    var cell = Modifier
        .weight(1f)
        .aspectRatio(1f)
        .padding(2.dp)
        .clip(CircleShape)
    if (selected) {
        cell = cell.background(colors.primary)
    } else if (isToday) {
        cell = cell.border(1.dp, colors.primary, CircleShape)
    }

    Box(
        modifier = cell
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = description
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                date.dayOfMonth.toString(),
                modifier = Modifier.clearAndSetSemantics {},
                color = textColor,
                style = MaterialTheme.typography.bodyMedium,
            )
            Box(Modifier.size(4.dp).clip(CircleShape).background(dotColor))
        }
    }
}
