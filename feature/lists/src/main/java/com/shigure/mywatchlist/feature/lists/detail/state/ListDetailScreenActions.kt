package com.shigure.mywatchlist.feature.lists.detail.state

import com.shigure.mywatchlist.core.model.MovieId

sealed interface ListDetailScreenActions {
    data class OnMovieClick(val movieId: MovieId) : ListDetailScreenActions
    data object OnBackClick : ListDetailScreenActions
}
