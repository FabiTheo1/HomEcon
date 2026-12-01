package com.homecon.core.database.datasource

import com.homecon.core.database.dao.HouseholdTaskDao
import com.homecon.core.database.entity.toDomain
import com.homecon.core.database.entity.toEntity
import com.homecon.core.model.HouseholdTask
import com.homecon.core.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CalendarLocalDataSource(
    private val householdTaskDao: HouseholdTaskDao,
) {
    fun observeTasks(): Flow<List<HouseholdTask>> =
        householdTaskDao.observeActive().map { list -> list.map { it.toDomain() } }

    fun observeTasksInRange(startMillis: Long, endMillis: Long): Flow<List<HouseholdTask>> =
        householdTaskDao.observeInRange(startMillis, endMillis)
            .map { list -> list.map { it.toDomain() } }

    suspend fun getPendingReminders(fromMillis: Long): List<HouseholdTask> =
        householdTaskDao.getPendingReminders(fromMillis).map { it.toDomain() }

    suspend fun getTaskById(id: String): HouseholdTask? =
        householdTaskDao.getById(id)?.toDomain()

    suspend fun getPendingSyncTasks(): List<HouseholdTask> =
        householdTaskDao.getBySyncStatus(SyncStatus.PENDING_SYNC).map { it.toDomain() }

    suspend fun upsertTask(task: HouseholdTask) {
        householdTaskDao.upsert(task.toEntity())
    }

    suspend fun upsertTasks(tasks: List<HouseholdTask>) {
        householdTaskDao.upsertAll(tasks.map { it.toEntity() })
    }

    suspend fun setTaskCompleted(
        id: String,
        completed: Boolean,
        updatedAtEpochMillis: Long,
        syncStatus: SyncStatus = SyncStatus.PENDING_SYNC,
    ) {
        householdTaskDao.updateCompleted(id, completed, updatedAtEpochMillis, syncStatus)
    }

    suspend fun softDeleteTask(
        id: String,
        updatedAtEpochMillis: Long,
        syncStatus: SyncStatus = SyncStatus.PENDING_SYNC,
    ) {
        householdTaskDao.softDelete(id, updatedAtEpochMillis, syncStatus)
    }

    suspend fun updateTaskSyncStatus(id: String, syncStatus: SyncStatus) {
        householdTaskDao.updateSyncStatus(id, syncStatus)
    }
}
