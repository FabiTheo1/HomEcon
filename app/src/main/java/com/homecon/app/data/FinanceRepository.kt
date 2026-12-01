package com.homecon.app.data

import com.homecon.app.data.local.FinanceLocalDataSource
import com.homecon.app.data.remote.CloudResult
import com.homecon.app.data.remote.FinanceRemoteDataSource
import com.homecon.app.model.SavingsGoal
import com.homecon.app.model.SyncStatus
import com.homecon.app.model.Transaction
import com.homecon.app.model.TransactionType
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class FinanceRepository(
    private val localDataSource: FinanceLocalDataSource,
    private val remoteDataSource: FinanceRemoteDataSource,
) {
    fun observeTransactions(): Flow<List<Transaction>> = localDataSource.observeTransactions()

    fun observeSavingsGoals(): Flow<List<SavingsGoal>> = localDataSource.observeSavingsGoals()

    suspend fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        notes: String = "",
    ) {
        val now = System.currentTimeMillis()
        val item = Transaction(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            amount = amount,
            type = type,
            category = category.trim(),
            dateEpochMillis = now,
            notes = notes.trim(),
            updatedAtEpochMillis = now,
            syncStatus = SyncStatus.PENDING_SYNC,
        )
        localDataSource.upsertTransaction(item)
        pushTransactionHook(item)
    }

    suspend fun deleteTransaction(id: String) {
        localDataSource.softDeleteTransaction(id, System.currentTimeMillis(), SyncStatus.PENDING_SYNC)
        val deleted = localDataSource.getTransactionById(id) ?: return
        pushTransactionHook(deleted)
    }

    suspend fun addSavingsGoal(
        name: String,
        targetAmount: Double,
        currentAmount: Double = 0.0,
    ) {
        val now = System.currentTimeMillis()
        val goal = SavingsGoal(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            targetAmount = targetAmount,
            currentAmount = currentAmount,
            updatedAtEpochMillis = now,
            syncStatus = SyncStatus.PENDING_SYNC,
        )
        localDataSource.upsertSavingsGoal(goal)
        pushGoalHook(goal)
    }

    suspend fun contributeToGoal(goalId: String, deltaAmount: Double) {
        val existing = localDataSource.getSavingsGoalById(goalId) ?: return
        val updated = existing.copy(
            currentAmount = (existing.currentAmount + deltaAmount).coerceAtLeast(0.0),
            updatedAtEpochMillis = System.currentTimeMillis(),
            syncStatus = SyncStatus.PENDING_SYNC,
        )
        localDataSource.upsertSavingsGoal(updated)
        pushGoalHook(updated)
    }

    private suspend fun pushTransactionHook(item: Transaction) {
        val result = remoteDataSource.pushTransactions(listOf(item))
        if (result is CloudResult.Success && item.id in result.data) {
            localDataSource.updateTransactionSyncStatus(item.id, SyncStatus.SYNCED)
        } else if (result is CloudResult.Error && result.isConflict) {
            localDataSource.updateTransactionSyncStatus(item.id, SyncStatus.CONFLICT)
        }
    }

    private suspend fun pushGoalHook(goal: SavingsGoal) {
        val result = remoteDataSource.pushSavingsGoals(listOf(goal))
        if (result is CloudResult.Success && goal.id in result.data) {
            localDataSource.updateSavingsGoalSyncStatus(goal.id, SyncStatus.SYNCED)
        } else if (result is CloudResult.Error && result.isConflict) {
            localDataSource.updateSavingsGoalSyncStatus(goal.id, SyncStatus.CONFLICT)
        }
    }
}
