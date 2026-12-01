package com.homecon.app.model

enum class SyncStatus {
    LOCAL_ONLY,
    PENDING_SYNC,
    SYNCED,
    CONFLICT,
}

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

data class SavingsGoal(
    val id: String,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val targetDateEpochMillis: Long? = null,
    val updatedAtEpochMillis: Long,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val isDeleted: Boolean = false,
)

data class StockQuote(
    val symbol: String,
    val companyName: String,
    val currentPrice: Double,
    val changeAmount: Double,
    val changePercent: Double,
    val lastUpdatedEpochMillis: Long,
)

data class PortfolioPosition(
    val id: String,
    val symbol: String,
    val companyName: String,
    val shares: Double,
    val averageBuyPrice: Double,
    val updatedAtEpochMillis: Long,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val isDeleted: Boolean = false,
)

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH,
}

data class HouseholdTask(
    val id: String,
    val title: String,
    val description: String = "",
    val dueEpochMillis: Long,
    val reminderEpochMillis: Long? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isCompleted: Boolean = false,
    val updatedAtEpochMillis: Long,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val isDeleted: Boolean = false,
)
