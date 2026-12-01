package com.homecon.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.homecon.app.model.TransactionType
import com.homecon.app.viewmodel.CategoryExpenseSlice
import com.homecon.app.viewmodel.FinanceUiState
import com.homecon.app.viewmodel.FinanceViewModel
import kotlin.math.roundToInt

private val ChartPalette = listOf(
    Color(0xFF146C43),
    Color(0xFF2B8A6E),
    Color(0xFF8C5D00),
    Color(0xFF476458),
    Color(0xFFBA1A1A),
)

private val DefaultCategories = listOf("Hogar", "Alimentación", "Suministros", "Ocio", "Nómina")

@Composable
fun FinanceRoute(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FinanceScreen(
        uiState = uiState,
        onAddTransaction = viewModel::addTransaction,
        onDeleteTransaction = viewModel::deleteTransaction,
        onContributeGoal = viewModel::contributeToGoal,
        onClearError = viewModel::clearError,
        modifier = modifier,
    )
}

@Composable
fun FinanceScreen(
    uiState: FinanceUiState,
    onAddTransaction: (String, String, TransactionType, String) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onContributeGoal: (String, Double) -> Unit,
    onClearError: () -> Unit,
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
                Text(text = "Finanzas", style = MaterialTheme.typography.headlineMedium)
                SyncStatusBadge(status = uiState.syncBadgeStatus)
            }
        }
        if (!uiState.errorMessage.isNullOrBlank()) {
            item { ErrorBannerCard(message = uiState.errorMessage, onDismiss = onClearError) }
        }
        item {
            SummaryCard(
                title = "Balance acumulado",
                value = formatEuro(uiState.totalIncome - uiState.totalExpenses),
                subtitle = "Ingresos ${formatEuro(uiState.totalIncome)} · " +
                    "Gastos ${formatEuro(uiState.totalExpenses)}",
            )
        }
        item { ExpenseDistributionChart(slices = uiState.expenseDistribution) }
        item { TransactionFormSection(onSubmit = onAddTransaction) }

        if (uiState.savingsGoals.isNotEmpty()) {
            item { Text(text = "Metas de ahorro", style = MaterialTheme.typography.titleLarge) }
            items(uiState.savingsGoals, key = { it.id }) { goal ->
                val progress = if (goal.targetAmount > 0.0) {
                    (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
                } else {
                    0f
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(text = goal.name, style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${formatEuro(goal.currentAmount)} / ${formatEuro(goal.targetAmount)}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            OutlinedButton(
                                onClick = { onContributeGoal(goal.id, 20.0) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) {
                                Text("+20 €")
                            }
                        }
                    }
                }
            }
        }

        item { Text(text = "Movimientos recientes", style = MaterialTheme.typography.titleLarge) }
        items(uiState.transactions, key = { it.id }) { tx ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = tx.title, style = MaterialTheme.typography.titleMedium)
                        val sign = if (tx.type == TransactionType.INCOME) "+" else "-"
                        Text(
                            text = "${tx.category} · $sign${formatEuro(tx.amount)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = { onDeleteTransaction(tx.id) },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Icon(imageVector = Icons.Outlined.Delete, contentDescription = "Eliminar")
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseDistributionChart(
    slices: List<CategoryExpenseSlice>,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Distribución de gastos", style = MaterialTheme.typography.titleLarge)
            if (slices.isEmpty()) {
                Text(
                    text = "Aún no hay gastos registrados",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Canvas(modifier = Modifier.size(120.dp)) {
                        var startAngle = -90f
                        val strokeWidth = 22.dp.toPx()
                        slices.forEachIndexed { index, slice ->
                            val sweep = slice.percentage * 360f
                            drawArc(
                                color = ChartPalette[index % ChartPalette.size],
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                            )
                            startAngle += sweep
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        slices.forEachIndexed { index, slice ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            ChartPalette[index % ChartPalette.size],
                                            CircleShape,
                                        ),
                                )
                                val pct = (slice.percentage * 100f).roundToInt()
                                Text(
                                    text = "${slice.category} · $pct% (${formatEuro(slice.amount)})",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TransactionFormSection(
    onSubmit: (String, String, TransactionType, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf(TransactionType.EXPENSE) }
    var selectedCategory by rememberSaveable { mutableStateOf(DefaultCategories.first()) }

    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = "Nuevo movimiento", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedType == TransactionType.EXPENSE,
                    onClick = { selectedType = TransactionType.EXPENSE },
                    label = { Text("Gasto") },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
                FilterChip(
                    selected = selectedType == TransactionType.INCOME,
                    onClick = { selectedType = TransactionType.INCOME },
                    label = { Text("Ingreso") },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Concepto") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Importe (€)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                DefaultCategories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
            }
            Button(
                onClick = {
                    onSubmit(title, amount, selectedType, selectedCategory)
                    if (title.isNotBlank() && amount.isNotBlank()) {
                        title = ""
                        amount = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
            ) {
                Text("Registrar")
            }
        }
    }
}
