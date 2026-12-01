package com.homecon.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.homecon.app.data.StockSimulatorRepository
import com.homecon.app.data.remote.NetworkResult
import com.homecon.app.model.PortfolioPosition
import com.homecon.app.model.StockQuote
import com.homecon.app.ui.SyncBadgeStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PortfolioItemUi(
    val position: PortfolioPosition,
    val currentQuote: StockQuote?,
    val marketValue: Double,
    val gainLoss: Double,
)

data class StockSimulatorUiState(
    val portfolio: List<PortfolioItemUi> = emptyList(),
    val quotes: List<StockQuote> = emptyList(),
    val selectedSymbol: String? = null,
    val totalPortfolioValue: Double = 0.0,
    val isRefreshing: Boolean = false,
    val isOfflineMode: Boolean = false,
    val errorMessage: String? = null,
    val syncBadgeStatus: SyncBadgeStatus = SyncBadgeStatus.LOCAL_ONLY,
)

class StockSimulatorViewModel(
    private val repository: StockSimulatorRepository,
) : ViewModel() {

    private val selectedSymbol = MutableStateFlow<String?>(null)
    private val isRefreshing = MutableStateFlow(false)
    private val isOfflineMode = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<StockSimulatorUiState> = combine(
        repository.observePortfolioPositions(),
        repository.observeStockQuotes(),
        selectedSymbol,
        isRefreshing,
        isOfflineMode,
        errorMessage,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val positions = values[0] as List<PortfolioPosition>
        @Suppress("UNCHECKED_CAST")
        val quotes = values[1] as List<StockQuote>
        val selected = values[2] as String?
        val refreshing = values[3] as Boolean
        val offline = values[4] as Boolean
        val error = values[5] as String?

        val quotesBySymbol = quotes.associateBy { it.symbol }
        val items = positions.map { pos ->
            val quote = quotesBySymbol[pos.symbol]
            val unitPrice = quote?.currentPrice ?: pos.averageBuyPrice
            val marketValue = pos.shares * unitPrice
            val costBasis = pos.shares * pos.averageBuyPrice
            PortfolioItemUi(pos, quote, marketValue, marketValue - costBasis)
        }

        StockSimulatorUiState(
            portfolio = items,
            quotes = quotes,
            selectedSymbol = selected,
            totalPortfolioValue = items.sumOf { it.marketValue },
            isRefreshing = refreshing,
            isOfflineMode = offline,
            errorMessage = error,
            syncBadgeStatus = aggregateBadgeStatus(positions.map { it.syncStatus }),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = StockSimulatorUiState(),
    )

    fun selectSymbol(symbol: String?) {
        selectedSymbol.value = symbol
    }

    fun refreshQuotes() {
        val symbols = uiState.value.portfolio.map { it.position.symbol }.distinct()
            .ifEmpty { DEFAULT_WATCHLIST }
        viewModelScope.launch {
            isRefreshing.value = true
            when (val result = repository.refreshQuotes(symbols)) {
                is NetworkResult.Success -> {
                    isOfflineMode.value = false
                    errorMessage.value = null
                }
                is NetworkResult.Error -> {
                    isOfflineMode.value = result.isOffline
                    errorMessage.value = result.message
                }
            }
            isRefreshing.value = false
        }
    }

    fun buyShares(symbol: String, companyName: String, sharesText: String, priceText: String) {
        val shares = sharesText.replace(',', '.').toDoubleOrNull()
        val price = priceText.replace(',', '.').toDoubleOrNull()
        if (symbol.isBlank() || shares == null || shares <= 0.0 || price == null || price <= 0.0) {
            errorMessage.value = "Introduce ticker, acciones y precio válidos"
            return
        }
        errorMessage.value = null
        viewModelScope.launch {
            repository.buyShares(symbol, companyName, shares, price)
            selectedSymbol.value = symbol.trim().uppercase()
        }
    }

    fun sellPosition(id: String) {
        viewModelScope.launch {
            repository.sellPosition(id)
            selectedSymbol.value = null
        }
    }

    fun clearError() {
        errorMessage.value = null
    }

    companion object {
        private val DEFAULT_WATCHLIST = listOf("AAPL", "MSFT", "VWCE")

        fun provideFactory(repository: StockSimulatorRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    StockSimulatorViewModel(repository) as T
            }
    }
}
