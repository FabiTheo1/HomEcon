package com.homecon.core.model

enum class TransactionType {
    INCOME,
    EXPENSE,
}

data class Transaction(
    val id: String,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val dateEpochMillis: Long,
    val notes: String = "",
    val updatedAtEpochMillis: Long,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val isDeleted: Boolean = false,
)
