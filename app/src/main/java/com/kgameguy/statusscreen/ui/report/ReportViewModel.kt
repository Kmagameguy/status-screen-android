package com.kgameguy.statusscreen.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kgameguy.statusscreen.data.repository.ReportRepository
import com.kgameguy.statusscreen.data.settings.ProfileSettings
import com.kgameguy.statusscreen.data.settings.SyncStateInfo
import com.kgameguy.statusscreen.data.settings.TodayProvider
import com.kgameguy.statusscreen.model.report.Report
import com.kgameguy.statusscreen.model.report.ReportBuilder
import com.kgameguy.statusscreen.model.report.ReportLimits
import com.kgameguy.statusscreen.model.report.ReportOptions
import com.kgameguy.statusscreen.model.report.ReportRange
import com.kgameguy.statusscreen.model.report.ResolvedRange
import com.kgameguy.statusscreen.model.settings.Features
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class ReportUiState(
    val range: ResolvedRange,
    val options: ReportOptions,
    val features: Features,
    val today: LocalDate,
    val report: Report? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModel(
    private val reports: ReportRepository,
    private val profile: ProfileSettings,
    private val todayProvider: TodayProvider,
    syncState: SyncStateInfo,
) : ViewModel() {

    private class LoadKey(
        val range: ResolvedRange,
        val options: ReportOptions,
        val features: Features,
        val goal: Int,
        val syncedAt: Long,
    )

    private val range   = MutableStateFlow(ReportRange.lastDays(ReportLimits.DEFAULT_RANGE_DAYS, todayProvider.today()))
    private val options = MutableStateFlow(ReportOptions())

    private val report: Flow<Report> = combine(
        range,
        options,
        profile.features,
        profile.dailyCalorieGoal,
        syncState.lastSyncAt,
    ) { selected, ticked, features, goal, syncedAt ->
        LoadKey(selected, ticked, features, goal, syncedAt)
    }.mapLatest { key ->
        val data = reports.load(key.range)
        ReportBuilder.build(key.range, key.options, key.features, key.goal, data)
    }

    val state: StateFlow<ReportUiState> = combine(
        range,
        options,
        profile.features,
        report,
    ) { selected, ticked, features, built ->
        ReportUiState(selected, ticked, features, todayProvider.today(), built)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ReportUiState(
            range    = range.value,
            options  = options.value,
            features = profile.features.value,
            today    = todayProvider.today(),
        ),
    )

    fun setStart(date: LocalDate) {
        range.value = ReportRange.resolve(date, range.value.end, todayProvider.today())
    }

    fun setEnd(date: LocalDate) {
        range.value = ReportRange.resolve(range.value.start, date, todayProvider.today())
    }

    fun useLastDays(days: Int) {
        range.value = ReportRange.lastDays(days, todayProvider.today())
    }

    fun updateOptions(newOptions: ReportOptions) {
        options.value = newOptions
    }
}
