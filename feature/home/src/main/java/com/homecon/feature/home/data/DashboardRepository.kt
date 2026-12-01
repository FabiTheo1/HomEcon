package com.homecon.feature.home.data

import com.homecon.core.database.datasource.CalendarLocalDataSource
import com.homecon.core.database.datasource.FinanceLocalDataSource
import com.homecon.core.database.datasource.SisLocalDataSource
import com.homecon.core.model.HouseholdTask
import com.homecon.core.model.SyncStatus
import com.homecon.core.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlin.math.roundToInt

data class DashboardSnapshot(
    val totalIncome: Double,
    val totalExpenses: Double,
    val netBalance: Double,
    val savingsProgressPercent: Int,
    val portfolioCostBasis: Double,
    val pendingTasksCount: Int,
    val upcomingTasks: List<HouseholdTask>,
    val syncStatus: SyncStatus,
)

class DashboardRepository(
    private val financeLocal: FinanceLocalDataSource,
    private val sisLocal: SisLocalDataSource,
    private val calendarLocal: CalendarLocalDataSource,
) {
    fun observeDashboard(): Flow<DashboardSnapshot> = combine(
        financeLocal.observeTransactions(),
        financeLocal.observeSavingsGoals(),
        sisLocal.observePortfolioPositions(),
        calendarLocal.observeTasks(),
    ) { transactions, goals, positions, tasks ->
        val income = transactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val expenses = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }

        val targetTotal = goals.sumOf { it.targetAmount }
        val currentTotal = goals.sumOf { it.currentAmount }
        val savingsPercent = if (targetTotal > 0.0) {
            ((currentTotal / targetTotal) * 100.0).roundToInt().coerceIn(0, 100)
        } else {
            0
        }

        val costBasis = positions.sumOf { it.shares * it.averageBuyPrice }
        val pendingTasks = tasks.filter { !it.isCompleted }

        val statuses = transactions.map { it.syncStatus } +
            goals.map { it.syncStatus } +
            positions.map { it.syncStatus } +
            tasks.map { it.syncStatus }

        DashboardSnapshot(
            totalIncome = income,
            totalExpenses = expenses,
            netBalance = income - expenses,
            savingsProgressPercent = savingsPercent,
            portfolioCostBasis = costBasis,
            pendingTasksCount = pendingTasks.size,
            upcomingTasks = pendingTasks.take(MAX_UPCOMING_TASKS),
            syncStatus = aggregateSyncStatus(statuses),
        )
    }

    private fun aggregateSyncStatus(statuses: List<SyncStatus>): SyncStatus = when {
        statuses.any { it == SyncStatus.CONFLICT } -> SyncStatus.CONFLICT
        statuses.any { it == SyncStatus.PENDING_SYNC } -> SyncStatus.PENDING_SYNC
        statuses.isNotEmpty() && statuses.all { it == SyncStatus.SYNCED } -> SyncStatus.SYNCED
        else -> SyncStatus.LOCAL_ONLY
    }

    private companion object {
        const val MAX_UPCOMING_TASKS = 4
    }
}
