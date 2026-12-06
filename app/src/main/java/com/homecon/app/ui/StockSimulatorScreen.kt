package com.homecon.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.homecon.app.R
import com.homecon.app.viewmodel.PortfolioItemUi
import com.homecon.app.viewmodel.StockSimulatorUiState
import com.homecon.app.viewmodel.StockSimulatorViewModel

@Composable
fun StockSimulatorRoute(
    viewModel: StockSimulatorViewModel,
    isExpandedScreen: Boolean,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StockSimulatorScreen(
        uiState = uiState,
        isExpandedScreen = isExpandedScreen,
        onSelectSymbol = viewModel::selectSymbol,
        onRefreshQuotes = viewModel::refreshQuotes,
        onBuyShares = viewModel::buyShares,
        onSellPosition = viewModel::sellPosition,
        onClearError = viewModel::clearError,
        modifier = modifier,
    )
}

@Composable
fun StockSimulatorScreen(
    uiState: StockSimulatorUiState,
    isExpandedScreen: Boolean,
    onSelectSymbol: (String?) -> Unit,
    onRefreshQuotes: () -> Unit,
    onBuyShares: (String, String, String, String) -> Unit,
    onSellPosition: (String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedItem = uiState.portfolio.firstOrNull {
        it.position.symbol == uiState.selectedSymbol
    }

    AdaptiveMasterDetailPane(
        isExpandedScreen = isExpandedScreen,
        hasSelection = selectedItem != null,
        masterPane = { paneModifier ->
            PortfolioListPane(
                uiState = uiState,
                onSelectSymbol = { onSelectSymbol(it) },
                onRefreshQuotes = onRefreshQuotes,
                onBuyShares = onBuyShares,
                onClearError = onClearError,
                modifier = paneModifier,
            )
        },
        detailPane = { paneModifier ->
            if (selectedItem != null) {
                StockChartDetailPane(
                    item = selectedItem,
                    showBackButton = !isExpandedScreen,
                    onBack = { onSelectSymbol(null) },
                    onSellPosition = onSellPosition,
                    modifier = paneModifier,
                )
            }
        },
        emptyDetailPane = { paneModifier ->
            Box(
                modifier = paneModifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.sis_empty_detail),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun PortfolioListPane(
    uiState: StockSimulatorUiState,
    onSelectSymbol: (String) -> Unit,
    onRefreshQuotes: () -> Unit,
    onBuyShares: (String, String, String, String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var symbol by rememberSaveable { mutableStateOf("") }
    var shares by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.sis_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SyncStatusBadge(status = uiState.syncBadgeStatus)
                    IconButton(
                        onClick = onRefreshQuotes,
                        enabled = !uiState.isRefreshing,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Icon(
                            Icons.Outlined.Refresh,
                            contentDescription = stringResource(R.string.sis_refresh_quotes),
                        )
                    }
                }
            }
        }
        if (!uiState.errorMessage.isNullOrBlank()) {
            item { ErrorBannerCard(message = uiState.errorMessage, onDismiss = onClearError) }
        }
        item {
            SummaryCard(
                title = stringResource(R.string.sis_portfolio_value),
                value = formatEuro(uiState.totalPortfolioValue),
                subtitle = if (uiState.isOfflineMode) {
                    stringResource(R.string.sis_offline_subtitle)
                } else {
                    stringResource(R.string.sis_educational_subtitle)
                },
            )
        }
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.sis_new_position_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    OutlinedTextField(
                        value = symbol,
                        onValueChange = { symbol = it },
                        label = { Text(stringResource(R.string.sis_ticker_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = shares,
                            onValueChange = { shares = it },
                            label = { Text(stringResource(R.string.sis_shares_label)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it },
                            label = { Text(stringResource(R.string.sis_price_label)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Button(
                        onClick = {
                            onBuyShares(symbol, symbol, shares, price)
                            if (symbol.isNotBlank() && shares.isNotBlank() && price.isNotBlank()) {
                                symbol = ""
                                shares = ""
                                price = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(stringResource(R.string.sis_add_position_button))
                    }
                }
            }
        }
        items(uiState.portfolio, key = { it.position.id }) { item ->
            val isSelected = item.position.symbol == uiState.selectedSymbol
            Card(
                onClick = { onSelectSymbol(item.position.symbol) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                ),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(text = item.position.symbol, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = stringResource(
                                R.string.sis_position_subtitle,
                                item.position.shares.toString(),
                                formatEuro(item.position.averageBuyPrice),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Text(text = formatEuro(item.marketValue), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun StockChartDetailPane(
    item: PortfolioItemUi,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onSellPosition: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lineColor = if (item.gainLoss >= 0.0) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (showBackButton) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.common_back),
                    )
                }
            }
            Column {
                Text(text = item.position.symbol, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = item.currentQuote?.companyName ?: item.position.companyName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.sis_chart_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                val base = item.position.averageBuyPrice.coerceAtLeast(1.0)
                val current = item.currentQuote?.currentPrice ?: base
                val points = listOf(base * 0.96, base * 1.01, base, (base + current) / 2.0, current)
                Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                    val minVal = points.minOrNull() ?: 0.0
                    val maxVal = points.maxOrNull() ?: 1.0
                    val range = (maxVal - minVal).coerceAtLeast(0.01)
                    val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                    val path = Path()
                    points.forEachIndexed { index, value ->
                        val x = index * stepX
                        val normY = ((value - minVal) / range).toFloat()
                        val y = size.height - (normY * size.height * 0.8f + size.height * 0.1f)
                        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(color = lineColor, radius = 4.dp.toPx(), center = Offset(x, y))
                    }
                    drawPath(path, lineColor, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                }
            }
        }
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.sis_market_value, formatEuro(item.marketValue)),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.sis_unrealized_pnl, formatEuro(item.gainLoss)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = lineColor,
                )
                Text(
                    text = stringResource(R.string.sis_shares_count, item.position.shares.toString()),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        OutlinedButton(
            onClick = { onSellPosition(item.position.id) },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
        ) {
            Text(stringResource(R.string.sis_close_position_button))
        }
    }
}
