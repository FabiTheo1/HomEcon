package com.homecon.core.model

data class StockQuote(
    val symbol: String,
    val companyName: String,
    val currentPrice: Double,
    val changeAmount: Double,
    val changePercent: Double,
    val lastUpdatedEpochMillis: Long,
)
