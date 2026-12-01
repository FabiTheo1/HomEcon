package com.homecon.core.cloud.firebase

import com.homecon.core.cloud.contract.CalendarRemoteDataSource
import com.homecon.core.cloud.contract.CloudResult
import com.homecon.core.cloud.contract.FinanceRemoteDataSource
import com.homecon.core.cloud.contract.SisRemoteDataSource
import com.homecon.core.model.HouseholdTask
import com.homecon.core.model.PortfolioPosition
import com.homecon.core.model.SavingsGoal
import com.homecon.core.model.Transaction

// Placeholder for future Firestore SDK integration without coupling UI or ViewModels.
class FirebaseCloudDataSourceStub :
    FinanceRemoteDataSource,
    SisRemoteDataSource,
    CalendarRemoteDataSource {

    override suspend fun pushTransactions(items: List<Transaction>): CloudResult<List<String>> =
        notConfiguredError()

    override suspend fun pullTransactions(sinceEpochMillis: Long): CloudResult<List<Transaction>> =
        notConfiguredError()

    override suspend fun pushSavingsGoals(items: List<SavingsGoal>): CloudResult<List<String>> =
        notConfiguredError()

    override suspend fun pullSavingsGoals(sinceEpochMillis: Long): CloudResult<List<SavingsGoal>> =
        notConfiguredError()

    override suspend fun pushPortfolioPositions(
        items: List<PortfolioPosition>,
    ): CloudResult<List<String>> = notConfiguredError()

    override suspend fun pullPortfolioPositions(
        sinceEpochMillis: Long,
    ): CloudResult<List<PortfolioPosition>> = notConfiguredError()

    override suspend fun pushTasks(items: List<HouseholdTask>): CloudResult<List<String>> =
        notConfiguredError()

    override suspend fun pullTasks(sinceEpochMillis: Long): CloudResult<List<HouseholdTask>> =
        notConfiguredError()

    private fun notConfiguredError(): CloudResult.Error =
        CloudResult.Error(message = "Firebase Firestore SDK not yet configured")
}
