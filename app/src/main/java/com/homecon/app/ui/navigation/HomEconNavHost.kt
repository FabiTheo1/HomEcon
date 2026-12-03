package com.homecon.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.homecon.app.data.FinanceRepository
import com.homecon.app.ui.CalendarScreen
import com.homecon.app.ui.FinanceScreen
import com.homecon.app.ui.HomeScreen
import com.homecon.app.ui.SavingsGoalsRoute
import com.homecon.app.ui.StockSimulatorScreen
import com.homecon.app.viewmodel.SavingsGoalsViewModel

object HomEconRoutes {
    const val HOME = "home"
    const val FINANCE = "finance"
    const val SIS = "sis"
    const val CALENDAR = "calendar"
    // Ruta secundaria accesible solo desde la tarjeta de Finanzas.
    const val SAVINGS_GOALS = "savings_goals"
}

@Composable
fun HomEconNavHost(
    financeRepository: FinanceRepository,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    mainBottomBar: @Composable (currentRoute: String?) -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavHost(
        navController = navController,
        startDestination = HomEconRoutes.HOME,
        modifier = modifier
    ) {
        composable(HomEconRoutes.HOME) {
            HomeScreen(
                onOpenFinance = {
                    navController.navigate(HomEconRoutes.FINANCE) {
                        popUpTo(HomEconRoutes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(HomEconRoutes.FINANCE) {
            FinanceScreen(
                // Unico punto de entrada directo hacia la pantalla de Metas de Ahorro.
                onSavingsGoalCardClick = {
                    navController.navigate(HomEconRoutes.SAVINGS_GOALS) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(HomEconRoutes.SAVINGS_GOALS) {
            val goalsViewModel: SavingsGoalsViewModel = viewModel(
                factory = SavingsGoalsViewModelFactory(financeRepository)
            )
            SavingsGoalsRoute(
                viewModel = goalsViewModel,
                bottomBar = { mainBottomBar(currentRoute) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(HomEconRoutes.SIS) {
            StockSimulatorScreen()
        }

        composable(HomEconRoutes.CALENDAR) {
            CalendarScreen()
        }
    }
}

// Factoria simple para inyectar FinanceRepository sin dependencias extra.
class SavingsGoalsViewModelFactory(
    private val financeRepository: FinanceRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SavingsGoalsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SavingsGoalsViewModel(financeRepository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}