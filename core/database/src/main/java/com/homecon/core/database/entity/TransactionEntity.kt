package com.homecon.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.homecon.core.model.SyncStatus
import com.homecon.core.model.Transaction
import com.homecon.core.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    @ColumnInfo(name = "date_epoch_millis")
    val dateEpochMillis: Long,
    val notes: String,
    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long,
    @ColumnInfo(name = "sync_status")
    val syncStatus: SyncStatus,
    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean,
)

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    title = title,
    amount = amount,
    type = type,
    category = category,
    dateEpochMillis = dateEpochMillis,
    notes = notes,
    updatedAtEpochMillis = updatedAtEpochMillis,
    syncStatus = syncStatus,
    isDeleted = isDeleted,
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    title = title,
    amount = amount,
    type = type,
    category = category,
    dateEpochMillis = dateEpochMillis,
    notes = notes,
    updatedAtEpochMillis = updatedAtEpochMillis,
    syncStatus = syncStatus,
    isDeleted = isDeleted,
)
