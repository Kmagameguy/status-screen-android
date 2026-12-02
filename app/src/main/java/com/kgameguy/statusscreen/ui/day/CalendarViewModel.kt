package com.kgameguy.statusscreen.ui.day

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kgameguy.statusscreen.data.repository.CalendarRepository
import com.kgameguy.statusscreen.data.settings.ProfileSettings
import com.kgameguy.statusscreen.data.settings.TodayProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth

data class CalendarUiState(
    val month: YearMonth,
    val loggedDates: Set<String> = emptySet(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    calendar: CalendarRepository,
    profile: ProfileSettings,
    private val todayProvider: TodayProvider,
) : ViewModel() {

    private val visibleMonth = MutableStateFlow(YearMonth.from(todayProvider.today()))

    private val loggedDates = visibleMonth.flatMapLatest { month ->
        calendar.observeLoggedDates(month.atDay(1), month.atEndOfMonth())
    }

    val state: StateFlow<CalendarUiState> = combine(
        visibleMonth,
        profile.features,
        loggedDates,
    ) { month, features, logged ->
        CalendarUiState(month, logged.forFeatures(features))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = CalendarUiState(visibleMonth.value),
    )

    fun showMonth(month: YearMonth) {
        val latest = YearMonth.from(todayProvider.today())
        visibleMonth.value = if (month > latest) latest else month
    }

    fun previousMonth() {
        showMonth(visibleMonth.value.minusMonths(1))
    }

    fun nextMonth() {
        showMonth(visibleMonth.value.plusMonths(1))
    }
}
