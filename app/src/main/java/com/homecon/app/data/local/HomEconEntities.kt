package com.homecon.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.homecon.app.model.HouseholdTask
import com.homecon.app.model.PortfolioPosition
import com.homecon.app.model.SavingsGoal
import com.homecon.app.model.StockQuote
import com.homecon.app.model.SyncStatus
import com.homecon.app.model.TaskPriority
import com.homecon.app.model.Transaction
import com.homecon.app.model.TransactionType
import com.homecon.app.ui.AccountTransferRecord

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    @ColumnInfo(name = "date_epoch_millis") val dateEpochMillis: Long,
    val notes: String,
    @ColumnInfo(name = "updated_at_epoch_millis") val updatedAtEpochMillis: Long,
    @ColumnInfo(name = "sync_status") val syncStatus: SyncStatus,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean,
)

@Entity(tableName = "account_transfers")
data class AccountTransferEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "source_label") val sourceLabel: String,
    @ColumnInfo(name = "target_label") val targetLabel: String,
    val amount: Double,
    @ColumnInfo(name = "date_epoch_millis") val dateEpochMillis: Long,
    @ColumnInfo(name = "is_external_income") val isExternalIncome: Boolean,
    @ColumnInfo(name = "sync_status") val syncStatus: SyncStatus,
)
@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "target_amount") val targetAmount: Double,
    @ColumnInfo(name = "current_amount") val currentAmount: Double,
    @ColumnInfo(name = "target_date_epoch_millis") val targetDateEpochMillis: Long?,
    @ColumnInfo(name = "updated_at_epoch_millis") val updatedAtEpochMillis: Long,
    @ColumnInfo(name = "sync_status") val syncStatus: SyncStatus,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean,
)

@Entity(tableName = "stock_quotes")
data class StockQuoteEntity(
    @PrimaryKey val symbol: String,
    @ColumnInfo(name = "company_name") val companyName: String,
    @ColumnInfo(name = "current_price") val currentPrice: Double,
    @ColumnInfo(name = "change_amount") val changeAmount: Double,
    @ColumnInfo(name = "change_percent") val changePercent: Double,
    @ColumnInfo(name = "last_updated_epoch_millis") val lastUpdatedEpochMillis: Long,
)

@Entity(tableName = "portfolio_positions")
data class PortfolioPositionEntity(
    @PrimaryKey val id: String,
    val symbol: String,
    @ColumnInfo(name = "company_name") val companyName: String,
    val shares: Double,
    @ColumnInfo(name = "average_buy_price") val averageBuyPrice: Double,
    @ColumnInfo(name = "updated_at_epoch_millis") val updatedAtEpochMillis: Long,
    @ColumnInfo(name = "sync_status") val syncStatus: SyncStatus,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean,
)

@Entity(tableName = "household_tasks")
data class HouseholdTaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    @ColumnInfo(name = "due_epoch_millis") val dueEpochMillis: Long,
    @ColumnInfo(name = "reminder_epoch_millis") val reminderEpochMillis: Long?,
    val priority: TaskPriority,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean,
    @ColumnInfo(name = "updated_at_epoch_millis") val updatedAtEpochMillis: Long,
    @ColumnInfo(name = "sync_status") val syncStatus: SyncStatus,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean,
)

// Convierte entidad de Room a registro de historial para la UI.
fun AccountTransferEntity.toDomain(dateLabel: String): AccountTransferRecord = AccountTransferRecord(
    id = id,
    sourceLabel = sourceLabel,
    targetLabel = targetLabel,
    amount = amount,
    dateLabel = dateLabel,
    isExternalIncome = isExternalIncome,
)

// Convierte registro de historial a entidad persistible en Room.
fun AccountTransferRecord.toEntity(
    dateEpochMillis: Long,
    syncStatus: SyncStatus,
): AccountTransferEntity = AccountTransferEntity(
    id = id,
    sourceLabel = sourceLabel,
    targetLabel = targetLabel,
    amount = amount,
    dateEpochMillis = dateEpochMillis,
    isExternalIncome = isExternalIncome,
    syncStatus = syncStatus,
)

fun TransactionEntity.toDomain() = Transaction(
    id, title, amount, type, category, dateEpochMillis, notes,
    updatedAtEpochMillis, syncStatus, isDeleted,
)

fun Transaction.toEntity() = TransactionEntity(
    id, title, amount, type, category, dateEpochMillis, notes,
    updatedAtEpochMillis, syncStatus, isDeleted,
)

fun SavingsGoalEntity.toDomain() = SavingsGoal(
    id, name, targetAmount, currentAmount, targetDateEpochMillis,
    updatedAtEpochMillis, syncStatus, isDeleted,
)

fun SavingsGoal.toEntity() = SavingsGoalEntity(
    id, name, targetAmount, currentAmount, targetDateEpochMillis,
    updatedAtEpochMillis, syncStatus, isDeleted,
)

fun StockQuoteEntity.toDomain() = StockQuote(
    symbol, companyName, currentPrice, changeAmount, changePercent, lastUpdatedEpochMillis,
)

fun StockQuote.toEntity() = StockQuoteEntity(
    symbol, companyName, currentPrice, changeAmount, changePercent, lastUpdatedEpochMillis,
)

fun PortfolioPositionEntity.toDomain() = PortfolioPosition(
    id, symbol, companyName, shares, averageBuyPrice,
    updatedAtEpochMillis, syncStatus, isDeleted,
)

fun PortfolioPosition.toEntity() = PortfolioPositionEntity(
    id, symbol, companyName, shares, averageBuyPrice,
    updatedAtEpochMillis, syncStatus, isDeleted,
)

fun HouseholdTaskEntity.toDomain() = HouseholdTask(
    id, title, description, dueEpochMillis, reminderEpochMillis,
    priority, isCompleted, updatedAtEpochMillis, syncStatus, isDeleted,
)

fun HouseholdTask.toEntity() = HouseholdTaskEntity(
    id, title, description, dueEpochMillis, reminderEpochMillis,
    priority, isCompleted, updatedAtEpochMillis, syncStatus, isDeleted,
)
