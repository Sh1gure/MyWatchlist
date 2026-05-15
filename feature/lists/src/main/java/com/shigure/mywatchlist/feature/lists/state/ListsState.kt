package com.shigure.mywatchlist.feature.lists.state

import com.shigure.mywatchlist.core.model.MovieList

sealed interface ListsState {
    val dialogState: ListsDialogState

    data class Loading(override val dialogState: ListsDialogState = ListsDialogState.None) :
        ListsState

    data class Success(
        val lists: List<MovieList>,
        val isOffline: Boolean = false,
        override val dialogState: ListsDialogState = ListsDialogState.None
    ) : ListsState

    data class Error(
        val message: String,
        override val dialogState: ListsDialogState = ListsDialogState.None
    ) : ListsState
}

sealed interface ListsDialogState {
    data object None : ListsDialogState
    data class Create(val name: String = "") : ListsDialogState
    data class Rename(val list: MovieList, val name: String = list.name) : ListsDialogState
    data class Delete(val list: MovieList) : ListsDialogState
}
