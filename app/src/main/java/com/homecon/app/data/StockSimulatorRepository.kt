package com.homecon.app.data

import com.homecon.app.data.local.SisLocalDataSource
import com.homecon.app.data.remote.CloudResult
import com.homecon.app.data.remote.NetworkResult
import com.homecon.app.data.remote.SisRemoteDataSource
import com.homecon.app.data.remote.StockRemoteDataSource
import com.homecon.app.model.PortfolioPosition
import com.homecon.app.model.StockQuote
import com.homecon.app.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class StockSimulatorRepository(
    private val localDataSource: SisLocalDataSource,
    private val networkDataSource: StockRemoteDataSource,
    private val cloudRemoteDataSource: SisRemoteDataSource,
) {
    fun observeStockQuotes(): Flow<List<StockQuote>> = localDataSource.observeStockQuotes()

    fun observePortfolioPositions(): Flow<List<PortfolioPosition>> =
        localDataSource.observePortfolioPositions()

    suspend fun refreshQuotes(symbols: List<String>): NetworkResult<List<StockQuote>> {
        val result = networkDataSource.fetchQuotes(symbols)
        if (result is NetworkResult.Success) {
            localDataSource.upsertStockQuotes(result.data)
        }
        return result
    }

    suspend fun buyShares(
        symbol: String,
        companyName: String,
        shares: Double,
        pricePerShare: Double,
    ) {
        val cleanSymbol = symbol.trim().uppercase()
        val now = System.currentTimeMillis()
        val position = PortfolioPosition(
            id = UUID.randomUUID().toString(),
            symbol = cleanSymbol,
            companyName = companyName.trim().ifBlank { cleanSymbol },
            shares = shares,
            averageBuyPrice = pricePerShare,
            updatedAtEpochMillis = now,
            syncStatus = SyncStatus.PENDING_SYNC,
        )
        localDataSource.upsertPortfolioPosition(position)
        pushPositionHook(position)
    }

    suspend fun sellPosition(id: String) {
        localDataSource.softDeletePortfolioPosition(
            id,
            System.currentTimeMillis(),
            SyncStatus.PENDING_SYNC,
        )
        val deleted = localDataSource.getPortfolioPositionById(id) ?: return
        pushPositionHook(deleted)
    }

    private suspend fun pushPositionHook(position: PortfolioPosition) {
        val result = cloudRemoteDataSource.pushPortfolioPositions(listOf(position))
        if (result is CloudResult.Success && position.id in result.data) {
            localDataSource.updatePositionSyncStatus(position.id, SyncStatus.SYNCED)
        } else if (result is CloudResult.Error && result.isConflict) {
            localDataSource.updatePositionSyncStatus(position.id, SyncStatus.CONFLICT)
        }
    }
}
