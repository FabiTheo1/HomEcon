package com.homecon.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.homecon.app.HomEconApplication
import com.homecon.app.ui.CalendarRoute
import com.homecon.app.ui.FinanceRoute
import com.homecon.app.ui.HomeRoute
import com.homecon.app.ui.StockSimulatorRoute
import com.homecon.app.viewmodel.CalendarTaskViewModel
import com.homecon.app.viewmodel.FinanceViewModel
import com.homecon.app.viewmodel.HomeViewModel
import com.homecon.app.viewmodel.StockSimulatorViewModel

@Composable
fun HomEconNavHost(
    navController: NavHostController,
    isExpandedScreen: Boolean,
    modifier: Modifier = Modifier,
) {
    val app = LocalContext.current.applicationContext as HomEconApplication
    val navigateTopLevel: (HomEconDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = HomEconDestination.HOME.route,
        modifier = modifier,
    ) {
        composable(HomEconDestination.HOME.route) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(app.dashboardRepository),
            )
            HomeRoute(
                viewModel = homeViewModel,
                onOpenFinance = { navigateTopLevel(HomEconDestination.FINANCE) },
                onOpenSis = { navigateTopLevel(HomEconDestination.SIS) },
                onOpenCalendar = { navigateTopLevel(HomEconDestination.CALENDAR) },
            )
        }
        composable(HomEconDestination.FINANCE.route) {
            val financeViewModel: FinanceViewModel = viewModel(
                factory = FinanceViewModel.provideFactory(app.financeRepository),
            )
            FinanceRoute(viewModel = financeViewModel)
        }
        composable(HomEconDestination.SIS.route) {
            val sisViewModel: StockSimulatorViewModel = viewModel(
                factory = StockSimulatorViewModel.provideFactory(app.stockSimulatorRepository),
            )
            StockSimulatorRoute(
                viewModel = sisViewModel,
                isExpandedScreen = isExpandedScreen,
            )
        }
        composable(HomEconDestination.CALENDAR.route) {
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
