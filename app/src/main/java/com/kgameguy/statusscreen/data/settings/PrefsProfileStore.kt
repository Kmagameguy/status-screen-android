package com.kgameguy.statusscreen.data.settings

import android.content.SharedPreferences
import androidx.core.content.edit
import com.kgameguy.statusscreen.model.settings.Features
import com.kgameguy.statusscreen.model.settings.RemoteSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.DateTimeException
import java.time.ZoneId

class PrefsProfileStore(private val prefs: SharedPreferences) : ProfileStore {

    @Volatile
    private var timezoneName: String = prefs.getString(KEY_TIMEZONE, null) ?: ""

    private val goalState = MutableStateFlow(prefs.getInt(KEY_GOAL, DEFAULT_GOAL))
    private val zoneState = MutableStateFlow(zoneFor(timezoneName))
    private val featuresState = MutableStateFlow(
        Features(
            calories      = prefs.getBoolean(KEY_CALORIES, true),
            weight        = prefs.getBoolean(KEY_WEIGHT, true),
            bloodPressure = prefs.getBoolean(KEY_BLOOD_PRESSURE, true),
            journal       = prefs.getBoolean(KEY_JOURNAL, true),
            tags          = prefs.getBoolean(KEY_TAGS, true),
        )
    )

    override val dailyCalorieGoal: StateFlow<Int> = goalState.asStateFlow()
    override val zone: StateFlow<ZoneId> = zoneState.asStateFlow()
    override val features: StateFlow<Features> = featuresState.asStateFlow()

    override fun merge(remote: RemoteSettings?) {
        if (remote == null) {
            return
        }

        val before   = featuresState.value
        val goal     = remote.dailyCalorieGoal ?: goalState.value
        val zoneText = remote.timezone ?: timezoneName
        val features = Features(
            calories      = remote.calories ?: before.calories,
            weight        = remote.weight ?: before.weight,
            bloodPressure = remote.bloodPressure ?: before.bloodPressure,
            journal       = remote.journal ?: before.journal,
            tags          = remote.tags ?: before.tags,
        )

        prefs.edit {
            putInt(KEY_GOAL, goal)
            putString(KEY_TIMEZONE, zoneText)
            putBoolean(KEY_CALORIES, features.calories)
            putBoolean(KEY_WEIGHT, features.weight)
            putBoolean(KEY_BLOOD_PRESSURE, features.bloodPressure)
            putBoolean(KEY_JOURNAL, features.journal)
            putBoolean(KEY_TAGS, features.tags)
        }

        timezoneName        = zoneText
        goalState.value     = goal
        zoneState.value     = zoneFor(zoneText)
        featuresState.value = features
    }

    override fun reset() {
        prefs.edit {
            remove(KEY_GOAL)
            remove(KEY_TIMEZONE)
            remove(KEY_CALORIES)
            remove(KEY_WEIGHT)
            remove(KEY_BLOOD_PRESSURE)
            remove(KEY_JOURNAL)
            remove(KEY_TAGS)
        }

        timezoneName        = ""
        goalState.value     = DEFAULT_GOAL
        zoneState.value     = zoneFor("")
        featuresState.value = Features(
            calories      = true,
            weight        = true,
            bloodPressure = true,
            journal       = true,
            tags          = true,
        )
    }

    private fun zoneFor(name: String): ZoneId {
        if (name.isBlank()) {
            return ZoneId.systemDefault()
        }

        return try {
            ZoneId.of(name)
        } catch (error: DateTimeException) {
            ZoneId.systemDefault()
        }
    }

    companion object {
        const val DEFAULT_GOAL = 2000

        private const val KEY_GOAL           = "daily_calorie_goal"
        private const val KEY_TIMEZONE       = "timezone"
        private const val KEY_CALORIES       = "calories_enabled"
        private const val KEY_WEIGHT         = "weight_enabled"
        private const val KEY_BLOOD_PRESSURE = "blood_pressure_enabled"
        private const val KEY_JOURNAL        = "journal_enabled"
        private const val KEY_TAGS           = "tags_enabled"
    }
}
