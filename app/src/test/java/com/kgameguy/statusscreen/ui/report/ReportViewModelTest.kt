package com.kgameguy.statusscreen.ui.report

import com.kgameguy.statusscreen.data.settings.TodayProvider
import com.kgameguy.statusscreen.model.entity.WeightEntry
import com.kgameguy.statusscreen.model.report.ReportData
import com.kgameguy.statusscreen.model.report.ReportLimits
import com.kgameguy.statusscreen.testing.FakeClock
import com.kgameguy.statusscreen.testing.FakeProfileSettings
import com.kgameguy.statusscreen.testing.FakeReportRepository
import com.kgameguy.statusscreen.testing.FakeSyncStateInfo
import com.kgameguy.statusscreen.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class ReportViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val today = LocalDate.of(2026, 11, 5)
    private val clock = FakeClock(Instant.parse("2026-11-05T12:00:00Z"))
    private val profile = FakeProfileSettings()
    private val syncState = FakeSyncStateInfo()
    private val reports = FakeReportRepository()

    private fun viewModel(): ReportViewModel {
        return ReportViewModel(reports, profile, TodayProvider(profile, clock), syncState)
    }

    @Test
    fun `it opens on the last 30 days and builds a report for them`() {
        val vm = viewModel()

        val state = vm.state.value
        assertEquals(today, state.range.end)
        assertEquals(today.minusDays((ReportLimits.DEFAULT_RANGE_DAYS - 1).toLong()), state.range.start)
        assertEquals(state.range, reports.loaded.last())
        assertNotNull(state.report)
    }

    @Test
    fun `changing the range reloads with the clamped dates`() {
        val vm = viewModel()

        vm.setEnd(today.plusDays(10))
        vm.setStart(today.minusDays(6))

        assertEquals(today, vm.state.value.range.end)
        assertEquals(today.minusDays(6), vm.state.value.range.start)
        assertEquals(vm.state.value.range, reports.loaded.last())
    }

    @Test
    fun `a range over the limit is cut and flagged`() {
        val vm = viewModel()

        vm.setStart(today.minusDays(1000))

        assertTrue(vm.state.value.range.truncated)
        assertEquals(ReportLimits.MAX_RANGE_DAYS, vm.state.value.range.dayCount)
    }

    @Test
    fun `quick ranges end today`() {
        val vm = viewModel()

        vm.useLastDays(90)

        assertEquals(90, vm.state.value.range.dayCount)
        assertEquals(today, vm.state.value.range.end)
    }

    @Test
    fun `unticking a section removes it from the report`() {
        reports.data = ReportData(weights = listOf(WeightEntry("w1", 2000, "2026-11-04", 0)))
        val vm = viewModel()
        assertNotNull(vm.state.value.report?.weight)

        vm.updateOptions(vm.state.value.options.copy(weight = false))

        assertNull(vm.state.value.report?.weight)
    }

    @Test
    fun `a feature the server turns off disappears from the report`() {
        val vm = viewModel()
        assertNotNull(vm.state.value.report?.calories)

        profile.features.value = profile.features.value.copy(calories = false)

        assertNull(vm.state.value.report?.calories)
        assertTrue(vm.state.value.features.weight)
    }

    @Test
    fun `finishing a sync reloads the report`() {
        val vm = viewModel()
        val before = reports.loaded.size

        syncState.lastSyncAt.value = 123L

        assertTrue(reports.loaded.size > before)
        assertNotNull(vm.state.value.report)
    }
}
