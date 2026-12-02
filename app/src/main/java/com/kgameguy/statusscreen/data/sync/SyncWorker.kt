package com.kgameguy.statusscreen.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters

class SyncWorker(
    context: Context,
    params: WorkerParameters,
    private val engine: SyncEngine,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        engine.sync()
        return Result.success()
    }
}

class SyncWorkerFactory(private val engine: SyncEngine) : WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? {
        if (workerClassName == SyncWorker::class.java.name) {
            return SyncWorker(appContext, workerParameters, engine)
        }
        return null
    }
}
