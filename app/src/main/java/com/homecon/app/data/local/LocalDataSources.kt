package com.homecon.app.data.local

import com.homecon.app.model.HouseholdTask
import com.homecon.app.model.PortfolioPosition
import com.homecon.app.model.SavingsGoal
import com.homecon.app.model.StockQuote
import com.homecon.app.model.SyncStatus
import com.homecon.app.model.Transaction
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

    suspend fun upsertTransaction(item: Transaction) = transactionDao.upsert(item.toEntity())

    suspend fun softDeleteTransaction(id: String, updatedAt: Long, status: SyncStatus) =
        transactionDao.softDelete(id, updatedAt, status)

    suspend fun updateTransactionSyncStatus(id: String, status: SyncStatus) =
        transactionDao.updateSyncStatus(id, status)

    fun observeSavingsGoals(): Flow<List<SavingsGoal>> =
        savingsGoalDao.observeActive().map { list -> list.map { it.toDomain() } }

    suspend fun getSavingsGoalById(id: String): SavingsGoal? =
        savingsGoalDao.getById(id)?.toDomain()

    suspend fun getPendingSyncSavingsGoals(): List<SavingsGoal> =
        savingsGoalDao.getBySyncStatus(SyncStatus.PENDING_SYNC).map { it.toDomain() }

    suspend fun upsertSavingsGoal(goal: SavingsGoal) = savingsGoalDao.upsert(goal.toEntity())

    suspend fun updateSavingsGoalSyncStatus(id: String, status: SyncStatus) =
        savingsGoalDao.updateSyncStatus(id, status)
}

class SisLocalDataSource(
    private val stockQuoteDao: StockQuoteDao,
    private val portfolioPositionDao: PortfolioPositionDao,
) {
    fun observeStockQuotes(): Flow<List<StockQuote>> =
        stockQuoteDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun upsertStockQuotes(quotes: List<StockQuote>) =
        stockQuoteDao.upsertAll(quotes.map { it.toEntity() })

    fun observePortfolioPositions(): Flow<List<PortfolioPosition>> =
        portfolioPositionDao.observeActive().map { list -> list.map { it.toDomain() } }

    suspend fun getPortfolioPositionById(id: String): PortfolioPosition? =
        portfolioPositionDao.getById(id)?.toDomain()

    suspend fun getPendingSyncPositions(): List<PortfolioPosition> =
        portfolioPositionDao.getBySyncStatus(SyncStatus.PENDING_SYNC).map { it.toDomain() }

    suspend fun upsertPortfolioPosition(position: PortfolioPosition) =
        portfolioPositionDao.upsert(position.toEntity())

    suspend fun softDeletePortfolioPosition(id: String, updatedAt: Long, status: SyncStatus) =
        portfolioPositionDao.softDelete(id, updatedAt, status)

    suspend fun updatePositionSyncStatus(id: String, status: SyncStatus) =
        portfolioPositionDao.updateSyncStatus(id, status)
}

class CalendarLocalDataSource(
    private val householdTaskDao: HouseholdTaskDao,
) {
    fun observeTasks(): Flow<List<HouseholdTask>> =
        householdTaskDao.observeActive().map { list -> list.map { it.toDomain() } }

    suspend fun getPendingReminders(fromMillis: Long): List<HouseholdTask> =
        householdTaskDao.getPendingReminders(fromMillis).map { it.toDomain() }

    suspend fun getTaskById(id: String): HouseholdTask? =
        householdTaskDao.getById(id)?.toDomain()

    suspend fun getPendingSyncTasks(): List<HouseholdTask> =
        householdTaskDao.getBySyncStatus(SyncStatus.PENDING_SYNC).map { it.toDomain() }

    suspend fun upsertTask(task: HouseholdTask) = householdTaskDao.upsert(task.toEntity())

    suspend fun setTaskCompleted(id: String, completed: Boolean, updatedAt: Long, status: SyncStatus) =
        householdTaskDao.updateCompleted(id, completed, updatedAt, status)

    suspend fun softDeleteTask(id: String, updatedAt: Long, status: SyncStatus) =
        householdTaskDao.softDelete(id, updatedAt, status)

    suspend fun updateTaskSyncStatus(id: String, status: SyncStatus) =
        householdTaskDao.updateSyncStatus(id, status)
}
