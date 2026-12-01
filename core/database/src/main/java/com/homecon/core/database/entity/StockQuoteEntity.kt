package com.homecon.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.homecon.core.model.StockQuote

@Entity(tableName = "stock_quotes")
data class StockQuoteEntity(
    @PrimaryKey
    val symbol: String,
    @ColumnInfo(name = "company_name")
    val companyName: String,
    @ColumnInfo(name = "current_price")
    val currentPrice: Double,
    @ColumnInfo(name = "change_amount")
    val changeAmount: Double,
    @ColumnInfo(name = "change_percent")
    val changePercent: Double,
    @ColumnInfo(name = "last_updated_epoch_millis")
    val lastUpdatedEpochMillis: Long,
)

fun StockQuoteEntity.toDomain(): StockQuote = StockQuote(
    symbol = symbol,
    companyName = companyName,
    currentPrice = currentPrice,
    changeAmount = changeAmount,
    changePercent = changePercent,
    lastUpdatedEpochMillis = lastUpdatedEpochMillis,
)

fun StockQuote.toEntity(): StockQuoteEntity = StockQuoteEntity(
    symbol = symbol,
    companyName = companyName,
    currentPrice = currentPrice,
    changeAmount = changeAmount,
    changePercent = changePercent,
    lastUpdatedEpochMillis = lastUpdatedEpochMillis,
)
