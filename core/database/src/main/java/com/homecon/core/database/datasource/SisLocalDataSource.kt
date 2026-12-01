package com.homecon.core.database.datasource

import com.homecon.core.database.dao.PortfolioPositionDao
import com.homecon.core.database.dao.StockQuoteDao
import com.homecon.core.database.entity.toDomain
import com.homecon.core.database.entity.toEntity
import com.homecon.core.model.PortfolioPosition
import com.homecon.core.model.StockQuote
import com.homecon.core.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SisLocalDataSource(
    private val stockQuoteDao: StockQuoteDao,
    private val portfolioPositionDao: PortfolioPositionDao,
) {
    fun observeStockQuotes(): Flow<List<StockQuote>> =
        stockQuoteDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getStockQuote(symbol: String): StockQuote? =
        stockQuoteDao.getBySymbol(symbol)?.toDomain()

    suspend fun upsertStockQuote(quote: StockQuote) {
        stockQuoteDao.upsert(quote.toEntity())
    }

    suspend fun upsertStockQuotes(quotes: List<StockQuote>) {
        stockQuoteDao.upsertAll(quotes.map { it.toEntity() })
    }

    fun observePortfolioPositions(): Flow<List<PortfolioPosition>> =
        portfolioPositionDao.observeActive().map { list -> list.map { it.toDomain() } }

    suspend fun getPortfolioPositionById(id: String): PortfolioPosition? =
        portfolioPositionDao.getById(id)?.toDomain()

    suspend fun getPendingSyncPositions(): List<PortfolioPosition> =
        portfolioPositionDao.getBySyncStatus(SyncStatus.PENDING_SYNC).map { it.toDomain() }

    suspend fun upsertPortfolioPosition(position: PortfolioPosition) {
        portfolioPositionDao.upsert(position.toEntity())
    }

    suspend fun upsertPortfolioPositions(positions: List<PortfolioPosition>) {
        portfolioPositionDao.upsertAll(positions.map { it.toEntity() })
    }

    suspend fun softDeletePortfolioPosition(
        id: String,
        updatedAtEpochMillis: Long,
        syncStatus: SyncStatus = SyncStatus.PENDING_SYNC,
    ) {
        portfolioPositionDao.softDelete(id, updatedAtEpochMillis, syncStatus)
    }

    suspend fun updatePositionSyncStatus(id: String, syncStatus: SyncStatus) {
        portfolioPositionDao.updateSyncStatus(id, syncStatus)
    }
}
