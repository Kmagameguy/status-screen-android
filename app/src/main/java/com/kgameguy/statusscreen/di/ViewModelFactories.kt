package com.kgameguy.statusscreen.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kgameguy.statusscreen.data.repository.CalendarRepository
import com.kgameguy.statusscreen.data.repository.DayRepository
import com.kgameguy.statusscreen.data.repository.ReportRepository
import com.kgameguy.statusscreen.data.repository.SessionRepository
import com.kgameguy.statusscreen.data.repository.SyncRepository
import com.kgameguy.statusscreen.data.repository.TagRepository
import com.kgameguy.statusscreen.data.settings.ProfileSettings
import com.kgameguy.statusscreen.data.settings.SessionInfo
import com.kgameguy.statusscreen.data.settings.SyncStateInfo
import com.kgameguy.statusscreen.data.settings.TodayProvider
import com.kgameguy.statusscreen.ui.day.CalendarViewModel
import com.kgameguy.statusscreen.ui.day.DayViewModel
import com.kgameguy.statusscreen.ui.day.TagsViewModel
import com.kgameguy.statusscreen.ui.login.SessionViewModel
import com.kgameguy.statusscreen.ui.report.ReportViewModel
import com.kgameguy.statusscreen.ui.sync.SyncViewModel

fun appViewModelFactory(
    days: DayRepository,
    tags: TagRepository,
    reports: ReportRepository,
    calendar: CalendarRepository,
    sessions: SessionRepository,
    sync: SyncRepository,
    session: SessionInfo,
    syncState: SyncStateInfo,
    profile: ProfileSettings,
    today: TodayProvider,
): ViewModelProvider.Factory {
    return viewModelFactory {
        initializer { DayViewModel(days, profile, today) }
        initializer { TagsViewModel(tags) }
        initializer { CalendarViewModel(calendar, profile, today) }
        initializer { ReportViewModel(reports, profile, today, syncState) }
        initializer { SessionViewModel(sessions, session) }
        initializer { SyncViewModel(sync, session, syncState) }
    }
}
