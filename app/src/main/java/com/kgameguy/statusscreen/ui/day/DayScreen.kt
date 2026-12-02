package com.kgameguy.statusscreen.ui.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.ui.common.SectionCard
import java.time.YearMonth

@Composable
fun DayScreen(
    vm: DayViewModel,
    tagsVm: TagsViewModel,
    calendarVm: CalendarViewModel,
    onOpenAbout: () -> Unit = {},
    header: @Composable () -> Unit = {},
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val tagMessage by tagsVm.message.collectAsStateWithLifecycle()
    val calendarState by calendarVm.state.collectAsStateWithLifecycle()
    var calendarOpen by rememberSaveable { mutableStateOf(false) }
    val day      = state.day
    val date     = state.date
    val features = state.features
    val tagText  = tagMessage?.text()

    LaunchedEffect(date) {
        calendarVm.showMonth(YearMonth.from(date))
    }

    Scaffold { innerPadding ->
        LazyColumn(
            modifier            = Modifier.fillMaxSize().padding(innerPadding).imePadding(),
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") {
                header()
            }

            item(key = "day-header") {
                DayHeader(
                    date             = date,
                    canGoForward     = state.canGoForward,
                    calendarOpen     = calendarOpen,
                    onPrevious       = vm::goToPreviousDay,
                    onNext           = vm::goToNextDay,
                    onToggleCalendar = { calendarOpen = !calendarOpen },
                )
            }

            if (calendarOpen) {
                item(key = "calendar") {
                    CalendarCard(
                        state           = calendarState,
                        selected        = date,
                        today           = state.today,
                        onPickDate      = { picked ->
                            vm.goToDate(picked)
                            calendarOpen = false
                        },
                        onToday         = {
                            vm.goToToday()
                            calendarOpen = false
                        },
                        onPreviousMonth = calendarVm::previousMonth,
                        onNextMonth     = calendarVm::nextMonth,
                    )
                }
            }

            if (features.allDisabled) {
                item(key = "nothing-enabled") {
                    SectionCard(stringResource(R.string.nothing_to_track_title)) {
                        Text(stringResource(R.string.nothing_to_track_body))
                    }
                }
            }

            if (features.calories) {
                item(key = "calories-$date") {
                    CaloriesCard(
                        foods         = day.foods,
                        goal          = state.dailyCalorieGoal,
                        suggestions   = state.suggestions,
                        onQueryChange = vm::updateSuggestionQuery,
                        onAdd         = vm::addFood,
                        onRemove      = vm::removeFood,
                    )
                }
            }
            if (features.weight) {
                item(key = "weight-$date") {
                    WeightCard(
                        weight   = day.weight,
                        previous = day.previousWeight,
                        onSave   = vm::saveWeight,
                        onRemove = vm::removeWeight,
                    )
                }
            }
            if (features.bloodPressure) {
                item(key = "bp-$date") {
                    BloodPressureCard(
                        reading  = day.bloodPressure,
                        previous = day.previousBloodPressure,
                        onSave   = vm::saveBloodPressure,
                        onRemove = vm::removeBloodPressure,
                    )
                }
            }
            if (features.journal) {
                item(key = "journal-$date") {
                    JournalCard(
                        journal  = day.journal,
                        onSave   = vm::saveJournal,
                        onRemove = vm::removeJournal,
                    )
                }
            }
            if (features.tags) {
                item(key = "tags-$date") {
                    TagsCard(
                        tags     = day.tags,
                        dayTags  = day.dayTags,
                        message  = tagText,
                        onToggle = { tagUuid, on -> tagsVm.toggleTag(tagUuid, date, on) },
                        onCreate = tagsVm::createTag,
                        onRename = tagsVm::renameTag,
                        onDelete = tagsVm::deleteTag,
                    )
                }
            }

            item(key = "about") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    TextButton(onClick = onOpenAbout) { Text(stringResource(R.string.about_open)) }
                }
            }
        }
    }
}
