package com.kgameguy.statusscreen

import android.app.Application
import androidx.work.Configuration
import com.kgameguy.statusscreen.data.sync.SyncWorkerFactory
import com.kgameguy.statusscreen.di.AppContainer

class StatusScreenApp : Application(), Configuration.Provider {
    val container: AppContainer by lazy { AppContainer(this) }

    override val workManagerConfiguration: Configuration
        get() {
            return Configuration.Builder()
                .setWorkerFactory(SyncWorkerFactory(container.syncEngine))
                .build()
        }

    override fun onCreate() {
        super.onCreate()

        if (container.session.loggedIn.value) {
            container.scheduler.schedulePeriodic()
        }
    }
}
