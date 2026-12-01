package com.homecon.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.homecon.core.database.entity.SavingsGoalEntity
import com.homecon.core.model.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsGoalDao {

    @Query("SELECT * FROM savings_goals WHERE is_deleted = 0 ORDER BY name ASC")
    fun observeActive(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals WHERE id = :id")
    suspend fun getById(id: String): SavingsGoalEntity?

    @Query("SELECT * FROM savings_goals WHERE sync_status = :status")
    suspend fun getBySyncStatus(status: SyncStatus): List<SavingsGoalEntity>

    @Upsert
    suspend fun upsert(entity: SavingsGoalEntity)

    @Upsert
    suspend fun upsertAll(entities: List<SavingsGoalEntity>)

    @Query(
        "UPDATE savings_goals SET is_deleted = 1, " +
            "updated_at_epoch_millis = :updatedAt, sync_status = :syncStatus WHERE id = :id",
    )
    suspend fun softDelete(id: String, updatedAt: Long, syncStatus: SyncStatus)

    @Query("UPDATE savings_goals SET sync_status = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: String, syncStatus: SyncStatus)
}
