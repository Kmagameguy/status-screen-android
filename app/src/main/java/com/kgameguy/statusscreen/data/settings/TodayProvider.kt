package com.kgameguy.statusscreen.data.settings

import java.time.Clock
import java.time.LocalDate

class TodayProvider(
    private val profile: ProfileSettings,
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    fun today(): LocalDate {
        return LocalDate.now(clock.withZone(profile.zone.value))
    }
}
