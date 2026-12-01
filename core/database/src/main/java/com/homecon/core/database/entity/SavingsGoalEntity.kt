package com.homecon.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.homecon.core.model.SavingsGoal
import com.homecon.core.model.SyncStatus

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    @ColumnInfo(name = "target_amount")
    val targetAmount: Double,
    @ColumnInfo(name = "current_amount")
    val currentAmount: Double,
    @ColumnInfo(name = "target_date_epoch_millis")
    val targetDateEpochMillis: Long?,
    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long,
    @ColumnInfo(name = "sync_status")
    val syncStatus: SyncStatus,
    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean,
)

fun SavingsGoalEntity.toDomain(): SavingsGoal = SavingsGoal(
    id = id,
    name = name,
    targetAmount = targetAmount,
    currentAmount = currentAmount,
    targetDateEpochMillis = targetDateEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
    syncStatus = syncStatus,
    isDeleted = isDeleted,
)

fun SavingsGoal.toEntity(): SavingsGoalEntity = SavingsGoalEntity(
    id = id,
    name = name,
    targetAmount = targetAmount,
    currentAmount = currentAmount,
    targetDateEpochMillis = targetDateEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
    syncStatus = syncStatus,
    isDeleted = isDeleted,
)
