package com.homecon.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.homecon.app.data.local.CalendarLocalDataSource
import com.homecon.app.data.local.FinanceLocalDataSource
import com.homecon.app.data.local.HomEconDatabase
import com.homecon.app.data.local.SisLocalDataSource
import com.homecon.app.data.remote.CloudSyncManager
import com.homecon.app.data.remote.NoOpCloudDataSource

class CloudSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val db = HomEconDatabase.getInstance(applicationContext)
        val noOpRemote = NoOpCloudDataSource()
        val syncManager = CloudSyncManager(
            financeLocal = FinanceLocalDataSource(db.transactionDao(), db.savingsGoalDao()),
            sisLocal = SisLocalDataSource(db.stockQuoteDao(), db.portfolioPositionDao()),
            calendarLocal = CalendarLocalDataSource(db.householdTaskDao()),
            financeRemote = noOpRemote,
            sisRemote = noOpRemote,
            calendarRemote = noOpRemote,
        )

        val summary = syncManager.syncPending()
        return if (summary.failedCount == 0) Result.success() else Result.retry()
    }
}
