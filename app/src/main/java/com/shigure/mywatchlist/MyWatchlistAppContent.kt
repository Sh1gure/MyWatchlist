package com.shigure.mywatchlist

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.shigure.mywatchlist.core.ui.design.MyWatchlistTheme
import com.shigure.mywatchlist.navigation.AppBottomBar
import com.shigure.mywatchlist.navigation.AppNavGraph
import com.shigure.mywatchlist.navigation.AppNavigatorManager
import com.shigure.mywatchlist.navigation.NavigationCommand

@Composable
fun MyWatchlistAppContent(navigator: AppNavigatorManager) {
    MyWatchlistTheme {
        val navController = rememberNavController()

        HandleNavigationCommands(
            navController = navController,
            navigator = navigator
        )

        Scaffold(
            bottomBar = {
                AppBottomBar(
                    navController = navController,
                    navigator = navigator
                )
            }
        ) { paddingValues ->
            AppNavGraph(
                navController = navController,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

@Composable
private fun HandleNavigationCommands(
    navController: NavHostController,
    navigator: AppNavigatorManager
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(navController, navigator, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            navigator.commands.collect { command ->
                when (command) {
                    NavigationCommand.NavigateBack -> navController.popBackStack()

                    is NavigationCommand.OpenRoute -> navController.navigate(command.route)

                    is NavigationCommand.OpenTopLevelRoute -> {
                        navController.navigate(command.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }
        }
    }
}
