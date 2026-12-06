package com.homecon.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.homecon.app.R
import com.homecon.app.model.Transaction
import com.homecon.app.model.TransactionType
import com.homecon.app.viewmodel.FinanceViewModel

@Composable
fun TransactionDetailRoute(
    transactionId: String,
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val transaction = uiState.transactions.firstOrNull { it.id == transactionId }

    TransactionDetailScreen(
        transactionId = transactionId,
        transaction = transaction,
        errorMessage = uiState.errorMessage,
        onSave = { title, amount, type, category, notes ->
            if (viewModel.updateTransaction(transactionId, title, amount, type, category, notes)) {
                onNavigateBack()
            }
        },
        onDelete = {
            viewModel.deleteTransaction(transactionId)
            onNavigateBack()
        },
        onClearError = viewModel::clearError,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    )
}

@Composable
fun TransactionDetailScreen(
    transactionId: String,
    transaction: Transaction?,
    errorMessage: String?,
    onSave: (String, String, TransactionType, String, String) -> Unit,
    onDelete: () -> Unit,
    onClearError: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.common_back),
                )
            }
            Text(
                text = stringResource(R.string.nav_tx_detail_title),
                style = MaterialTheme.typography.headlineMedium,
            )
        }

        if (!errorMessage.isNullOrBlank()) {
            ErrorBannerCard(message = errorMessage, onDismiss = onClearError)
        }

        if (transaction == null) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.tx_detail_not_found),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Button(
                        onClick = onNavigateBack,
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(stringResource(R.string.common_back))
                    }
                }
            }
            return
        }

        var title by rememberSaveable(transaction.id) { mutableStateOf(transaction.title) }
        var amountText by rememberSaveable(transaction.id) {
            mutableStateOf(transaction.amount.toString())
        }
        var type by rememberSaveable(transaction.id) { mutableStateOf(transaction.type) }
        var category by rememberSaveable(transaction.id) { mutableStateOf(transaction.category) }
        var notes by rememberSaveable(transaction.id) { mutableStateOf(transaction.notes) }

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.tx_detail_id_label, transactionId),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == TransactionType.EXPENSE,
                        onClick = { type = TransactionType.EXPENSE },
                        label = { Text(stringResource(R.string.finance_type_expense)) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                    FilterChip(
                        selected = type == TransactionType.INCOME,
                        onClick = { type = TransactionType.INCOME },
                        label = { Text(stringResource(R.string.finance_type_income)) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.finance_concept_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(stringResource(R.string.finance_amount_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(stringResource(R.string.tx_detail_category_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.tx_detail_notes_label)) },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = { onSave(title, amountText, type, category, notes) },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.common_save_changes))
                }
                OutlinedButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.tx_detail_delete_button))
                }
            }
        }
    }
}
