package com.homecon.core.cloud

import com.homecon.core.cloud.contract.CalendarRemoteDataSource
import com.homecon.core.cloud.contract.CloudResult
import com.homecon.core.cloud.contract.FinanceRemoteDataSource
import com.homecon.core.cloud.contract.SisRemoteDataSource
import com.homecon.core.database.datasource.CalendarLocalDataSource
import com.homecon.core.database.datasource.FinanceLocalDataSource
import com.homecon.core.database.datasource.SisLocalDataSource
import com.homecon.core.model.SyncStatus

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
        var synced = 0
        var conflicts = 0
        var failed = 0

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

        results.forEach { (s, c, f) ->
            synced += s
            conflicts += c
            failed += f
        }

        return SyncSummary(
            syncedCount = synced,
            conflictCount = conflicts,
            failedCount = failed,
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
