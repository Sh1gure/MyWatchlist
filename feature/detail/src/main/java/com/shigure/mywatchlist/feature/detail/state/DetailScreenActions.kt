package com.shigure.mywatchlist.feature.detail.state

import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieListId

sealed interface DetailScreenActions {
    data object OnBackClick : DetailScreenActions
    data object OnNoConnectionClick : DetailScreenActions
    data object OnAddToListClick : DetailScreenActions
    data object OnDismissListPicker : DetailScreenActions
    data object OnCreateListClick : DetailScreenActions
    data object OnDismissCreateList : DetailScreenActions
    data class OnCreateListNameChange(val name: String) : DetailScreenActions
    data object OnConfirmCreateList : DetailScreenActions
    data class OnMovieListMembershipChange(
        val movie: Movie,
        val listId: MovieListId,
        val isInList: Boolean
    ) : DetailScreenActions
}
