package com.homecon.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.homecon.core.database.entity.TransactionEntity
import com.homecon.core.model.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions WHERE is_deleted = 0 ORDER BY date_epoch_millis DESC")
    fun observeActive(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE sync_status = :status")
    suspend fun getBySyncStatus(status: SyncStatus): List<TransactionEntity>

    @Upsert
    suspend fun upsert(entity: TransactionEntity)

    @Upsert
    suspend fun upsertAll(entities: List<TransactionEntity>)

    @Query(
        "UPDATE transactions SET is_deleted = 1, " +
            "updated_at_epoch_millis = :updatedAt, sync_status = :syncStatus WHERE id = :id",
    )
    suspend fun softDelete(id: String, updatedAt: Long, syncStatus: SyncStatus)

    @Query("UPDATE transactions SET sync_status = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: String, syncStatus: SyncStatus)
}
