package com.homecon.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.homecon.app.data.FinanceRepository
import com.homecon.app.model.SavingsGoal
import com.homecon.app.model.Transaction
import com.homecon.app.model.TransactionType
import com.homecon.app.ui.SyncBadgeStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoryExpenseSlice(
    val category: String,
    val amount: Double,
    val percentage: Float,
)

data class FinanceUiState(
    val transactions: List<Transaction> = emptyList(),
    val savingsGoals: List<SavingsGoal> = emptyList(),
    val expenseDistribution: List<CategoryExpenseSlice> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val syncBadgeStatus: SyncBadgeStatus = SyncBadgeStatus.LOCAL_ONLY,
    val errorMessage: String? = null,
)

class FinanceViewModel(
    private val repository: FinanceRepository,
) : ViewModel() {

    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FinanceUiState> = combine(
        repository.observeTransactions(),
        repository.observeSavingsGoals(),
        errorMessage,
    ) { transactions, goals, error ->
        val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val statuses = transactions.map { it.syncStatus } + goals.map { it.syncStatus }

        FinanceUiState(
            transactions = transactions,
            savingsGoals = goals,
            expenseDistribution = buildExpenseSlices(transactions, expenses),
            totalIncome = income,
            totalExpenses = expenses,
            syncBadgeStatus = aggregateBadgeStatus(statuses),
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = FinanceUiState(),
    )

    fun addTransaction(
        title: String,
        amountText: String,
        type: TransactionType,
        category: String,
        notes: String = "",
    ) {
        val amount = amountText.replace(',', '.').toDoubleOrNull()
        if (title.isBlank() || amount == null || amount <= 0.0) {
            errorMessage.value = "Introduce un concepto y un importe válido"
            return
        }
        errorMessage.value = null
        viewModelScope.launch { repository.addTransaction(title, amount, type, category, notes) }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch { repository.deleteTransaction(id) }
    }

    fun updateTransaction(
        id: String,
        title: String,
        amountText: String,
        type: TransactionType,
        category: String,
        notes: String,
    ): Boolean {
        val amount = amountText.replace(',', '.').toDoubleOrNull()
        if (title.isBlank() || amount == null || amount <= 0.0) {
            errorMessage.value = "Introduce un concepto y un importe válido"
            return false
        }
        errorMessage.value = null
        viewModelScope.launch {
            repository.updateTransaction(id, title, amount, type, category, notes)
        }
        return true
    }

    fun contributeToGoal(goalId: String, deltaAmount: Double) {
        viewModelScope.launch { repository.contributeToGoal(goalId, deltaAmount) }
    }

    fun clearError() {
        errorMessage.value = null
    }

    private fun buildExpenseSlices(
        transactions: List<Transaction>,
        totalExpenses: Double,
    ): List<CategoryExpenseSlice> {
        if (totalExpenses <= 0.0) return emptyList()
        return transactions
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.category.ifBlank { "Otros" } }
            .map { (category, list) ->
                val sum = list.sumOf { it.amount }
                CategoryExpenseSlice(category, sum, (sum / totalExpenses).toFloat())
            }
            .sortedByDescending { it.amount }
    }

    companion object {
        fun provideFactory(repository: FinanceRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    FinanceViewModel(repository) as T
            }
    }
}
