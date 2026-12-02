package com.kgameguy.statusscreen.ui.day

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kgameguy.statusscreen.data.repository.DayRepository
import com.kgameguy.statusscreen.data.settings.ProfileSettings
import com.kgameguy.statusscreen.data.settings.TodayProvider
import com.kgameguy.statusscreen.model.day.DayData
import com.kgameguy.statusscreen.model.day.FoodSuggestion
import com.kgameguy.statusscreen.model.format.Limits
import com.kgameguy.statusscreen.model.format.squish
import com.kgameguy.statusscreen.model.settings.Features
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DayUiState(
    val today: LocalDate,
    val date: LocalDate,
    val features: Features,
    val dailyCalorieGoal: Int,
    val day: DayData = DayData(),
    val suggestions: List<FoodSuggestion> = emptyList(),
) {
    val canGoForward: Boolean
        get() {
            return date < today
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class DayViewModel(
    private val days: DayRepository,
    private val profile: ProfileSettings,
    private val todayProvider: TodayProvider,
) : ViewModel() {

    private class DateInfo(val date: LocalDate, val today: LocalDate)

    private class PreferenceInfo(val features: Features, val goal: Int)

    private val initialToday = todayProvider.today()
    private val selectedDate = MutableStateFlow(initialToday)
    private val today = MutableStateFlow(initialToday)
    private val suggestionQuery = MutableStateFlow("")

    private val dayData: Flow<DayData> = selectedDate.flatMapLatest { date -> days.observeDay(date) }

    private val suggestions: Flow<List<FoodSuggestion>> =
        suggestionQuery.flatMapLatest { query -> days.observeSuggestions(query) }

    val state: StateFlow<DayUiState> = combine(
        combine(selectedDate, today) { date, now -> DateInfo(date, now) },
        combine(profile.features, profile.dailyCalorieGoal) { features, goal ->
            PreferenceInfo(features, goal)
        },
        dayData,
        suggestions,
    ) { dates, prefs, data, found ->
        DayUiState(
            today = dates.today,
            date = dates.date,
            features = prefs.features,
            dailyCalorieGoal = prefs.goal,
            day = data,
            suggestions = found,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = DayUiState(
            today = initialToday,
            date = initialToday,
            features = profile.features.value,
            dailyCalorieGoal = profile.dailyCalorieGoal.value,
        ),
    )

    init {
        profile.zone.onEach { refreshToday() }.launchIn(viewModelScope)
    }

    fun refreshToday() {
        val previous = today.value
        val now = todayProvider.today()
        today.value = now

        if (selectedDate.value == previous && now != previous) {
            showDate(now)
        }
        if (selectedDate.value > now) {
            showDate(now)
        }
    }

    private fun showDate(date: LocalDate) {
        selectedDate.value = date
        suggestionQuery.value = ""
    }

    fun goToPreviousDay() {
        showDate(selectedDate.value.minusDays(1))
    }

    fun goToNextDay() {
        if (selectedDate.value < today.value) {
            showDate(selectedDate.value.plusDays(1))
        }
    }

    fun goToDate(date: LocalDate) {
        if (date <= today.value) {
            showDate(date)
        }
    }

    fun goToToday() {
        showDate(today.value)
    }

    fun updateSuggestionQuery(raw: String) {
        suggestionQuery.value = squish(raw)
    }

    fun addFood(name: String, calories: Int) {
        val date = selectedDate.value
        viewModelScope.launch { days.addFood(date, name, calories) }
    }

    fun removeFood(uuid: String) {
        viewModelScope.launch { days.removeFood(uuid) }
    }

    fun saveWeight(tenths: Int) {
        val date = selectedDate.value
        viewModelScope.launch { days.saveWeight(date, tenths) }
    }

    fun removeWeight() {
        val date = selectedDate.value
        viewModelScope.launch { days.removeWeight(date) }
    }

    fun saveBloodPressure(systolic: Int, diastolic: Int) {
        val date = selectedDate.value
        viewModelScope.launch { days.saveBloodPressure(date, systolic, diastolic) }
    }

    fun removeBloodPressure() {
        val date = selectedDate.value
        viewModelScope.launch { days.removeBloodPressure(date) }
    }

    fun saveJournal(note: String) {
        val cleaned = note.trim().take(Limits.MAX_NOTE_LENGTH)
        if (cleaned.isEmpty()) {
            return
        }

        val date = selectedDate.value
        viewModelScope.launch { days.saveJournal(date, cleaned) }
    }

    fun removeJournal() {
        val date = selectedDate.value
        viewModelScope.launch { days.removeJournal(date) }
    }
}
