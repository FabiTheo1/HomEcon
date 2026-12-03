package com.homecon.app

import android.app.Application
import com.homecon.app.data.CalendarTaskRepository
import com.homecon.app.data.DashboardRepository
import com.homecon.app.data.FinanceRepository
import com.homecon.app.data.StockSimulatorRepository
import com.homecon.app.data.local.CalendarLocalDataSource
import com.homecon.app.data.local.FinanceLocalDataSource
import com.homecon.app.data.local.HomEconDatabase
import com.homecon.app.data.local.SisLocalDataSource
import com.homecon.app.data.remote.NoOpCloudDataSource
import com.homecon.app.data.remote.StockRemoteDataSource
import com.homecon.app.worker.ReminderScheduler

class HomEconApplication : Application() {

    val database: HomEconDatabase by lazy { HomEconDatabase.getInstance(this) }

    val financeLocalDataSource: FinanceLocalDataSource by lazy {
        FinanceLocalDataSource(database.transactionDao(), database.savingsGoalDao())
    }

    val sisLocalDataSource: SisLocalDataSource by lazy {
        SisLocalDataSource(database.stockQuoteDao(), database.portfolioPositionDao())
    }

    val calendarLocalDataSource: CalendarLocalDataSource by lazy {
        CalendarLocalDataSource(database.householdTaskDao())
    }

    val noOpCloudDataSource: NoOpCloudDataSource by lazy { NoOpCloudDataSource() }

    val stockRemoteDataSource: StockRemoteDataSource by lazy {
        // Placeholder endpoint until production market feed URL is configured.
        StockRemoteDataSource(StockRemoteDataSource.createService("https://api.homecon.local/v1/"))
    }

    val reminderScheduler: ReminderScheduler by lazy { ReminderScheduler(this) }

    val dashboardRepository: DashboardRepository by lazy {
        DashboardRepository(financeLocalDataSource, sisLocalDataSource, calendarLocalDataSource)
    }

    val financeRepository: FinanceRepository by lazy {
        FinanceRepository(
            localDataSource = financeLocalDataSource,
            remoteDataSource = noOpCloudDataSource,
            savingsGoalDao = database.savingsGoalDao(),
            accountTransferDao = database.accountTransferDao(),
        )
    }

    val stockSimulatorRepository: StockSimulatorRepository by lazy {
        StockSimulatorRepository(
            localDataSource = sisLocalDataSource,
            networkDataSource = stockRemoteDataSource,
            cloudRemoteDataSource = noOpCloudDataSource,
        )
    }

    val calendarTaskRepository: CalendarTaskRepository by lazy {
        CalendarTaskRepository(
            localDataSource = calendarLocalDataSource,
            remoteDataSource = noOpCloudDataSource,
            reminderScheduler = reminderScheduler,
        )
    }
}
