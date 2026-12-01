package com.homecon.core.network.dto

import com.google.gson.annotations.SerializedName
import com.homecon.core.model.StockQuote

data class StockQuoteDto(
    @SerializedName("symbol")
    val symbol: String,
    @SerializedName("company_name")
    val companyName: String,
    @SerializedName("current_price")
    val currentPrice: Double,
    @SerializedName("change_amount")
    val changeAmount: Double,
    @SerializedName("change_percent")
    val changePercent: Double,
    @SerializedName("last_updated_epoch_millis")
    val lastUpdatedEpochMillis: Long,
)

fun StockQuoteDto.toDomain(): StockQuote = StockQuote(
    symbol = symbol,
    companyName = companyName,
    currentPrice = currentPrice,
    changeAmount = changeAmount,
    changePercent = changePercent,
    lastUpdatedEpochMillis = lastUpdatedEpochMillis,
)
