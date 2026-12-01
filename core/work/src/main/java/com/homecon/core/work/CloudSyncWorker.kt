package com.homecon.core.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.homecon.core.cloud.CloudSyncManager
import com.homecon.core.cloud.contract.NoOpCloudDataSource
import com.homecon.core.database.HomEconDatabase
import com.homecon.core.database.datasource.CalendarLocalDataSource
import com.homecon.core.database.datasource.FinanceLocalDataSource
import com.homecon.core.database.datasource.SisLocalDataSource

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
