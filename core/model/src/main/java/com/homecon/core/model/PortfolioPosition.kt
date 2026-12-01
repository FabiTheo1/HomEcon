package com.homecon.core.model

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
