package com.homecon.app.ui

// Representa una cuenta de ahorro vinculada a una meta del usuario.
data class SavingsAccountItem(
    val id: String,
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double
) {
    val progress: Float
        get() = if (targetAmount > 0.0) (currentAmount / targetAmount).toFloat().coerceIn(0f, 1f) else 0f
}

// Registro de transferencia entre cuenta principal y cuentas de ahorro o ingresos.
data class AccountTransferRecord(
    val id: String,
    val sourceLabel: String,
    val targetLabel: String,
    val amount: Double,
    val dateLabel: String,
    val isExternalIncome: Boolean
)

// Estado inmutable observado por SavingsGoalsScreen.
data class SavingsGoalsUiState(
    val mainAvailableCapital: Double = 0.0,
    val savingsAccounts: List<SavingsAccountItem> = emptyList(),
    val transferHistory: List<AccountTransferRecord> = emptyList(),
    val errorMessage: String? = null,
    val isLoading: Boolean = false
) {
    val canCreateMoreGoals: Boolean
        get() = savingsAccounts.size < 10
}