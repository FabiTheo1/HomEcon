package com.homecon.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.homecon.core.model.HouseholdTask
import com.homecon.core.model.SyncStatus
import com.homecon.core.model.TaskPriority

@Entity(tableName = "household_tasks")
data class HouseholdTaskEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    @ColumnInfo(name = "due_epoch_millis")
    val dueEpochMillis: Long,
    @ColumnInfo(name = "reminder_epoch_millis")
    val reminderEpochMillis: Long?,
    val priority: TaskPriority,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean,
    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long,
    @ColumnInfo(name = "sync_status")
    val syncStatus: SyncStatus,
    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean,
)

fun HouseholdTaskEntity.toDomain(): HouseholdTask = HouseholdTask(
    id = id,
    title = title,
    description = description,
    dueEpochMillis = dueEpochMillis,
    reminderEpochMillis = reminderEpochMillis,
    priority = priority,
    isCompleted = isCompleted,
    updatedAtEpochMillis = updatedAtEpochMillis,
    syncStatus = syncStatus,
    isDeleted = isDeleted,
)

fun HouseholdTask.toEntity(): HouseholdTaskEntity = HouseholdTaskEntity(
    id = id,
    title = title,
    description = description,
    dueEpochMillis = dueEpochMillis,
    reminderEpochMillis = reminderEpochMillis,
    priority = priority,
    isCompleted = isCompleted,
    updatedAtEpochMillis = updatedAtEpochMillis,
    syncStatus = syncStatus,
    isDeleted = isDeleted,
)
