package com.shigure.mywatchlist.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface AppRoute

sealed interface TopLevelRoute : AppRoute

@Serializable
@SerialName("home")
data object HomeRoute : TopLevelRoute

@Serializable
@SerialName("search")
data object SearchRoute : TopLevelRoute

@Serializable
@SerialName("lists")
data object ListsRoute : TopLevelRoute

@Serializable
@SerialName("movie_detail")
data class MovieDetailRoute(val movieId: String) : AppRoute {
    companion object {
        const val MOVIE_ID_ARG = "movieId"
    }
}

@Serializable
@SerialName("list_detail")
data class ListDetailRoute(val listId: String) : AppRoute {
    companion object {
        const val LIST_ID_ARG = "listId"
    }
}
