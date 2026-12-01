package com.homecon.core.cloud.contract

import com.homecon.core.model.SavingsGoal
import com.homecon.core.model.Transaction

interface FinanceRemoteDataSource {
    suspend fun pushTransactions(items: List<Transaction>): CloudResult<List<String>>
    suspend fun pullTransactions(sinceEpochMillis: Long): CloudResult<List<Transaction>>
    suspend fun pushSavingsGoals(items: List<SavingsGoal>): CloudResult<List<String>>
    suspend fun pullSavingsGoals(sinceEpochMillis: Long): CloudResult<List<SavingsGoal>>
}
