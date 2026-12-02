package com.kgameguy.statusscreen.testing

import com.kgameguy.statusscreen.data.repository.CalendarRepository
import com.kgameguy.statusscreen.data.repository.DayRepository
import com.kgameguy.statusscreen.data.repository.ReportRepository
import com.kgameguy.statusscreen.data.repository.SessionRepository
import com.kgameguy.statusscreen.data.repository.SignInResult
import com.kgameguy.statusscreen.data.repository.SyncRepository
import com.kgameguy.statusscreen.data.repository.TagRepository
import com.kgameguy.statusscreen.data.repository.TagResult
import com.kgameguy.statusscreen.data.settings.ProfileSettings
import com.kgameguy.statusscreen.data.settings.SessionInfo
import com.kgameguy.statusscreen.data.settings.SyncStateInfo
import com.kgameguy.statusscreen.model.day.DayData
import com.kgameguy.statusscreen.model.day.FoodSuggestion
import com.kgameguy.statusscreen.model.day.LoggedDates
import com.kgameguy.statusscreen.model.report.ReportData
import com.kgameguy.statusscreen.model.report.ResolvedRange
import com.kgameguy.statusscreen.model.settings.Features
import com.kgameguy.statusscreen.model.sync.SyncResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

class FakeClock(var now: Instant) : Clock() {
    override fun getZone(): ZoneId {
        return ZoneOffset.UTC
    }

    override fun withZone(zone: ZoneId): Clock {
        return fixed(now, zone)
    }

    override fun instant(): Instant {
        return now
    }
}

class FakeProfileSettings : ProfileSettings {
    override val dailyCalorieGoal = MutableStateFlow(2000)
    override val zone = MutableStateFlow<ZoneId>(ZoneOffset.UTC)
    override val features = MutableStateFlow(
        Features(calories = true, weight = true, bloodPressure = true, journal = true, tags = true)
    )
}

class FakeSessionInfo : SessionInfo {
    override val loggedIn = MutableStateFlow(true)
    override var serverUrl: String = "http://server"
    override var accountEmail: String? = null
}

class FakeSyncStateInfo : SyncStateInfo {
    override val lastSyncAt = MutableStateFlow(0L)
}

class FakeDayRepository : DayRepository {
    private val days = mutableMapOf<LocalDate, MutableStateFlow<DayData>>()

    val suggestionsByQuery = mutableMapOf<String, List<FoodSuggestion>>()

    val calls = mutableListOf<String>()

    fun dayFlow(date: LocalDate): MutableStateFlow<DayData> {
        return days.getOrPut(date) { MutableStateFlow(DayData()) }
    }

    override fun observeDay(date: LocalDate): Flow<DayData> {
        return dayFlow(date)
    }

    override fun observeSuggestions(query: String): Flow<List<FoodSuggestion>> {
        return flowOf(suggestionsByQuery[query] ?: emptyList())
    }

    override suspend fun addFood(date: LocalDate, name: String, calories: Int) {
        calls.add("addFood $date $name $calories")
    }

    override suspend fun removeFood(uuid: String) {
        calls.add("removeFood $uuid")
    }

    override suspend fun saveWeight(date: LocalDate, tenths: Int) {
        calls.add("saveWeight $date $tenths")
    }

    override suspend fun removeWeight(date: LocalDate) {
        calls.add("removeWeight $date")
    }

    override suspend fun saveBloodPressure(date: LocalDate, systolic: Int, diastolic: Int) {
        calls.add("saveBloodPressure $date $systolic/$diastolic")
    }

    override suspend fun removeBloodPressure(date: LocalDate) {
        calls.add("removeBloodPressure $date")
    }

    override suspend fun saveJournal(date: LocalDate, note: String) {
        calls.add("saveJournal $date $note")
    }

    override suspend fun removeJournal(date: LocalDate) {
        calls.add("removeJournal $date")
    }
}

class FakeTagRepository : TagRepository {
    var createResult = TagResult.DONE
    var renameResult = TagResult.DONE
    val calls = mutableListOf<String>()

    override suspend fun create(name: String): TagResult {
        calls.add("create $name")
        return createResult
    }

    override suspend fun rename(uuid: String, name: String): TagResult {
        calls.add("rename $uuid $name")
        return renameResult
    }

    override suspend fun delete(uuid: String) {
        calls.add("delete $uuid")
    }

    override suspend fun setOnDay(tagUuid: String, date: LocalDate, on: Boolean) {
        calls.add("setOnDay $tagUuid $date $on")
    }
}

class FakeReportRepository : ReportRepository {
    var data = ReportData()
    val loaded = mutableListOf<ResolvedRange>()

    override suspend fun load(range: ResolvedRange): ReportData {
        loaded.add(range)
        return data
    }
}

class FakeSessionRepository : SessionRepository {
    var signInResult: SignInResult = SignInResult.Success
    val calls = mutableListOf<String>()

    override suspend fun signIn(serverInput: String, email: String, password: String): SignInResult {
        calls.add("signIn $serverInput $email")
        return signInResult
    }

    override suspend fun signOut() {
        calls.add("signOut")
    }
}

class FakeSyncRepository : SyncRepository {
    val pending = MutableStateFlow(0)
    val flagged = MutableStateFlow(0)
    var syncResult: SyncResult = SyncResult.Success(0)

    var syncGate: CompletableDeferred<Unit>? = null
    val calls = mutableListOf<String>()

    override fun observePendingCount(): Flow<Int> {
        return pending
    }

    override fun observeFlaggedCount(): Flow<Int> {
        return flagged
    }

    override suspend fun syncNow(): SyncResult {
        calls.add("syncNow")
        val gate = syncGate
        gate?.await()
        return syncResult
    }

    override suspend fun retryFlagged() {
        calls.add("retryFlagged")
    }
}

class FakeCalendarRepository : CalendarRepository {
    val logged = MutableStateFlow(LoggedDates())

    val requested = mutableListOf<Pair<LocalDate, LocalDate>>()

    override fun observeLoggedDates(start: LocalDate, end: LocalDate): Flow<LoggedDates> {
        requested.add(start to end)
        return logged
    }
}
