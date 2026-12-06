package com.homecon.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.homecon.app.R
import com.homecon.app.viewmodel.HomeUiState
import com.homecon.app.viewmodel.HomeViewModel

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    onOpenFinance: () -> Unit,
    onOpenSis: () -> Unit,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onOpenFinance = onOpenFinance,
        onOpenSis = onOpenSis,
        onOpenCalendar = onOpenCalendar,
        modifier = modifier,
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onOpenFinance: () -> Unit,
    onOpenSis: () -> Unit,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
                SyncStatusBadge(status = uiState.syncBadgeStatus)
            }
        }
        item {
            SummaryCard(
                title = stringResource(R.string.home_net_balance),
                value = formatEuro(uiState.netBalance),
                subtitle = stringResource(
                    R.string.home_income_expense_summary,
                    formatEuro(uiState.totalIncome),
                    formatEuro(uiState.totalExpenses),
                ),
                icon = Icons.Outlined.AccountBalanceWallet,
                onClick = onOpenFinance,
            )
        }
        item {
            SummaryCard(
                title = stringResource(R.string.home_savings_goals),
                value = stringResource(
                    R.string.home_savings_progress_value,
                    uiState.savingsProgressPercent,
                ),
                subtitle = stringResource(R.string.home_savings_subtitle),
                icon = Icons.Outlined.Savings,
                onClick = onOpenFinance,
            )
        }
        item {
            SummaryCard(
                title = stringResource(R.string.home_sis_title),
                value = formatEuro(uiState.portfolioCostBasis),
                subtitle = stringResource(R.string.home_sis_subtitle),
                icon = Icons.Outlined.ShowChart,
                onClick = onOpenSis,
            )
        }
        item {
            SummaryCard(
                title = stringResource(R.string.home_pending_tasks),
                value = uiState.pendingTasksCount.toString(),
                subtitle = stringResource(R.string.home_pending_tasks_subtitle),
                icon = Icons.Outlined.CalendarMonth,
                onClick = onOpenCalendar,
            )
        }
        if (uiState.upcomingTasks.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.home_upcoming_tasks),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            items(uiState.upcomingTasks, key = { it.id }) { task ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
    }
}
