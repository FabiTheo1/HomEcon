package com.homecon.core.database.datasource

import com.homecon.core.database.dao.SavingsGoalDao
import com.homecon.core.database.dao.TransactionDao
import com.homecon.core.database.entity.toDomain
import com.homecon.core.database.entity.toEntity
import com.homecon.core.model.SavingsGoal
import com.homecon.core.model.SyncStatus
import com.homecon.core.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FinanceLocalDataSource(
    private val transactionDao: TransactionDao,
    private val savingsGoalDao: SavingsGoalDao,
) {
    fun observeTransactions(): Flow<List<Transaction>> =
        transactionDao.observeActive().map { list -> list.map { it.toDomain() } }

    suspend fun getTransactionById(id: String): Transaction? =
        transactionDao.getById(id)?.toDomain()

    suspend fun getPendingSyncTransactions(): List<Transaction> =
        transactionDao.getBySyncStatus(SyncStatus.PENDING_SYNC).map { it.toDomain() }

    suspend fun upsertTransaction(transaction: Transaction) {
        transactionDao.upsert(transaction.toEntity())
    }

    suspend fun upsertTransactions(transactions: List<Transaction>) {
        transactionDao.upsertAll(transactions.map { it.toEntity() })
    }

    suspend fun softDeleteTransaction(
        id: String,
        updatedAtEpochMillis: Long,
        syncStatus: SyncStatus = SyncStatus.PENDING_SYNC,
    ) {
        transactionDao.softDelete(id, updatedAtEpochMillis, syncStatus)
    }

    suspend fun updateTransactionSyncStatus(id: String, syncStatus: SyncStatus) {
        transactionDao.updateSyncStatus(id, syncStatus)
    }

    fun observeSavingsGoals(): Flow<List<SavingsGoal>> =
        savingsGoalDao.observeActive().map { list -> list.map { it.toDomain() } }

    suspend fun getSavingsGoalById(id: String): SavingsGoal? =
        savingsGoalDao.getById(id)?.toDomain()

    suspend fun getPendingSyncSavingsGoals(): List<SavingsGoal> =
        savingsGoalDao.getBySyncStatus(SyncStatus.PENDING_SYNC).map { it.toDomain() }

    suspend fun upsertSavingsGoal(goal: SavingsGoal) {
        savingsGoalDao.upsert(goal.toEntity())
    }

    suspend fun upsertSavingsGoals(goals: List<SavingsGoal>) {
        savingsGoalDao.upsertAll(goals.map { it.toEntity() })
    }

    suspend fun softDeleteSavingsGoal(
        id: String,
        updatedAtEpochMillis: Long,
        syncStatus: SyncStatus = SyncStatus.PENDING_SYNC,
    ) {
        savingsGoalDao.softDelete(id, updatedAtEpochMillis, syncStatus)
    }

    suspend fun updateSavingsGoalSyncStatus(id: String, syncStatus: SyncStatus) {
        savingsGoalDao.updateSyncStatus(id, syncStatus)
    }
}
