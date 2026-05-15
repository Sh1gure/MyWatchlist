package com.shigure.mywatchlist.feature.home.state

import com.shigure.mywatchlist.core.model.MovieId

sealed interface HomeScreenActions {
    data class OnMovieClick(val movieId: MovieId) : HomeScreenActions
    data object OnNoConnectionClick : HomeScreenActions
    data object OnRefresh : HomeScreenActions
}
