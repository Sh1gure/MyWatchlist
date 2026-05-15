package com.shigure.mywatchlist.navigation

import com.shigure.mywatchlist.core.model.AppRoute
import com.shigure.mywatchlist.core.model.TopLevelRoute

sealed interface NavigationCommand {
    data class OpenRoute(val route: AppRoute) : NavigationCommand
    data class OpenTopLevelRoute(val route: TopLevelRoute) : NavigationCommand
    data object NavigateBack : NavigationCommand
}
