package com.homecon.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.homecon.app.HomEconApplication
import com.homecon.app.ui.CalendarRoute
import com.homecon.app.ui.FinanceRoute
import com.homecon.app.ui.HomeRoute
import com.homecon.app.ui.SavingsGoalsRoute
import com.homecon.app.ui.StockSimulatorRoute
import com.homecon.app.viewmodel.CalendarTaskViewModel
import com.homecon.app.viewmodel.FinanceViewModel
import com.homecon.app.viewmodel.HomeViewModel
import com.homecon.app.viewmodel.SavingsGoalsViewModel
import com.homecon.app.viewmodel.StockSimulatorViewModel

object HomEconRoutes {
    const val HOME = "home"
    const val FINANCE = "finance"
    const val SIS = "sis"
    const val CALENDAR = "calendar"
    // Ruta secundaria abierta solo desde la tarjeta de metas en Finanzas.
    const val SAVINGS_GOALS = "savings_goals"
}

@Composable
fun HomEconNavHost(
    isExpandedScreen: Boolean,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val app = LocalContext.current.applicationContext as HomEconApplication
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavHost(
        navController = navController,
        startDestination = HomEconRoutes.HOME,
        modifier = modifier,
    ) {
        composable(HomEconRoutes.HOME) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(app.dashboardRepository),
            )
            HomeRoute(
                viewModel = homeViewModel,
                onOpenFinance = {
                    navController.navigate(HomEconRoutes.FINANCE) {
                        popUpTo(HomEconRoutes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onOpenSis = {
                    navController.navigate(HomEconRoutes.SIS) {
                        popUpTo(HomEconRoutes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onOpenCalendar = {
                    navController.navigate(HomEconRoutes.CALENDAR) {
                        popUpTo(HomEconRoutes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        }

        composable(HomEconRoutes.FINANCE) {
            val financeViewModel: FinanceViewModel = viewModel(
                factory = FinanceViewModel.provideFactory(app.financeRepository),
            )
            FinanceRoute(
                viewModel = financeViewModel,
                // Unico punto de acceso directo a Metas de Ahorro.
                onOpenSavingsGoals = {
                    navController.navigate(HomEconRoutes.SAVINGS_GOALS) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(HomEconRoutes.SAVINGS_GOALS) {
            val goalsViewModel: SavingsGoalsViewModel = viewModel(
                factory = SavingsGoalsViewModel.provideFactory(app.financeRepository),
            )
            SavingsGoalsRoute(
                viewModel = goalsViewModel,
                bottomBar = {
                    HomEconBottomBar(
                        navController = navController,
                        currentRoute = currentRoute,
                    )
                },
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(HomEconRoutes.SIS) {
            val sisViewModel: StockSimulatorViewModel = viewModel(
                factory = StockSimulatorViewModel.provideFactory(app.stockSimulatorRepository),
            )
            StockSimulatorRoute(
                viewModel = sisViewModel,
                isExpandedScreen = isExpandedScreen,
            )
        }

        composable(HomEconRoutes.CALENDAR) {
            val calendarViewModel: CalendarTaskViewModel = viewModel(
                factory = CalendarTaskViewModel.provideFactory(app.calendarTaskRepository),
            )
            CalendarRoute(
                viewModel = calendarViewModel,
                isExpandedScreen = isExpandedScreen,
            )
        }
    }
}