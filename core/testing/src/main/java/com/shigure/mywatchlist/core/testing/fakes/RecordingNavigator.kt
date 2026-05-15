package com.shigure.mywatchlist.core.testing.fakes

import com.shigure.mywatchlist.core.model.AppNavigator
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieListId
import com.shigure.mywatchlist.core.model.TopLevelRoute

class RecordingNavigator : AppNavigator {
    val openedMovies = mutableListOf<MovieId>()
    val openedLists = mutableListOf<MovieListId>()
    val openedTopLevels = mutableListOf<TopLevelRoute>()
    var backClicks = 0

    override fun openMovie(movieId: MovieId) {
        openedMovies += movieId
    }

    override fun openList(listId: MovieListId) {
        openedLists += listId
    }

    override fun openTopLevel(screen: TopLevelRoute) {
        openedTopLevels += screen
    }

    override fun navigateBack() {
        backClicks += 1
    }
}
