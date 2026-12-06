package com.homecon.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.homecon.app.R
import com.homecon.app.ui.theme.ForestGreenDark
import com.homecon.app.ui.theme.OnForestGreenDark
import com.homecon.app.ui.theme.rememberAmericanaBtFontFamily
import com.homecon.app.ui.theme.topBarBrandTextStyle
import kotlinx.coroutines.launch

enum class HomEconDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(HomEconRoute.Home.route, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    FINANCE(
        HomEconRoute.Finance.route,
        R.string.nav_finance,
        Icons.Filled.AccountBalanceWallet,
        Icons.Outlined.AccountBalanceWallet,
    ),
    SIS(
        HomEconRoute.Sis.route,
        R.string.nav_sis,
        Icons.Filled.ShowChart,
        Icons.Outlined.ShowChart,
    ),
    CALENDAR(
        HomEconRoute.Calendar.route,
        R.string.nav_calendar,
        Icons.Filled.CalendarMonth,
        Icons.Outlined.CalendarMonth,
    ),
}

@Composable
fun HomEconBottomBar(
    navController: NavHostController,
    currentRoute: String?,
    modifier: Modifier = Modifier,
) {
    val navigateTo: (HomEconDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    NavigationBar(modifier = modifier) {
        HomEconDestination.entries.forEach { destination ->
            val selected = currentRoute == destination.route
            val label = stringResource(destination.labelRes)
            NavigationBarItem(
                selected = selected,
                onClick = { navigateTo(destination) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = label,
                    )
                },
                label = { Text(text = label) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            )
        }
    }
}

@Composable
private fun TopBarBrandTitle(
    text: String,
    isPrimaryBrandTitle: Boolean = true,
) {
    val brandFont = rememberAmericanaBtFontFamily()
    Text(
        text = text,
        style = topBarBrandTextStyle(brandFont, isPrimaryBrandTitle),
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdaptiveNavigationScaffold(
    navController: NavHostController,
    widthSizeClass: WindowWidthSizeClass,
    content: @Composable (isExpandedScreen: Boolean) -> Unit,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route
    val isTabletSw600 = LocalConfiguration.current.smallestScreenWidthDp >= 600
    // Activa vista maestro-detalle en tablets sw600dp y pantallas amplias.
    val isExpandedPane = isTabletSw600 || widthSizeClass != WindowWidthSizeClass.Compact

    val topBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = ForestGreenDark,
        titleContentColor = OnForestGreenDark,
        navigationIconContentColor = OnForestGreenDark,
        actionIconContentColor = OnForestGreenDark,
    )

    val navigateTo: (HomEconDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val isSavingsRoute = currentRoute == HomEconRoute.SavingsGoals.route
    val isTransactionDetailRoute = currentRoute == HomEconRoute.TransactionDetail.route
    val isSecondaryRoute = isSavingsRoute || isTransactionDetailRoute
    val topBarTitleText = when {
        isSavingsRoute -> stringResource(R.string.nav_savings_goals_title)
        isTransactionDetailRoute -> stringResource(R.string.nav_tx_detail_title)
        else -> stringResource(R.string.app_name)
    }

    when {
        widthSizeClass == WindowWidthSizeClass.Expanded -> {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(modifier = Modifier.width(260.dp)) {
                        DrawerDestinationsContent(
                            currentRoute = currentRoute,
                            isSelected = { dest ->
                                currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            },
                            onSelect = navigateTo,
                        )
                    }
                },
            ) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                TopBarBrandTitle(
                                    text = topBarTitleText,
                                    isPrimaryBrandTitle = !isSecondaryRoute,
                                )
                            },
                            colors = topBarColors,
                        )
                    },
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        content(true)
                    }
                }
            }
        }

        widthSizeClass == WindowWidthSizeClass.Medium || isTabletSw600 -> {
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(modifier = Modifier.width(280.dp)) {
                        DrawerDestinationsContent(
                            currentRoute = currentRoute,
                            isSelected = { dest ->
                                currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            },
                            onSelect = { dest ->
                                scope.launch { drawerState.close() }
                                navigateTo(dest)
                            },
                        )
                    }
                },
            ) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                TopBarBrandTitle(
                                    text = topBarTitleText,
                                    isPrimaryBrandTitle = !isSecondaryRoute,
                                )
                            },
                            colors = topBarColors,
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Menu,
                                        contentDescription = stringResource(R.string.nav_menu_open),
                                    )
                                }
                            },
                        )
                    },
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        content(isExpandedPane)
                    }
                }
            }
        }

        else -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            TopBarBrandTitle(
                                text = topBarTitleText,
                                isPrimaryBrandTitle = !isSecondaryRoute,
                            )
                        },
                        colors = topBarColors,
                    )
                },
                bottomBar = {
                    if (!isSecondaryRoute) {
                        HomEconBottomBar(
                            navController = navController,
                            currentRoute = currentRoute,
                        )
                    }
                },
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    content(false)
                }
            }
        }
    }
}

@Composable
private fun DrawerDestinationsContent(
    currentRoute: String?,
    isSelected: (HomEconDestination) -> Boolean,
    onSelect: (HomEconDestination) -> Unit,
) {
    val brandFont = rememberAmericanaBtFontFamily()
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.titleLarge.copy(fontFamily = brandFont),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
    )
    HomEconDestination.entries.forEach { destination ->
        val selected = isSelected(destination) || currentRoute == destination.route
        val label = stringResource(destination.labelRes)
        NavigationDrawerItem(
            selected = selected,
            onClick = { onSelect(destination) },
            icon = {
                Icon(
                    imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                    contentDescription = label,
                )
            },
            label = { Text(text = label) },
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        )
    }
}
