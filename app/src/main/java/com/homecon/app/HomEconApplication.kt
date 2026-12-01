package com.homecon.app

import android.app.Application
import com.homecon.core.cloud.contract.NoOpCloudDataSource
import com.homecon.core.database.HomEconDatabase
import com.homecon.core.database.datasource.CalendarLocalDataSource
import com.homecon.core.database.datasource.FinanceLocalDataSource
import com.homecon.core.database.datasource.SisLocalDataSource
import com.homecon.feature.finance.data.FinanceRepository
import com.homecon.feature.home.data.DashboardRepository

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

    val dashboardRepository: DashboardRepository by lazy {
        DashboardRepository(financeLocalDataSource, sisLocalDataSource, calendarLocalDataSource)
    }

    val financeRepository: FinanceRepository by lazy {
        FinanceRepository(financeLocalDataSource, noOpCloudDataSource)
    }
}
