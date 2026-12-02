package com.kgameguy.statusscreen.ui.day

import com.kgameguy.statusscreen.data.settings.TodayProvider
import com.kgameguy.statusscreen.model.day.LoggedDates
import com.kgameguy.statusscreen.testing.FakeCalendarRepository
import com.kgameguy.statusscreen.testing.FakeClock
import com.kgameguy.statusscreen.testing.FakeProfileSettings
import com.kgameguy.statusscreen.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth

class CalendarViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val clock = FakeClock(Instant.parse("2026-11-05T12:00:00Z"))
    private val profile = FakeProfileSettings()
    private val calendar = FakeCalendarRepository()

    private fun viewModel(): CalendarViewModel {
        return CalendarViewModel(calendar, profile, TodayProvider(profile, clock))
    }

    @Test
    fun `it opens on the current month and asks for exactly that month`() {
        val vm = viewModel()

        assertEquals(YearMonth.of(2026, 11), vm.state.value.month)
        assertEquals(LocalDate.of(2026, 11, 1) to LocalDate.of(2026, 11, 30), calendar.requested.last())
    }

    @Test
    fun `going back a month loads that month`() {
        val vm = viewModel()

        vm.previousMonth()

        assertEquals(YearMonth.of(2026, 10), vm.state.value.month)
        assertEquals(LocalDate.of(2026, 10, 1) to LocalDate.of(2026, 10, 31), calendar.requested.last())
    }

    @Test
    fun `it cannot go past the current month`() {
        val vm = viewModel()

        vm.nextMonth()
        assertEquals(YearMonth.of(2026, 11), vm.state.value.month)

        vm.showMonth(YearMonth.of(2027, 3))
        assertEquals(YearMonth.of(2026, 11), vm.state.value.month)
    }

    @Test
    fun `going back and forward again returns to the same month`() {
        val vm = viewModel()

        vm.previousMonth()
        vm.previousMonth()
        vm.nextMonth()

        assertEquals(YearMonth.of(2026, 10), vm.state.value.month)
    }

    @Test
    fun `showing a month jumps straight to it`() {
        val vm = viewModel()

        vm.showMonth(YearMonth.of(2026, 2))

        assertEquals(YearMonth.of(2026, 2), vm.state.value.month)
    }

    @Test
    fun `logged days follow the repository`() {
        val vm = viewModel()

        calendar.logged.value = LoggedDates(calories = setOf("2026-11-03"), weight = setOf("2026-11-04"))

        assertEquals(setOf("2026-11-03", "2026-11-04"), vm.state.value.loggedDates)
    }

    @Test
    fun `days that only a turned-off feature logged are not marked`() {
        val vm = viewModel()
        calendar.logged.value = LoggedDates(calories = setOf("2026-11-03"), weight = setOf("2026-11-04"))

        profile.features.value = profile.features.value.copy(weight = false)

        assertEquals(setOf("2026-11-03"), vm.state.value.loggedDates)
    }
}
