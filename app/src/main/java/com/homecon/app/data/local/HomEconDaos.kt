package com.homecon.app.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.homecon.app.model.SyncStatus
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

    @Query(
        "UPDATE transactions SET is_deleted = 1, " +
            "updated_at_epoch_millis = :updatedAt, sync_status = :syncStatus WHERE id = :id",
    )
    suspend fun softDelete(id: String, updatedAt: Long, syncStatus: SyncStatus)

    @Query("UPDATE transactions SET sync_status = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: String, syncStatus: SyncStatus)
}

@Dao
interface SavingsGoalDao {
    @Query("SELECT * FROM savings_goals WHERE is_deleted = 0 ORDER BY name ASC")
    fun observeActive(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT COUNT(*) FROM savings_goals WHERE is_deleted = 0")
    suspend fun getActiveCount(): Int

    @Query("SELECT * FROM savings_goals WHERE id = :id")
    suspend fun getById(id: String): SavingsGoalEntity?

    @Query("SELECT * FROM savings_goals WHERE sync_status = :status")
    suspend fun getBySyncStatus(status: SyncStatus): List<SavingsGoalEntity>

    @Upsert
    suspend fun upsert(entity: SavingsGoalEntity)

    @Query(
        "UPDATE savings_goals SET current_amount = :newAmount, " +
                "updated_at_epoch_millis = :updatedAt, sync_status = :syncStatus WHERE id = :id",
    )
    suspend fun updateCurrentAmount(
        id: String,
        newAmount: Double,
        updatedAt: Long,
        syncStatus: SyncStatus,
    )

    @Query(
        "UPDATE savings_goals SET is_deleted = 1, " +
                "updated_at_epoch_millis = :updatedAt, sync_status = :syncStatus WHERE id = :id",
    )
    suspend fun softDelete(id: String, updatedAt: Long, syncStatus: SyncStatus)

    @Query("UPDATE savings_goals SET sync_status = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: String, syncStatus: SyncStatus)
}

@Dao
interface AccountTransferDao {
    @Query("SELECT * FROM account_transfers ORDER BY date_epoch_millis DESC")
    fun observeAll(): Flow<List<AccountTransferEntity>>

    @Upsert
    suspend fun upsert(entity: AccountTransferEntity)
}

@Dao
interface StockQuoteDao {
    @Query("SELECT * FROM stock_quotes ORDER BY symbol ASC")
    fun observeAll(): Flow<List<StockQuoteEntity>>

    @Upsert
    suspend fun upsertAll(entities: List<StockQuoteEntity>)
}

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

    @Query(
        "UPDATE portfolio_positions SET is_deleted = 1, " +
            "updated_at_epoch_millis = :updatedAt, sync_status = :syncStatus WHERE id = :id",
    )
    suspend fun softDelete(id: String, updatedAt: Long, syncStatus: SyncStatus)

    @Query("UPDATE portfolio_positions SET sync_status = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: String, syncStatus: SyncStatus)
}

@Dao
interface HouseholdTaskDao {
    @Query("SELECT * FROM household_tasks WHERE is_deleted = 0 ORDER BY due_epoch_millis ASC")
    fun observeActive(): Flow<List<HouseholdTaskEntity>>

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
