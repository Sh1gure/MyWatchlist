package com.shigure.mywatchlist.feature.search

import androidx.compose.runtime.Composable
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.ui.components.MovieResultRow
import com.shigure.mywatchlist.feature.search.state.SearchScreenActions

@Composable
fun SearchResultItem(movie: Movie, onAction: (SearchScreenActions) -> Unit) {
    MovieResultRow(
        movie = movie,
        onClick = { movieId -> onAction(SearchScreenActions.OnMovieClick(movieId)) }
    )
}
