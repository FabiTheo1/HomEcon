package com.homecon.core.cloud.contract

import com.homecon.core.model.HouseholdTask
import com.homecon.core.model.PortfolioPosition
import com.homecon.core.model.SavingsGoal
import com.homecon.core.model.Transaction

// Default offline-safe remote implementation; keeps items pending until cloud is enabled.
class NoOpCloudDataSource :
    FinanceRemoteDataSource,
    SisRemoteDataSource,
    CalendarRemoteDataSource {

    override suspend fun pushTransactions(items: List<Transaction>): CloudResult<List<String>> =
        CloudResult.Success(emptyList())

    override suspend fun pullTransactions(sinceEpochMillis: Long): CloudResult<List<Transaction>> =
        CloudResult.Success(emptyList())

    override suspend fun pushSavingsGoals(items: List<SavingsGoal>): CloudResult<List<String>> =
        CloudResult.Success(emptyList())

    override suspend fun pullSavingsGoals(sinceEpochMillis: Long): CloudResult<List<SavingsGoal>> =
        CloudResult.Success(emptyList())

    override suspend fun pushPortfolioPositions(
        items: List<PortfolioPosition>,
    ): CloudResult<List<String>> = CloudResult.Success(emptyList())

    override suspend fun pullPortfolioPositions(
        sinceEpochMillis: Long,
    ): CloudResult<List<PortfolioPosition>> = CloudResult.Success(emptyList())

    override suspend fun pushTasks(items: List<HouseholdTask>): CloudResult<List<String>> =
        CloudResult.Success(emptyList())

    override suspend fun pullTasks(sinceEpochMillis: Long): CloudResult<List<HouseholdTask>> =
        CloudResult.Success(emptyList())
}
