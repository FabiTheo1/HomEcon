package com.homecon.app.data.remote

import com.homecon.app.model.HouseholdTask
import com.homecon.app.model.PortfolioPosition
import com.homecon.app.model.SavingsGoal
import com.homecon.app.model.SyncStatus
import com.homecon.app.model.TaskPriority
import com.homecon.app.model.Transaction
import com.homecon.app.model.TransactionType

object FirestoreCollections {
    const val USERS = "users"
    const val TRANSACTIONS = "transactions"
    const val SAVINGS_GOALS = "savings_goals"
    const val PORTFOLIO_POSITIONS = "portfolio_positions"
    const val HOUSEHOLD_TASKS = "household_tasks"
}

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

data class FirestoreSavingsGoalDto(
    val id: String = "",
    val name: String = "",
    val targetAmount: Double = 0.0,
    val currentAmount: Double = 0.0,
    val targetDateEpochMillis: Long? = null,
    val updatedAtEpochMillis: Long = 0L,
    val isDeleted: Boolean = false,
)

data class FirestorePortfolioPositionDto(
    val id: String = "",
    val symbol: String = "",
    val companyName: String = "",
    val shares: Double = 0.0,
    val averageBuyPrice: Double = 0.0,
    val updatedAtEpochMillis: Long = 0L,
    val isDeleted: Boolean = false,
)

data class FirestoreTaskDto(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val dueEpochMillis: Long = 0L,
    val reminderEpochMillis: Long? = null,
    val priority: String = TaskPriority.MEDIUM.name,
    val isCompleted: Boolean = false,
    val updatedAtEpochMillis: Long = 0L,
    val isDeleted: Boolean = false,
)

fun FirestoreTransactionDto.toDomain() = Transaction(
    id, title, amount, TransactionType.valueOf(type), category,
    dateEpochMillis, notes, updatedAtEpochMillis, SyncStatus.SYNCED, isDeleted,
)

fun Transaction.toFirestoreDto() = FirestoreTransactionDto(
    id, title, amount, type.name, category,
    dateEpochMillis, notes, updatedAtEpochMillis, isDeleted,
)

fun FirestoreSavingsGoalDto.toDomain() = SavingsGoal(
    id, name, targetAmount, currentAmount, targetDateEpochMillis,
    updatedAtEpochMillis, SyncStatus.SYNCED, isDeleted,
)

fun SavingsGoal.toFirestoreDto() = FirestoreSavingsGoalDto(
    id, name, targetAmount, currentAmount, targetDateEpochMillis,
    updatedAtEpochMillis, isDeleted,
)

fun FirestorePortfolioPositionDto.toDomain() = PortfolioPosition(
    id, symbol, companyName, shares, averageBuyPrice,
    updatedAtEpochMillis, SyncStatus.SYNCED, isDeleted,
)

fun PortfolioPosition.toFirestoreDto() = FirestorePortfolioPositionDto(
    id, symbol, companyName, shares, averageBuyPrice,
    updatedAtEpochMillis, isDeleted,
)

fun FirestoreTaskDto.toDomain() = HouseholdTask(
    id, title, description, dueEpochMillis, reminderEpochMillis,
    TaskPriority.valueOf(priority), isCompleted, updatedAtEpochMillis, SyncStatus.SYNCED, isDeleted,
)

fun HouseholdTask.toFirestoreDto() = FirestoreTaskDto(
    id, title, description, dueEpochMillis, reminderEpochMillis,
    priority.name, isCompleted, updatedAtEpochMillis, isDeleted,
)

// Placeholder for future Firestore SDK integration without coupling UI or ViewModels.
class FirebaseCloudDataSourceStub :
    FinanceRemoteDataSource,
    SisRemoteDataSource,
    CalendarRemoteDataSource {

    override suspend fun pushTransactions(items: List<Transaction>): CloudResult<List<String>> =
        notConfiguredError()

    override suspend fun pullTransactions(sinceEpochMillis: Long): CloudResult<List<Transaction>> =
        notConfiguredError()

    override suspend fun pushSavingsGoals(items: List<SavingsGoal>): CloudResult<List<String>> =
        notConfiguredError()

    override suspend fun pullSavingsGoals(sinceEpochMillis: Long): CloudResult<List<SavingsGoal>> =
        notConfiguredError()

    override suspend fun pushPortfolioPositions(
        items: List<PortfolioPosition>,
    ): CloudResult<List<String>> = notConfiguredError()

    override suspend fun pullPortfolioPositions(
        sinceEpochMillis: Long,
    ): CloudResult<List<PortfolioPosition>> = notConfiguredError()

    override suspend fun pushTasks(items: List<HouseholdTask>): CloudResult<List<String>> =
        notConfiguredError()

    override suspend fun pullTasks(sinceEpochMillis: Long): CloudResult<List<HouseholdTask>> =
        notConfiguredError()

    private fun notConfiguredError(): CloudResult.Error =
        CloudResult.Error("Firebase Firestore SDK not yet configured")
}
