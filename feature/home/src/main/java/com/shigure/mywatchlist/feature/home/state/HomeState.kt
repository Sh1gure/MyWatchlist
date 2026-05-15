package com.shigure.mywatchlist.feature.home.state

import com.shigure.mywatchlist.core.domain.usecase.MovieCategory

sealed interface HomeState {
    data object Loading : HomeState
    data class Success(val categories: List<MovieCategory>, val isOffline: Boolean = false) :
        HomeState

    data object NotConnected : HomeState
    data class Error(val message: String) : HomeState
}
