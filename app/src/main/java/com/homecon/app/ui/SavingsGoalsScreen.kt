package com.homecon.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.homecon.app.R
import com.homecon.app.ui.theme.ForestGreenDark
import com.homecon.app.ui.theme.OnForestGreenDark
import com.homecon.app.viewmodel.SavingsGoalsViewModel

@Composable
fun SavingsGoalsRoute(
    viewModel: SavingsGoalsViewModel,
    bottomBar: @Composable () -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SavingsGoalsScreen(
        uiState = uiState,
        bottomBar = bottomBar,
        onNavigateBack = onNavigateBack,
        onCreateGoal = viewModel::createSavingsGoal,
        onContribute = viewModel::contributeToGoal,
        onDismissError = viewModel::clearError
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsGoalsScreen(
    uiState: SavingsGoalsUiState,
    bottomBar: @Composable () -> Unit,
    onNavigateBack: () -> Unit,
    onCreateGoal: (title: String, target: Double, initialDeposit: Double) -> Unit,
    onContribute: (goalId: String, amount: Double) -> Unit,
    onDismissError: () -> Unit
) {
    var goalTitle by rememberSaveable { mutableStateOf("") }
    var targetInput by rememberSaveable { mutableStateOf("") }
    var initialDepositInput by rememberSaveable { mutableStateOf("") }
    var selectedGoalForDeposit by remember { mutableStateOf<SavingsAccountItem?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.nav_savings_goals_title)) },
                navigationIcon = {
                    // Area tactil minima de 48dp garantizada por IconButton.
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ForestGreenDark,
                    titleContentColor = OnForestGreenDark,
                    navigationIconContentColor = OnForestGreenDark
                )
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Resumen de capital disponible y contador de cuentas (max 10).
            item {
                AvailableCapitalCard(
                    availableCapital = uiState.mainAvailableCapital,
                    activeCount = uiState.savingsAccounts.size
                )
            }

            // Alerta de validacion de saldo o limite de 10 cuentas.
            if (uiState.errorMessage != null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onDismissError) {
                                Text(stringResource(R.string.common_ok))
                            }
                        }
                    }
                }
            }

            // Formulario de nueva meta con aporte inicial opcional.
            item {
                CreateGoalSection(
                    title = goalTitle,
                    targetInput = targetInput,
                    initialDepositInput = initialDepositInput,
                    canCreate = uiState.canCreateMoreGoals,
                    onTitleChange = { goalTitle = it },
                    onTargetChange = { targetInput = it },
                    onInitialDepositChange = { initialDepositInput = it },
                    onSubmit = {
                        val target = targetInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                        val initial = initialDepositInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                        onCreateGoal(goalTitle, target, initial)
                        goalTitle = ""
                        targetInput = ""
                        initialDepositInput = ""
                    }
                )
            }

            // Listado de cuentas de ahorro activas.
            item {
                Text(
                    text = stringResource(R.string.savings_accounts_header, uiState.savingsAccounts.size),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (uiState.savingsAccounts.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.savings_accounts_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(uiState.savingsAccounts, key = { it.id }) { account ->
                    SavingsAccountCard(
                        account = account,
                        onAddFundsClick = { selectedGoalForDeposit = account }
                    )
                }
            }

            // Historial de transferencias entre cuentas e ingresos.
            item {
                Text(
                    text = stringResource(R.string.savings_history_header),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(uiState.transferHistory, key = { it.id }) { record ->
                TransferHistoryRow(record = record)
            }
        }
    }

    // Dialogo para realizar un ingreso voluntario a una meta existente.
    selectedGoalForDeposit?.let { goal ->
        ContributeGoalDialog(
            goal = goal,
            availableCapital = uiState.mainAvailableCapital,
            onDismiss = { selectedGoalForDeposit = null },
            onConfirm = { amount ->
                onContribute(goal.id, amount)
                selectedGoalForDeposit = null
            }
        )
    }
}

@Composable
private fun AvailableCapitalCard(availableCapital: Double, activeCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.savings_available_capital_title),
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = formatEuro(availableCapital),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.savings_active_accounts_count, activeCount),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun CreateGoalSection(
    title: String,
    targetInput: String,
    initialDepositInput: String,
    canCreate: Boolean,
    onTitleChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onInitialDepositChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.savings_new_goal_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text(stringResource(R.string.savings_goal_title_label)) },
                singleLine = true,
                enabled = canCreate,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = targetInput,
                    onValueChange = onTargetChange,
                    label = { Text(stringResource(R.string.savings_goal_target_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    enabled = canCreate,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = initialDepositInput,
                    onValueChange = onInitialDepositChange,
                    label = { Text(stringResource(R.string.savings_goal_initial_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    enabled = canCreate,
                    modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = onSubmit,
                enabled = canCreate,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (canCreate) {
                        stringResource(R.string.savings_create_goal_button)
                    } else {
                        stringResource(R.string.savings_max_goals_reached)
                    }
                )
            }
        }
    }
}

@Composable
private fun SavingsAccountCard(
    account: SavingsAccountItem,
    onAddFundsClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Savings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = account.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "${(account.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            LinearProgressIndicator(
                progress = { account.progress },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatEuro(account.currentAmount)} / ${formatEuro(account.targetAmount)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedButton(
                    onClick = onAddFundsClick,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.savings_add_funds_button))
                }
            }
        }
    }
}

@Composable
private fun TransferHistoryRow(record: AccountTransferRecord) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${record.sourceLabel} -> ${record.targetLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = record.dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val sign = if (record.isExternalIncome) "+" else ""
            Text(
                text = "$sign${formatEuro(record.amount)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (record.isExternalIncome) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

@Composable
private fun ContributeGoalDialog(
    goal: SavingsAccountItem,
    availableCapital: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var amountInput by rememberSaveable { mutableStateOf("") }
    val parsedAmount = amountInput.replace(',', '.').toDoubleOrNull() ?: 0.0
    val isValid = parsedAmount > 0.0 && parsedAmount <= availableCapital

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.savings_dialog_title, goal.title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(
                        R.string.savings_dialog_available,
                        formatEuro(availableCapital)
                    )
                )
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text(stringResource(R.string.savings_dialog_amount_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = amountInput.isNotEmpty() && !isValid
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(parsedAmount) },
                enabled = isValid
            ) {
                Text(stringResource(R.string.savings_dialog_transfer))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}
