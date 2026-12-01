package com.homecon.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.homecon.core.database.entity.PortfolioPositionEntity
import com.homecon.core.model.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface PortfolioPositionDao {

    @Query("SELECT * FROM portfolio_positions WHERE is_deleted = 0 ORDER BY symbol ASC")
    fun observeActive(): Flow<List<PortfolioPositionEntity>>

    @Query("SELECT * FROM portfolio_positions WHERE id = :id")
    suspend fun getById(id: String): PortfolioPositionEntity?

    @Query("SELECT * FROM portfolio_positions WHERE sync_status = :status")
    suspend fun getBySyncStatus(status: SyncStatus): List<PortfolioPositionEntity>

    @Upsert
    suspend fun upsert(entity: PortfolioPositionEntity)

    @Upsert
    suspend fun upsertAll(entities: List<PortfolioPositionEntity>)

    @Query(
        "UPDATE portfolio_positions SET is_deleted = 1, " +
            "updated_at_epoch_millis = :updatedAt, sync_status = :syncStatus WHERE id = :id",
    )
    suspend fun softDelete(id: String, updatedAt: Long, syncStatus: SyncStatus)

    @Query("UPDATE portfolio_positions SET sync_status = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: String, syncStatus: SyncStatus)
}
