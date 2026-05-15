package com.shigure.mywatchlist.feature.lists.detail.state

import com.shigure.mywatchlist.core.model.MovieCollection

sealed interface ListDetailState {
    data object Loading : ListDetailState
    data class Success(val listWithMovies: MovieCollection, val isOffline: Boolean = false) :
        ListDetailState

    data class Error(val message: String) : ListDetailState
}
