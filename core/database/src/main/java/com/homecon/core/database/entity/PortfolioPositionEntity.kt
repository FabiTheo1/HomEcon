package com.homecon.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.homecon.core.model.PortfolioPosition
import com.homecon.core.model.SyncStatus

@Entity(tableName = "portfolio_positions")
data class PortfolioPositionEntity(
    @PrimaryKey
    val id: String,
    val symbol: String,
    @ColumnInfo(name = "company_name")
    val companyName: String,
    val shares: Double,
    @ColumnInfo(name = "average_buy_price")
    val averageBuyPrice: Double,
    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long,
    @ColumnInfo(name = "sync_status")
    val syncStatus: SyncStatus,
    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean,
)

fun PortfolioPositionEntity.toDomain(): PortfolioPosition = PortfolioPosition(
    id = id,
    symbol = symbol,
    companyName = companyName,
    shares = shares,
    averageBuyPrice = averageBuyPrice,
    updatedAtEpochMillis = updatedAtEpochMillis,
    syncStatus = syncStatus,
    isDeleted = isDeleted,
)

fun PortfolioPosition.toEntity(): PortfolioPositionEntity = PortfolioPositionEntity(
    id = id,
    symbol = symbol,
    companyName = companyName,
    shares = shares,
    averageBuyPrice = averageBuyPrice,
    updatedAtEpochMillis = updatedAtEpochMillis,
    syncStatus = syncStatus,
    isDeleted = isDeleted,
)
