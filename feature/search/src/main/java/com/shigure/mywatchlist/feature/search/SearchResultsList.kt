package com.shigure.mywatchlist.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.ui.R
import com.shigure.mywatchlist.core.ui.components.MessageState
import com.shigure.mywatchlist.feature.search.state.SearchScreenActions

@Composable
fun SearchResultsList(movies: List<Movie>, onAction: (SearchScreenActions) -> Unit) {
    if (movies.isEmpty()) {
        MessageState(stringResource(R.string.search_empty_results_lb))
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(
                items = movies,
                key = { movie -> movie.id.value },
                contentType = { "movie-result" }
            ) { movie ->
                SearchResultItem(movie, onAction)
            }
        }
    }
}
