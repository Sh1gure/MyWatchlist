package com.shigure.mywatchlist.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.shigure.mywatchlist.core.model.AppNavigator
import com.shigure.mywatchlist.core.model.HomeRoute
import com.shigure.mywatchlist.core.model.ListDetailRoute
import com.shigure.mywatchlist.core.model.ListsRoute
import com.shigure.mywatchlist.core.model.SearchRoute

@Composable
fun AppBottomBar(
    navController: NavHostController,
    navigator: AppNavigator,
    tabs: List<AppTab> = AppTopLevelTabs
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        tabs.forEach { tab ->
            val label = stringResource(tab.labelResId)

            NavigationBarItem(
                selected = currentDestination.isTabSelected(tab),
                onClick = {
                    if (!navController.popBackStack(tab.topLevelRoute, inclusive = false)) {
                        navigator.openTopLevel(tab.topLevelRoute)
                    }
                },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = label
                    )
                },
                label = { Text(label) }
            )
        }
    }
}

private fun NavDestination?.isTabSelected(tab: AppTab): Boolean =
    this?.hierarchy?.any { destination ->
        destination.hasTopLevelRoute(tab) ||
            (tab == AppTab.Lists && destination.hasRoute<ListDetailRoute>())
    } == true

private fun NavDestination.hasTopLevelRoute(tab: AppTab): Boolean = when (tab) {
    AppTab.Home -> hasRoute<HomeRoute>()
    AppTab.Search -> hasRoute<SearchRoute>()
    AppTab.Lists -> hasRoute<ListsRoute>()
}
