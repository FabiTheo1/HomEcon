package com.homecon.app.data

import com.homecon.app.data.local.AccountTransferDao
import com.homecon.app.data.local.AccountTransferEntity
import com.homecon.app.data.local.FinanceLocalDataSource
import com.homecon.app.data.local.SavingsGoalDao
import com.homecon.app.data.remote.CloudResult
import com.homecon.app.data.remote.FinanceRemoteDataSource
import com.homecon.app.model.SavingsGoal
import com.homecon.app.model.SyncStatus
import com.homecon.app.model.Transaction
import com.homecon.app.model.TransactionType
import com.homecon.app.ui.AccountTransferRecord
import com.homecon.app.ui.SavingsAccountItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class SavingsOverview(
    val availableCapital: Double,
    val savingsAccounts: List<SavingsAccountItem>,
    val transferHistory: List<AccountTransferRecord>,
)

class FinanceRepository(
    private val localDataSource: FinanceLocalDataSource,
    private val remoteDataSource: FinanceRemoteDataSource,
    private val savingsGoalDao: SavingsGoalDao? = null,
    private val accountTransferDao: AccountTransferDao? = null,
) {
    // Serializa operaciones de saldo para evitar saldos inconsistentes.
    private val transferMutex = Mutex()
    private val localTransfers = kotlinx.coroutines.flow.MutableStateFlow<List<AccountTransferRecord>>(emptyList())

    fun observeTransactions(): Flow<List<Transaction>> = localDataSource.observeTransactions()

    fun observeSavingsGoals(): Flow<List<SavingsGoal>> = localDataSource.observeSavingsGoals()

    fun observeSavingsOverview(): Flow<SavingsOverview> {
        val transferFlow: Flow<List<AccountTransferRecord>> =
            accountTransferDao?.observeAll()?.let { daoFlow ->
                kotlinx.coroutines.flow.flow {
                    daoFlow.collect { entities ->
                        emit(
                            entities.map { entity ->
                                AccountTransferRecord(
                                    id = entity.id,
                                    sourceLabel = entity.sourceLabel,
                                    targetLabel = entity.targetLabel,
                                    amount = entity.amount,
                                    dateLabel = formatDate(entity.dateEpochMillis),
                                    isExternalIncome = entity.isExternalIncome,
                                )
                            },
                        )
                    }
                }
            } ?: localTransfers

        return combine(
            localDataSource.observeTransactions(),
            localDataSource.observeSavingsGoals(),
            transferFlow,
        ) { transactions, goals, transfers ->
            val available = calculateAvailableCapital(transactions, goals)
            val accounts = goals.take(MAX_SAVINGS_ACCOUNTS).map { goal ->
                SavingsAccountItem(
                    id = goal.id,
                    title = goal.name,
                    targetAmount = goal.targetAmount,
                    currentAmount = goal.currentAmount,
                )
            }
            val externalIncomes = transactions
                .filter { it.type == TransactionType.INCOME }
                .map { tx ->
                    AccountTransferRecord(
                        id = "inc_${tx.id}",
                        sourceLabel = tx.category.ifBlank { "Ingreso" },
                        targetLabel = "Cuenta principal",
                        amount = tx.amount,
                        dateLabel = formatDate(tx.dateEpochMillis),
                        isExternalIncome = true,
                    )
                }

            SavingsOverview(
                availableCapital = available,
                savingsAccounts = accounts,
                transferHistory = (transfers + externalIncomes).sortedByDescending { it.id },
            )
        }
    }

    suspend fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        notes: String = "",
    ) {
        val now = System.currentTimeMillis()
        val tx = Transaction(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            amount = amount,
            type = type,
            category = category.trim().ifBlank { "General" },
            dateEpochMillis = now,
            notes = notes.trim(),
            updatedAtEpochMillis = now,
            syncStatus = SyncStatus.PENDING_SYNC,
        )
        localDataSource.upsertTransaction(tx)
        pushTransactionHook(tx)
    }

    suspend fun deleteTransaction(id: String) {
        localDataSource.softDeleteTransaction(id, System.currentTimeMillis(), SyncStatus.PENDING_SYNC)
        val deleted = localDataSource.getTransactionById(id) ?: return
        pushTransactionHook(deleted)
    }

    suspend fun updateTransaction(
        id: String,
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        notes: String,
    ) {
        val existing = localDataSource.getTransactionById(id) ?: return
        val updated = existing.copy(
            title = title.trim(),
            amount = amount,
            type = type,
            category = category.trim().ifBlank { "General" },
            notes = notes.trim(),
            updatedAtEpochMillis = System.currentTimeMillis(),
            syncStatus = SyncStatus.PENDING_SYNC,
        )
        localDataSource.upsertTransaction(updated)
        pushTransactionHook(updated)
    }

    suspend fun createSavingsAccountWithInitialDeposit(
        title: String,
        targetAmount: Double,
        initialDeposit: Double,
    ) = transferMutex.withLock {
        val goals = localDataSource.observeSavingsGoals().first()
        val activeCount = savingsGoalDao?.getActiveCount() ?: goals.size
        require(activeCount < MAX_SAVINGS_ACCOUNTS) { "Máximo de 10 cuentas de ahorro alcanzado" }

        val txs = localDataSource.observeTransactions().first()
        val available = calculateAvailableCapital(txs, goals)
        require(initialDeposit in 0.0..available) { "Capital insuficiente en cuenta principal" }

        val now = System.currentTimeMillis()
        val goal = SavingsGoal(
            id = UUID.randomUUID().toString(),
            name = title.trim(),
            targetAmount = targetAmount,
            currentAmount = initialDeposit,
            updatedAtEpochMillis = now,
            syncStatus = SyncStatus.PENDING_SYNC,
        )
        localDataSource.upsertSavingsGoal(goal)

        if (initialDeposit > 0.0) {
            recordTransfer("Cuenta principal", goal.name, initialDeposit, now, isExternalIncome = false)
        }
        pushGoalHook(goal)
    }

    suspend fun transferFromMainToSavings(goalId: String, amount: Double) = transferMutex.withLock {
        val goals = localDataSource.observeSavingsGoals().first()
        val txs = localDataSource.observeTransactions().first()
        val available = calculateAvailableCapital(txs, goals)
        require(amount > 0.0 && amount <= available) { "Capital insuficiente en cuenta principal" }

        val goal = localDataSource.getSavingsGoalById(goalId)
            ?: throw IllegalArgumentException("Meta no encontrada: $goalId")

        val now = System.currentTimeMillis()
        val updatedGoal = goal.copy(
            currentAmount = goal.currentAmount + amount,
            updatedAtEpochMillis = now,
            syncStatus = SyncStatus.PENDING_SYNC,
        )
        if (savingsGoalDao != null) {
            savingsGoalDao.updateCurrentAmount(
                id = updatedGoal.id,
                newAmount = updatedGoal.currentAmount,
                updatedAt = now,
                syncStatus = SyncStatus.PENDING_SYNC,
            )
        } else {
            localDataSource.upsertSavingsGoal(updatedGoal)
        }

        recordTransfer("Cuenta principal", updatedGoal.name, amount, now, isExternalIncome = false)
        pushGoalHook(updatedGoal)
    }

    suspend fun contributeToGoal(goalId: String, deltaAmount: Double) {
        transferFromMainToSavings(goalId, deltaAmount)
    }

    private fun calculateAvailableCapital(
        transactions: List<Transaction>,
        goals: List<SavingsGoal>,
    ): Double {
        val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val allocatedToGoals = goals.sumOf { it.currentAmount }
        // Descuenta gastos y fondos ya asignados a metas de ahorro.
        return (income - expenses - allocatedToGoals).coerceAtLeast(0.0)
    }

    private suspend fun recordTransfer(
        source: String,
        target: String,
        amount: Double,
        timestampMillis: Long,
        isExternalIncome: Boolean,
    ) {
        val id = UUID.randomUUID().toString()
        if (accountTransferDao != null) {
            accountTransferDao.upsert(
                AccountTransferEntity(
                    id = id,
                    sourceLabel = source,
                    targetLabel = target,
                    amount = amount,
                    dateEpochMillis = timestampMillis,
                    isExternalIncome = isExternalIncome,
                    syncStatus = SyncStatus.PENDING_SYNC,
                ),
            )
        } else {
            val newRecord = AccountTransferRecord(
                id = id,
                sourceLabel = source,
                targetLabel = target,
                amount = amount,
                dateLabel = formatDate(timestampMillis),
                isExternalIncome = isExternalIncome,
            )
            localTransfers.value = listOf(newRecord) + localTransfers.value
        }
    }

    private fun formatDate(epochMillis: Long): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(epochMillis))

    private suspend fun pushTransactionHook(tx: Transaction) {
        val result = remoteDataSource.pushTransactions(listOf(tx))
        if (result is CloudResult.Success && tx.id in result.data) {
            localDataSource.updateTransactionSyncStatus(tx.id, SyncStatus.SYNCED)
        } else if (result is CloudResult.Error && result.isConflict) {
            localDataSource.updateTransactionSyncStatus(tx.id, SyncStatus.CONFLICT)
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

    private companion object {
        const val MAX_SAVINGS_ACCOUNTS = 10
    }
}