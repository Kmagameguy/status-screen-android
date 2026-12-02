package com.kgameguy.statusscreen.data.sync

interface SyncScheduler {
    fun schedulePeriodic()

    fun syncSoon()

    fun cancelAll()
}
