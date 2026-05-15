package com.shigure.mywatchlist.feature.detail.state

import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.model.MovieListId

sealed interface DetailState {
    data object Loading : DetailState
    data class Success(
        val movie: Movie,
        val lists: List<MovieList>,
        val selectedListIds: Set<MovieListId>,
        val isOffline: Boolean = false,
        val dialogState: DetailDialogState = DetailDialogState()
    ) : DetailState

    data class Error(val message: String, val isNoConnection: Boolean = false) : DetailState
}

data class DetailDialogState(
    val isListPickerVisible: Boolean = false,
    val createListName: String? = null
) {
    val isCreateListVisible: Boolean
        get() = createListName != null
}
