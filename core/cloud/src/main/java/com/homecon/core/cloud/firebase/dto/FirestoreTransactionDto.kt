package com.homecon.core.cloud.firebase.dto

import com.homecon.core.model.SyncStatus
import com.homecon.core.model.Transaction
import com.homecon.core.model.TransactionType

// Default values required for future Firestore no-arg deserialization.
data class FirestoreTransactionDto(
    val id: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val type: String = TransactionType.EXPENSE.name,
    val category: String = "",
    val dateEpochMillis: Long = 0L,
    val notes: String = "",
    val updatedAtEpochMillis: Long = 0L,
    val isDeleted: Boolean = false,
)

fun FirestoreTransactionDto.toDomain(): Transaction = Transaction(
    id = id,
    title = title,
    amount = amount,
    type = TransactionType.valueOf(type),
    category = category,
    dateEpochMillis = dateEpochMillis,
    notes = notes,
    updatedAtEpochMillis = updatedAtEpochMillis,
    syncStatus = SyncStatus.SYNCED,
    isDeleted = isDeleted,
)

fun Transaction.toFirestoreDto(): FirestoreTransactionDto = FirestoreTransactionDto(
    id = id,
    title = title,
    amount = amount,
    type = type.name,
    category = category,
    dateEpochMillis = dateEpochMillis,
    notes = notes,
    updatedAtEpochMillis = updatedAtEpochMillis,
    isDeleted = isDeleted,
)
