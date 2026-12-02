package com.kgameguy.statusscreen.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.kgameguy.statusscreen.ui.about.AboutScreen
import com.kgameguy.statusscreen.ui.day.CalendarViewModel
import com.kgameguy.statusscreen.ui.day.DayScreen
import com.kgameguy.statusscreen.ui.day.DayTopBar
import com.kgameguy.statusscreen.ui.day.DayViewModel
import com.kgameguy.statusscreen.ui.day.TagsViewModel
import com.kgameguy.statusscreen.ui.login.SessionViewModel
import com.kgameguy.statusscreen.ui.report.ReportScreen
import com.kgameguy.statusscreen.ui.report.ReportViewModel
import com.kgameguy.statusscreen.ui.sync.SyncViewModel
import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen : NavKey {
    @Serializable
    data object Day : Screen

    @Serializable
    data object Report : Screen

    @Serializable
    data object About : Screen
}

@Composable
fun AppNavigation(
    factory: ViewModelProvider.Factory,
    sessionVm: SessionViewModel,
    syncVm: SyncViewModel,
) {
    val startScreen: NavKey = Screen.Day
    val backStack = rememberNavBackStack(startScreen)

    val dayVm: DayViewModel = viewModel(factory = factory)

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        dayVm.refreshToday()
        syncVm.syncOnOpen()
    }

    NavDisplay(
        backStack = backStack,
        entryProvider = entryProvider {
            entry<Screen.Day> { _ ->
                val tagsVm: TagsViewModel = viewModel(factory = factory)
                val calendarVm: CalendarViewModel = viewModel(factory = factory)

                DayScreen(
                    vm = dayVm,
                    tagsVm = tagsVm,
                    calendarVm = calendarVm,
                    onOpenAbout = { backStack.add(Screen.About) },
                    header = {
                        DayTopBar(
                            sync         = syncVm,
                            onOpenReport = { backStack.add(Screen.Report) },
                            onSignOut    = {
                                sessionVm.signOut()
                                syncVm.clearNotice()
                            },
                        )
                    },
                )
            }
            entry<Screen.Report> { _ ->
                val reportVm: ReportViewModel = viewModel(factory = factory)

                ReportScreen(reportVm, onBack = { backStack.removeLastOrNull() })
            }
            entry<Screen.About> { _ ->
                AboutScreen(onBack = { backStack.removeLastOrNull() })
            }
        },
    )
}
