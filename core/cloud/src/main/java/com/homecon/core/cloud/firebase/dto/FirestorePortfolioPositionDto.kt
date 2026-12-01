package com.homecon.core.cloud.firebase.dto

import com.homecon.core.model.PortfolioPosition
import com.homecon.core.model.SyncStatus

data class FirestorePortfolioPositionDto(
    val id: String = "",
    val symbol: String = "",
    val companyName: String = "",
    val shares: Double = 0.0,
    val averageBuyPrice: Double = 0.0,
    val updatedAtEpochMillis: Long = 0L,
    val isDeleted: Boolean = false,
)

fun FirestorePortfolioPositionDto.toDomain(): PortfolioPosition = PortfolioPosition(
    id = id,
    symbol = symbol,
    companyName = companyName,
    shares = shares,
    averageBuyPrice = averageBuyPrice,
    updatedAtEpochMillis = updatedAtEpochMillis,
    syncStatus = SyncStatus.SYNCED,
    isDeleted = isDeleted,
)

fun PortfolioPosition.toFirestoreDto(): FirestorePortfolioPositionDto =
    FirestorePortfolioPositionDto(
        id = id,
        symbol = symbol,
        companyName = companyName,
        shares = shares,
        averageBuyPrice = averageBuyPrice,
        updatedAtEpochMillis = updatedAtEpochMillis,
        isDeleted = isDeleted,
    )
