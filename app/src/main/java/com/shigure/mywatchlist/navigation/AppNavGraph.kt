package com.shigure.mywatchlist.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.shigure.mywatchlist.core.model.HomeRoute
import com.shigure.mywatchlist.core.model.ListDetailRoute
import com.shigure.mywatchlist.core.model.ListsRoute
import com.shigure.mywatchlist.core.model.MovieDetailRoute
import com.shigure.mywatchlist.core.model.SearchRoute
import com.shigure.mywatchlist.feature.detail.DetailScreen
import com.shigure.mywatchlist.feature.home.HomeScreen
import com.shigure.mywatchlist.feature.lists.ListsScreen
import com.shigure.mywatchlist.feature.lists.detail.ListDetailScreen
import com.shigure.mywatchlist.feature.search.SearchScreen

@Composable
fun AppNavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier
    ) {
        composable<HomeRoute> {
            HomeScreen()
        }

        composable<MovieDetailRoute> {
            DetailScreen()
        }

        composable<SearchRoute> {
            SearchScreen()
        }

        composable<ListsRoute> {
            ListsScreen()
        }

        composable<ListDetailRoute> {
            ListDetailScreen()
        }
    }
}
