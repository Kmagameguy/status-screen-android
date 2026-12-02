package com.kgameguy.statusscreen.ui.day

import com.kgameguy.statusscreen.data.settings.TodayProvider
import com.kgameguy.statusscreen.model.day.DayData
import com.kgameguy.statusscreen.model.day.FoodSuggestion
import com.kgameguy.statusscreen.model.entity.FoodEntry
import com.kgameguy.statusscreen.model.format.Limits
import com.kgameguy.statusscreen.testing.FakeClock
import com.kgameguy.statusscreen.testing.FakeDayRepository
import com.kgameguy.statusscreen.testing.FakeProfileSettings
import com.kgameguy.statusscreen.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class DayViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val today = LocalDate.of(2026, 11, 5)
    private val clock = FakeClock(Instant.parse("2026-11-05T12:00:00Z"))
    private val profile = FakeProfileSettings()
    private val days = FakeDayRepository()

    private fun viewModel(): DayViewModel {
        return DayViewModel(days, profile, TodayProvider(profile, clock))
    }

    @Test
    fun `it starts on today and cannot go forward from it`() {
        val vm = viewModel()

        assertEquals(today, vm.state.value.date)
        assertFalse(vm.state.value.canGoForward)

        vm.goToNextDay()

        assertEquals(today, vm.state.value.date)
    }

    @Test
    fun `going back and forward changes the day, and forward stops at today`() {
        val vm = viewModel()

        vm.goToPreviousDay()
        vm.goToPreviousDay()
        assertEquals(today.minusDays(2), vm.state.value.date)
        assertTrue(vm.state.value.canGoForward)

        vm.goToNextDay()
        vm.goToNextDay()
        vm.goToNextDay()
        assertEquals(today, vm.state.value.date)
    }

    @Test
    fun `it shows what the repository has for the selected day`() {
        val toast = FoodEntry("f1", "Toast", 90, today.toString(), 1L)
        days.dayFlow(today).value = DayData(foods = listOf(toast))
        val vm = viewModel()

        assertEquals(listOf(toast), vm.state.value.day.foods)

        vm.goToPreviousDay()
        assertTrue(vm.state.value.day.foods.isEmpty())

        days.dayFlow(today).value = DayData(foods = listOf(toast, toast.copy(uuid = "f2")))
        vm.goToNextDay()
        assertEquals(2, vm.state.value.day.foods.size)
    }

    @Test
    fun `the calorie goal and features follow the profile`() {
        val vm = viewModel()

        profile.dailyCalorieGoal.value = 1500
        profile.features.value = profile.features.value.copy(journal = false)

        assertEquals(1500, vm.state.value.dailyCalorieGoal)
        assertFalse(vm.state.value.features.journal)
    }

    @Test
    fun `when midnight passes while viewing today, the screen follows to the new day`() {
        val vm = viewModel()

        clock.now = Instant.parse("2026-11-06T00:30:00Z")
        vm.refreshToday()

        assertEquals(today.plusDays(1), vm.state.value.today)
        assertEquals(today.plusDays(1), vm.state.value.date)
    }

    @Test
    fun `when midnight passes while viewing an older day, the screen stays put`() {
        val vm = viewModel()
        vm.goToPreviousDay()

        clock.now = Instant.parse("2026-11-06T00:30:00Z")
        vm.refreshToday()

        assertEquals(today.plusDays(1), vm.state.value.today)
        assertEquals(today.minusDays(1), vm.state.value.date)
    }

    @Test
    fun `a time zone pushed by the server moves today`() {
        val vm = viewModel()

        profile.zone.value = ZoneId.of("Pacific/Auckland")

        assertEquals(today.plusDays(1), vm.state.value.today)
        assertEquals(today.plusDays(1), vm.state.value.date)
    }

    @Test
    fun `jumping to a date opens it`() {
        val vm = viewModel()

        vm.goToDate(LocalDate.of(2026, 10, 12))

        assertEquals(LocalDate.of(2026, 10, 12), vm.state.value.date)
        assertTrue(vm.state.value.canGoForward)
    }

    @Test
    fun `jumping to a date in the future is refused`() {
        val vm = viewModel()

        vm.goToDate(today.plusDays(1))

        assertEquals(today, vm.state.value.date)
    }

    @Test
    fun `jumping to today comes back from an older day`() {
        val vm = viewModel()
        vm.goToDate(today.minusDays(20))

        vm.goToToday()

        assertEquals(today, vm.state.value.date)
        assertFalse(vm.state.value.canGoForward)
    }

    @Test
    fun `jumping to another date forgets what was being typed`() {
        days.suggestionsByQuery["sand"] = listOf(FoodSuggestion("Sandwich", 450, "2026-11-01"))
        val vm = viewModel()
        vm.updateSuggestionQuery("sand")

        vm.goToDate(today.minusDays(3))

        assertTrue(vm.state.value.suggestions.isEmpty())
    }

    @Test
    fun `writes go to the day being viewed`() {
        val vm = viewModel()
        vm.goToPreviousDay()
        val yesterday = today.minusDays(1)

        vm.addFood("Toast", 90)
        vm.saveWeight(2000)
        vm.removeWeight()
        vm.saveBloodPressure(120, 80)
        vm.removeBloodPressure()
        vm.removeJournal()
        vm.removeFood("f1")

        assertEquals(
            listOf(
                "addFood $yesterday Toast 90",
                "saveWeight $yesterday 2000",
                "removeWeight $yesterday",
                "saveBloodPressure $yesterday 120/80",
                "removeBloodPressure $yesterday",
                "removeJournal $yesterday",
                "removeFood f1",
            ),
            days.calls,
        )
    }

    @Test
    fun `a blank journal note is ignored and a long one is trimmed to the limit`() {
        val vm = viewModel()

        vm.saveJournal("   ")
        vm.saveJournal("  hello  ")
        vm.saveJournal("x".repeat(Limits.MAX_NOTE_LENGTH + 50))

        assertEquals(2, days.calls.size)
        assertEquals("saveJournal $today hello", days.calls[0])
        assertEquals("saveJournal $today ${"x".repeat(Limits.MAX_NOTE_LENGTH)}", days.calls[1])
    }

    @Test
    fun `what is typed in the food name field drives the suggestions`() {
        val sandwich = FoodSuggestion("Chicken Sandwich", 450, "2026-11-01")
        days.suggestionsByQuery["sand wich"] = listOf(sandwich)
        val vm = viewModel()

        vm.updateSuggestionQuery("  sand   wich ")

        assertEquals(listOf(sandwich), vm.state.value.suggestions)
    }

    @Test
    fun `changing day forgets what was being typed`() {
        days.suggestionsByQuery["sand"] = listOf(FoodSuggestion("Sandwich", 450, "2026-11-01"))
        val vm = viewModel()
        vm.updateSuggestionQuery("sand")
        assertEquals(1, vm.state.value.suggestions.size)

        vm.goToPreviousDay()

        assertTrue(vm.state.value.suggestions.isEmpty())
    }
}
