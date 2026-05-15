package com.shigure.mywatchlist.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector
import com.shigure.mywatchlist.core.model.HomeRoute
import com.shigure.mywatchlist.core.model.ListsRoute
import com.shigure.mywatchlist.core.model.SearchRoute
import com.shigure.mywatchlist.core.model.TopLevelRoute
import com.shigure.mywatchlist.core.ui.R

sealed class AppTab(
    val topLevelRoute: TopLevelRoute,
    @param:StringRes val labelResId: Int,
    val icon: ImageVector
) {
    data object Home : AppTab(
        HomeRoute,
        R.string.common_nav_home_lb,
        Icons.Default.Home
    )

    data object Search : AppTab(
        SearchRoute,
        R.string.common_nav_search_lb,
        Icons.Default.Search
    )

    data object Lists : AppTab(
        ListsRoute,
        R.string.common_nav_lists_lb,
        Icons.AutoMirrored.Filled.List
    )
}

val AppTopLevelTabs = listOf(
    AppTab.Home,
    AppTab.Search,
    AppTab.Lists
)
