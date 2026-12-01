package com.homecon.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.homecon.core.database.entity.HouseholdTaskEntity
import com.homecon.core.model.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface HouseholdTaskDao {

    @Query("SELECT * FROM household_tasks WHERE is_deleted = 0 ORDER BY due_epoch_millis ASC")
    fun observeActive(): Flow<List<HouseholdTaskEntity>>

    @Query(
        "SELECT * FROM household_tasks WHERE is_deleted = 0 " +
            "AND due_epoch_millis BETWEEN :startMillis AND :endMillis ORDER BY due_epoch_millis ASC",
    )
    fun observeInRange(startMillis: Long, endMillis: Long): Flow<List<HouseholdTaskEntity>>

    @Query(
        "SELECT * FROM household_tasks WHERE is_deleted = 0 AND is_completed = 0 " +
            "AND reminder_epoch_millis IS NOT NULL AND reminder_epoch_millis >= :fromMillis " +
            "ORDER BY reminder_epoch_millis ASC",
    )
    suspend fun getPendingReminders(fromMillis: Long): List<HouseholdTaskEntity>

    @Query("SELECT * FROM household_tasks WHERE id = :id")
    suspend fun getById(id: String): HouseholdTaskEntity?

    @Query("SELECT * FROM household_tasks WHERE sync_status = :status")
    suspend fun getBySyncStatus(status: SyncStatus): List<HouseholdTaskEntity>

    @Upsert
    suspend fun upsert(entity: HouseholdTaskEntity)

    @Upsert
    suspend fun upsertAll(entities: List<HouseholdTaskEntity>)

    @Query(
        "UPDATE household_tasks SET is_completed = :completed, " +
            "updated_at_epoch_millis = :updatedAt, sync_status = :syncStatus WHERE id = :id",
    )
    suspend fun updateCompleted(
        id: String,
        completed: Boolean,
        updatedAt: Long,
        syncStatus: SyncStatus,
    )

    @Query(
        "UPDATE household_tasks SET is_deleted = 1, " +
            "updated_at_epoch_millis = :updatedAt, sync_status = :syncStatus WHERE id = :id",
    )
    suspend fun softDelete(id: String, updatedAt: Long, syncStatus: SyncStatus)

    @Query("UPDATE household_tasks SET sync_status = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: String, syncStatus: SyncStatus)
}
