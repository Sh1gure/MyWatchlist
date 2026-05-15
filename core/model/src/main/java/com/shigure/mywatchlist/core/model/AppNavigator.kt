package com.shigure.mywatchlist.core.model

interface AppNavigator {
    fun openMovie(movieId: MovieId)

    fun openList(listId: MovieListId)

    fun openTopLevel(screen: TopLevelRoute)

    fun navigateBack()
}
