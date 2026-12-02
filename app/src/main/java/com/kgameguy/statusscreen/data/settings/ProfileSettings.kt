package com.kgameguy.statusscreen.data.settings

import com.kgameguy.statusscreen.model.settings.Features
import com.kgameguy.statusscreen.model.settings.RemoteSettings
import kotlinx.coroutines.flow.StateFlow
import java.time.ZoneId

interface ProfileSettings {
    val dailyCalorieGoal: StateFlow<Int>
    val zone: StateFlow<ZoneId>
    val features: StateFlow<Features>
}

interface ProfileStore : ProfileSettings {
    fun merge(remote: RemoteSettings?)

    fun reset()
}
