package com.shigure.mywatchlist.feature.search.state

import com.shigure.mywatchlist.core.model.Movie

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data object NotConnected : SearchState
    data class Success(val results: List<Movie>, val isOffline: Boolean = false) : SearchState
    data class Error(val message: String) : SearchState
}
