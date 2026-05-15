package com.shigure.mywatchlist.feature.search.state

import com.shigure.mywatchlist.core.model.MovieId

sealed interface SearchScreenActions {
    data class OnQueryChange(val query: String) : SearchScreenActions
    data class OnMovieClick(val movieId: MovieId) : SearchScreenActions
    data object OnBackClick : SearchScreenActions
    data object OnNoConnectionClick : SearchScreenActions
}
