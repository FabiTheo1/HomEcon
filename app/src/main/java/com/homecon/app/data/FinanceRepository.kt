package com.homecon.app.data

import androidx.room.withTransaction
import com.homecon.app.core.model.SyncStatus
import com.homecon.app.ui.AccountTransferRecord
import com.homecon.app.ui.SavingsAccountItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

// Resumen reactivo consumido por SavingsGoalsViewModel y pantallas de finanzas/inicio.
data class SavingsOverview(
    val availableCapital: Double,
    val savingsAccounts: List<SavingsAccountItem>,
    val transferHistory: List<AccountTransferRecord>
)

class FinanceRepository(
    private val database: HomEconDatabase
    // Futuro gancho remoto para Firebase (p. ej., FirebaseFinanceRemoteDataSource).
) {
    private val financeDao = database.financeDao()

    // Observa saldo principal, metas (max 10) e historial en tiempo real desde Room.
    fun observeSavingsOverview(): Flow<SavingsOverview> {
        return combine(
            financeDao.observeTransactions(),
            financeDao.observeSavingsGoals(),
            financeDao.observeTransferHistory()
        ) { transactions, goals, transfers ->
            // Calcula capital disponible descontando gastos y aportes enviados a ahorro.
            val totalIncome = transactions
                .filter { it.type == "INCOME" }
                .sumOf { it.amount }
            val totalExpenses = transactions
                .filter { it.type == "EXPENSE" }
                .sumOf { it.amount }
            val allocatedToGoals = goals.sumOf { it.currentAmount }
            val availableCapital = (totalIncome - totalExpenses - allocatedToGoals).coerceAtLeast(0.0)

            val accounts = goals.take(10).map { goal ->
                SavingsAccountItem(
                    id = goal.id,
                    title = goal.title,
                    targetAmount = goal.targetAmount,
                    currentAmount = goal.currentAmount
                )
            }

            // Combina transferencias entre cuentas e ingresos de capital en un historial unico.
            val incomeRecords = transactions
                .filter { it.type == "INCOME" }
                .map { tx ->
                    AccountTransferRecord(
                        id = "inc_${tx.id}",
                        sourceLabel = tx.sourceOrCategory.ifBlank { "Ingreso externo" },
                        targetLabel = "Cuenta principal",
                        amount = tx.amount,
                        dateLabel = tx.dateLabel,
                        isExternalIncome = true
                    )
                }

            val transferRecords = transfers.map { tr ->
                AccountTransferRecord(
                    id = tr.id,
                    sourceLabel = tr.sourceLabel,
                    targetLabel = tr.targetLabel,
                    amount = tr.amount,
                    dateLabel = tr.dateLabel,
                    isExternalIncome = false
                )
            }

            val combinedHistory = (transferRecords + incomeRecords)
                .sortedByDescending { it.id }

            SavingsOverview(
                availableCapital = availableCapital,
                savingsAccounts = accounts,
                transferHistory = combinedHistory
            )
        }
    }

    // Crea cuenta de ahorro (max 10) y descuenta aporte inicial de la cuenta principal.
    suspend fun createSavingsAccountWithInitialDeposit(
        title: String,
        targetAmount: Double,
        initialDeposit: Double
    ) {
        database.withTransaction {
            val currentCount = financeDao.getSavingsGoalCount()
            require(currentCount < 10) { "Maximo de 10 cuentas de ahorro alcanzado." }

            val available = computeAvailableCapitalNow()
            require(initialDeposit in 0.0..available) { "Capital insuficiente en cuenta principal." }

            val goalId = UUID.randomUUID().toString()
            val nowLabel = formatCurrentDate()

            financeDao.insertSavingsGoal(
                SavingsGoalEntity(
                    id = goalId,
                    title = title,
                    targetAmount = targetAmount,
                    currentAmount = initialDeposit,
                    syncStatus = SyncStatus.PENDING_SYNC.name
                )
            )

            // Registra el aporte inicial en el historial si es mayor que cero.
            if (initialDeposit > 0.0) {
                financeDao.insertTransferRecord(
                    AccountTransferEntity(
                        id = UUID.randomUUID().toString(),
                        sourceLabel = "Cuenta principal",
                        targetLabel = title,
                        amount = initialDeposit,
                        dateLabel = nowLabel,
                        syncStatus = SyncStatus.PENDING_SYNC.name
                    )
                )
            }
        }
    }

    // Transfiere un aporte voluntario desde la cuenta principal a una meta existente.
    suspend fun transferFromMainToSavings(goalId: String, amount: Double) {
        database.withTransaction {
            val available = computeAvailableCapitalNow()
            require(amount > 0.0 && amount <= available) { "Capital insuficiente en cuenta principal." }

            val goal = financeDao.getSavingsGoalById(goalId)
                ?: throw IllegalArgumentException("Meta de ahorro no encontrada: $goalId")

            val updatedAmount = goal.currentAmount + amount
            financeDao.updateSavingsGoalAmount(
                goalId = goal.id,
                newAmount = updatedAmount,
                syncStatus = SyncStatus.PENDING_SYNC.name
            )

            financeDao.insertTransferRecord(
                AccountTransferEntity(
                    id = UUID.randomUUID().toString(),
                    sourceLabel = "Cuenta principal",
                    targetLabel = goal.title,
                    amount = amount,
                    dateLabel = formatCurrentDate(),
                    syncStatus = SyncStatus.PENDING_SYNC.name
                )
            )
        }
    }

    // Lectura puntual dentro de transaccion para evitar condiciones de carrera.
    private suspend fun computeAvailableCapitalNow(): Double {
        val income = financeDao.getTotalByType("INCOME")
        val expenses = financeDao.getTotalByType("EXPENSE")
        val allocated = financeDao.getTotalSavedAmount()
        return (income - expenses - allocated).coerceAtLeast(0.0)
    }

    private fun formatCurrentDate(): String {
        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return formatter.format(Date())
    }
}