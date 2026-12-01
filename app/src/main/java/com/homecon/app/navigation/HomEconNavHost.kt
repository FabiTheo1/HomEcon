package com.homecon.app.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.homecon.app.HomEconApplication
import com.homecon.core.ui.components.AdaptiveMasterDetailPane
import com.homecon.core.ui.components.SummaryCard
import com.homecon.core.ui.components.SyncStatusBadge
import com.homecon.core.ui.state.SyncBadgeStatus
import com.homecon.feature.finance.ui.FinanceRoute
import com.homecon.feature.finance.viewmodel.FinanceViewModel
import com.homecon.feature.home.ui.HomeRoute
import com.homecon.feature.home.viewmodel.HomeViewModel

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
            MasterDetailShell(
                isExpandedScreen = isExpandedScreen,
                masterTitle = "Simulador SIS",
                masterSubtitle = "Cartera y cotizaciones conectadas en Fase 6",
                detailPlaceholder = "Selecciona un valor para ver su detalle",
            )
        }
        composable(HomEconDestination.CALENDAR.route) {
            MasterDetailShell(
                isExpandedScreen = isExpandedScreen,
                masterTitle = "Calendario del hogar",
                masterSubtitle = "Agenda mensual y tareas conectadas en Fase 6",
                detailPlaceholder = "Selecciona un día para ver la agenda",
            )
        }
    }
}

@Composable
private fun MasterDetailShell(
    isExpandedScreen: Boolean,
    masterTitle: String,
    masterSubtitle: String,
    detailPlaceholder: String,
) {
    AdaptiveMasterDetailPane(
        isExpandedScreen = isExpandedScreen,
        hasSelection = false,
        masterPane = { paneModifier ->
            Column(
                modifier = paneModifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(text = masterTitle, style = MaterialTheme.typography.headlineMedium)
                SyncStatusBadge(status = SyncBadgeStatus.LOCAL_ONLY)
                SummaryCard(title = masterTitle, value = "Lista", subtitle = masterSubtitle)
            }
        },
        detailPane = { paneModifier ->
            Column(modifier = paneModifier.padding(16.dp)) {
                Text(text = detailPlaceholder, style = MaterialTheme.typography.bodyLarge)
            }
        },
        emptyDetailPane = { paneModifier ->
            Column(modifier = paneModifier.padding(16.dp)) {
                Text(
                    text = detailPlaceholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}
