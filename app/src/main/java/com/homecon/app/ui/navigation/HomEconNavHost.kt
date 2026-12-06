package com.homecon.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.homecon.app.HomEconApplication
import com.homecon.app.ui.CalendarRoute
import com.homecon.app.ui.FinanceRoute
import com.homecon.app.ui.HomeRoute
import com.homecon.app.ui.SavingsGoalsRoute
import com.homecon.app.ui.StockSimulatorRoute
import com.homecon.app.ui.TransactionDetailRoute
import com.homecon.app.viewmodel.CalendarTaskViewModel
import com.homecon.app.viewmodel.FinanceViewModel
import com.homecon.app.viewmodel.HomeViewModel
import com.homecon.app.viewmodel.SavingsGoalsViewModel
import com.homecon.app.viewmodel.StockSimulatorViewModel

sealed class HomEconRoute(val route: String) {
    data object Home : HomEconRoute("home")
    data object Finance : HomEconRoute("finance")
    data object Sis : HomEconRoute("sis")
    data object Calendar : HomEconRoute("calendar")
    // Ruta secundaria abierta solo desde la tarjeta de metas en Finanzas.
    data object SavingsGoals : HomEconRoute("savings_goals")
    data object TransactionDetail : HomEconRoute("transaction_detail/{transactionId}") {
        const val ARG_TRANSACTION_ID = "transactionId"
        fun createRoute(transactionId: String): String = "transaction_detail/$transactionId"
    }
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
        startDestination = HomEconRoute.Home.route,
        modifier = modifier,
    ) {
        composable(HomEconRoute.Home.route) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(app.dashboardRepository),
            )
            HomeRoute(
                viewModel = homeViewModel,
                onOpenFinance = {
                    navController.navigate(HomEconRoute.Finance.route) {
                        popUpTo(HomEconRoute.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onOpenSis = {
                    navController.navigate(HomEconRoute.Sis.route) {
                        popUpTo(HomEconRoute.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onOpenCalendar = {
                    navController.navigate(HomEconRoute.Calendar.route) {
                        popUpTo(HomEconRoute.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        }

        composable(HomEconRoute.Finance.route) {
            val financeViewModel: FinanceViewModel = viewModel(
                factory = FinanceViewModel.provideFactory(app.financeRepository),
            )
            FinanceRoute(
                viewModel = financeViewModel,
                onOpenSavingsGoals = {
                    navController.navigate(HomEconRoute.SavingsGoals.route) {
                        launchSingleTop = true
                    }
                },
                onOpenTransactionDetail = { transactionId ->
                    navController.navigate(HomEconRoute.TransactionDetail.createRoute(transactionId)) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(
            route = HomEconRoute.TransactionDetail.route,
            arguments = listOf(
                navArgument(HomEconRoute.TransactionDetail.ARG_TRANSACTION_ID) {
                    type = NavType.StringType
                },
            ),
        ) { backStackEntry ->
            val transactionId = backStackEntry.arguments
                ?.getString(HomEconRoute.TransactionDetail.ARG_TRANSACTION_ID)
                .orEmpty()
            val financeViewModel: FinanceViewModel = viewModel(
                factory = FinanceViewModel.provideFactory(app.financeRepository),
            )
            TransactionDetailRoute(
                transactionId = transactionId,
                viewModel = financeViewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(HomEconRoute.SavingsGoals.route) {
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

        composable(HomEconRoute.Sis.route) {
            val sisViewModel: StockSimulatorViewModel = viewModel(
                factory = StockSimulatorViewModel.provideFactory(app.stockSimulatorRepository),
            )
            StockSimulatorRoute(
                viewModel = sisViewModel,
                isExpandedScreen = isExpandedScreen,
            )
        }

        composable(HomEconRoute.Calendar.route) {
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
