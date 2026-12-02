package com.kgameguy.statusscreen.di

import android.content.Context
import android.os.Build
import androidx.lifecycle.ViewModelProvider
import com.kgameguy.statusscreen.data.local.AppDatabase
import com.kgameguy.statusscreen.data.local.RoomTransactionRunner
import com.kgameguy.statusscreen.data.local.TransactionRunner
import com.kgameguy.statusscreen.data.remote.SyncApi
import com.kgameguy.statusscreen.data.remote.SyncRemote
import com.kgameguy.statusscreen.data.remote.codec.CodecRegistry
import com.kgameguy.statusscreen.data.repository.CalendarRepository
import com.kgameguy.statusscreen.data.repository.DayRepository
import com.kgameguy.statusscreen.data.repository.ReportRepository
import com.kgameguy.statusscreen.data.repository.RoomCalendarRepository
import com.kgameguy.statusscreen.data.repository.RoomDayRepository
import com.kgameguy.statusscreen.data.repository.RoomReportRepository
import com.kgameguy.statusscreen.data.repository.RoomSessionRepository
import com.kgameguy.statusscreen.data.repository.RoomSyncRepository
import com.kgameguy.statusscreen.data.repository.RoomTagRepository
import com.kgameguy.statusscreen.data.repository.SessionRepository
import com.kgameguy.statusscreen.data.repository.SyncRepository
import com.kgameguy.statusscreen.data.repository.TagRepository
import com.kgameguy.statusscreen.data.settings.PrefsProfileStore
import com.kgameguy.statusscreen.data.settings.PrefsSessionStore
import com.kgameguy.statusscreen.data.settings.PrefsSyncStateStore
import com.kgameguy.statusscreen.data.settings.ProfileStore
import com.kgameguy.statusscreen.data.settings.SessionStore
import com.kgameguy.statusscreen.data.settings.SettingsPrefs
import com.kgameguy.statusscreen.data.settings.SyncStateStore
import com.kgameguy.statusscreen.data.settings.TodayProvider
import com.kgameguy.statusscreen.data.sync.Outbox
import com.kgameguy.statusscreen.data.sync.RemoteChangeApplier
import com.kgameguy.statusscreen.data.sync.SyncEngine
import com.kgameguy.statusscreen.data.sync.SyncRegistry
import com.kgameguy.statusscreen.data.sync.SyncScheduler
import com.kgameguy.statusscreen.data.sync.WorkManagerSyncScheduler
import com.kgameguy.statusscreen.data.sync.record.TagStore

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = SettingsPrefs.open(appContext)

    val database: AppDatabase = AppDatabase.create(appContext)
    private val transactions: TransactionRunner = RoomTransactionRunner(database)

    val session: SessionStore = PrefsSessionStore(preferences)
    private val syncState: SyncStateStore = PrefsSyncStateStore(preferences)
    private val profile: ProfileStore = PrefsProfileStore(preferences)
    private val todayProvider = TodayProvider(profile)

    val scheduler: SyncScheduler = WorkManagerSyncScheduler(appContext)

    private val codecs = CodecRegistry.standard()
    private val remote: SyncRemote = SyncApi(codecs = codecs)
    private val outbox = Outbox(database.outboxDao(), codecs.dependentTypes)
    private val registry = SyncRegistry.standard(database, outbox)
    private val applier = RemoteChangeApplier(registry, outbox, transactions)

    val syncEngine = SyncEngine(
        remote       = remote,
        session      = session,
        syncState    = syncState,
        profile      = profile,
        outbox       = outbox,
        registry     = registry,
        applier      = applier,
        transactions = transactions,
    )

    val dayRepository: DayRepository = RoomDayRepository(
        foods          = database.foodDao(),
        weights        = database.weightDao(),
        bloodPressures = database.bloodPressureDao(),
        journals       = database.journalDao(),
        tags           = database.tagDao(),
        outbox         = outbox,
        transactions   = transactions,
        scheduler      = scheduler,
    )
    val tagRepository: TagRepository = RoomTagRepository(
        tags         = database.tagDao(),
        tagStore     = TagStore(database.tagDao(), outbox),
        outbox       = outbox,
        transactions = transactions,
        scheduler    = scheduler,
    )
    val reportRepository: ReportRepository = RoomReportRepository(database.reportDao())
    val calendarRepository: CalendarRepository = RoomCalendarRepository(
        foods          = database.foodDao(),
        weights        = database.weightDao(),
        bloodPressures = database.bloodPressureDao(),
        journals       = database.journalDao(),
        tags           = database.tagDao(),
    )
    val syncRepository: SyncRepository = RoomSyncRepository(syncEngine, outbox)
    val sessionRepository: SessionRepository = RoomSessionRepository(
        database   = database,
        engine     = syncEngine,
        remote     = remote,
        session    = session,
        syncState  = syncState,
        profile    = profile,
        scheduler  = scheduler,
        deviceName = Build.MODEL,
    )

    val viewModelFactory: ViewModelProvider.Factory = appViewModelFactory(
        days       = dayRepository,
        tags       = tagRepository,
        reports    = reportRepository,
        calendar   = calendarRepository,
        sessions   = sessionRepository,
        sync       = syncRepository,
        session    = session,
        syncState  = syncState,
        profile    = profile,
        today      = todayProvider,
    )
}
