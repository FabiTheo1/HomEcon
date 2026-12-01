package com.homecon.app.data.remote

import com.homecon.app.data.local.CalendarLocalDataSource
import com.homecon.app.data.local.FinanceLocalDataSource
import com.homecon.app.data.local.SisLocalDataSource
import com.homecon.app.model.HouseholdTask
import com.homecon.app.model.PortfolioPosition
import com.homecon.app.model.SavingsGoal
import com.homecon.app.model.SyncStatus
import com.homecon.app.model.Transaction

sealed interface CloudResult<out T> {
    data class Success<T>(val data: T) : CloudResult<T>
    data class Error(val message: String, val isConflict: Boolean = false) : CloudResult<Nothing>
}

interface FinanceRemoteDataSource {
    suspend fun pushTransactions(items: List<Transaction>): CloudResult<List<String>>
    suspend fun pullTransactions(sinceEpochMillis: Long): CloudResult<List<Transaction>>
    suspend fun pushSavingsGoals(items: List<SavingsGoal>): CloudResult<List<String>>
    suspend fun pullSavingsGoals(sinceEpochMillis: Long): CloudResult<List<SavingsGoal>>
}

interface SisRemoteDataSource {
    suspend fun pushPortfolioPositions(items: List<PortfolioPosition>): CloudResult<List<String>>
    suspend fun pullPortfolioPositions(sinceEpochMillis: Long): CloudResult<List<PortfolioPosition>>
}

interface CalendarRemoteDataSource {
    suspend fun pushTasks(items: List<HouseholdTask>): CloudResult<List<String>>
    suspend fun pullTasks(sinceEpochMillis: Long): CloudResult<List<HouseholdTask>>
}

// Default offline-safe remote adapter; keeps items pending until cloud is enabled.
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

data class SyncSummary(
    val syncedCount: Int,
    val conflictCount: Int,
    val failedCount: Int,
    val completedAtEpochMillis: Long,
)

class CloudSyncManager(
    private val financeLocal: FinanceLocalDataSource,
    private val sisLocal: SisLocalDataSource,
    private val calendarLocal: CalendarLocalDataSource,
    private val financeRemote: FinanceRemoteDataSource,
    private val sisRemote: SisRemoteDataSource,
    private val calendarRemote: CalendarRemoteDataSource,
) {
    suspend fun syncPending(): SyncSummary {
        val results = listOf(
            syncBatch(
                loadPending = financeLocal::getPendingSyncTransactions,
                idOf = { it.id },
                push = financeRemote::pushTransactions,
                markStatus = financeLocal::updateTransactionSyncStatus,
            ),
            syncBatch(
                loadPending = financeLocal::getPendingSyncSavingsGoals,
                idOf = { it.id },
                push = financeRemote::pushSavingsGoals,
                markStatus = financeLocal::updateSavingsGoalSyncStatus,
            ),
            syncBatch(
                loadPending = sisLocal::getPendingSyncPositions,
                idOf = { it.id },
                push = sisRemote::pushPortfolioPositions,
                markStatus = sisLocal::updatePositionSyncStatus,
            ),
            syncBatch(
                loadPending = calendarLocal::getPendingSyncTasks,
                idOf = { it.id },
                push = calendarRemote::pushTasks,
                markStatus = calendarLocal::updateTaskSyncStatus,
            ),
        )

        return SyncSummary(
            syncedCount = results.sumOf { it.first },
            conflictCount = results.sumOf { it.second },
            failedCount = results.sumOf { it.third },
            completedAtEpochMillis = System.currentTimeMillis(),
        )
    }

    private suspend fun <T> syncBatch(
        loadPending: suspend () -> List<T>,
        idOf: (T) -> String,
        push: suspend (List<T>) -> CloudResult<List<String>>,
        markStatus: suspend (String, SyncStatus) -> Unit,
    ): Triple<Int, Int, Int> {
        val pending = loadPending()
        if (pending.isEmpty()) return Triple(0, 0, 0)

        return when (val result = push(pending)) {
            is CloudResult.Success -> {
                result.data.forEach { id -> markStatus(id, SyncStatus.SYNCED) }
                Triple(result.data.size, 0, 0)
            }
            is CloudResult.Error -> {
                if (result.isConflict) {
                    pending.forEach { item -> markStatus(idOf(item), SyncStatus.CONFLICT) }
                    Triple(0, pending.size, 0)
                } else {
                    Triple(0, 0, pending.size)
                }
            }
        }
    }
}
