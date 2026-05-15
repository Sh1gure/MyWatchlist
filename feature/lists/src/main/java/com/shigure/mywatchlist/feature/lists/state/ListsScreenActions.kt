package com.shigure.mywatchlist.feature.lists.state

import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.model.MovieListId

sealed interface ListsScreenActions {
    data class OnListClick(val listId: MovieListId) : ListsScreenActions
    data object OnCreateListClick : ListsScreenActions
    data object OnDismissDialog : ListsScreenActions
    data class OnCreateListNameChange(val name: String) : ListsScreenActions
    data object OnConfirmCreateList : ListsScreenActions
    data class OnRenameListClick(val list: MovieList) : ListsScreenActions
    data class OnRenameListNameChange(val name: String) : ListsScreenActions
    data object OnConfirmRenameList : ListsScreenActions
    data class OnDeleteListClick(val list: MovieList) : ListsScreenActions
    data object OnConfirmDeleteList : ListsScreenActions
}
