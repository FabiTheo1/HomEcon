package com.homecon.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.homecon.app.data.FinanceRepository
import com.homecon.app.ui.SavingsGoalsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SavingsGoalsViewModel(
    private val financeRepository: FinanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavingsGoalsUiState(isLoading = true))
    val uiState: StateFlow<SavingsGoalsUiState> = _uiState.asStateFlow()

    init {
        observeFinanceData()
    }

    // Escucha cambios en saldo disponible, metas e historial desde SQLite.
    private fun observeFinanceData() {
        viewModelScope.launch {
            financeRepository.observeSavingsOverview().collect { overview ->
                _uiState.update {
                    it.copy(
                        mainAvailableCapital = overview.availableCapital,
                        savingsAccounts = overview.savingsAccounts,
                        transferHistory = overview.transferHistory,
                        isLoading = false
                    )
                }
            }
        }
    }

    // Crea una nueva cuenta de ahorro si no supera el limite de 10 y hay saldo.
    fun createSavingsGoal(title: String, targetAmount: Double, initialContribution: Double) {
        val cleanTitle = title.trim()
        val current = _uiState.value

        if (cleanTitle.isEmpty()) {
            setError("Introduce un titulo para la meta de ahorro.")
            return
        }
        if (targetAmount <= 0.0) {
            setError("La cantidad deseada debe ser mayor a 0.")
            return
        }
        if (!current.canCreateMoreGoals) {
            setError("Limite alcanzado: maximo 10 cuentas de ahorro simultaneas.")
            return
        }
        if (initialContribution < 0.0 || initialContribution > current.mainAvailableCapital) {
            setError("Capital insuficiente en la cuenta principal.")
            return
        }

        viewModelScope.launch {
            // Descuenta aporte inicial de cuenta principal y crea cuenta de ahorro.
            financeRepository.createSavingsAccountWithInitialDeposit(
                title = cleanTitle,
                targetAmount = targetAmount,
                initialDeposit = initialContribution
            )
            clearError()
        }
    }

    // Realiza un aporte voluntario descontando capital de la cuenta principal.
    fun contributeToGoal(goalId: String, amount: Double) {
        val current = _uiState.value

        if (amount <= 0.0) {
            setError("El ingreso voluntario debe ser mayor a 0.")
            return
        }
        if (amount > current.mainAvailableCapital) {
            setError("No hay suficiente capital disponible en la cuenta principal.")
            return
        }

        viewModelScope.launch {
            financeRepository.transferFromMainToSavings(
                goalId = goalId,
                amount = amount
            )
            clearError()
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun setError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    companion object {
        fun provideFactory(repository: FinanceRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(SavingsGoalsViewModel::class.java)) {
                        return SavingsGoalsViewModel(repository) as T
                    }
                    throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
                }
            }
    }
}