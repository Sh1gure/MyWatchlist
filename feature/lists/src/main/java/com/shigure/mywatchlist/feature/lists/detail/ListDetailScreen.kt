package com.shigure.mywatchlist.feature.lists.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shigure.mywatchlist.core.ui.R
import com.shigure.mywatchlist.core.ui.components.LoadingState
import com.shigure.mywatchlist.core.ui.components.MessageState
import com.shigure.mywatchlist.core.ui.components.MovieResultRow
import com.shigure.mywatchlist.core.ui.components.MyWatchlistTitle
import com.shigure.mywatchlist.core.ui.components.OfflineBadge
import com.shigure.mywatchlist.feature.lists.detail.state.ListDetailScreenActions
import com.shigure.mywatchlist.feature.lists.detail.state.ListDetailState
import com.shigure.mywatchlist.feature.lists.detail.state.ListDetailViewModel

@Composable
fun ListDetailScreen(viewModel: ListDetailViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ListDetailScreenContent(
        uiState = uiState,
        onAction = viewModel::handleAction
    )
}

@Composable
fun ListDetailScreenContent(uiState: ListDetailState, onAction: (ListDetailScreenActions) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            MyWatchlistTitle()
            IconButton(
                onClick = { onAction(ListDetailScreenActions.OnBackClick) },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.list_detail_back_cd)
                )
            }
        }

        when (val state = uiState) {
            ListDetailState.Loading -> LoadingState()

            is ListDetailState.Error -> MessageState(state.message)

            is ListDetailState.Success -> {
                Text(
                    text = state.listWithMovies.list.name,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                OfflineBadge(state.isOffline, Modifier.fillMaxWidth())
                if (state.listWithMovies.movies.isEmpty()) {
                    MessageState(stringResource(R.string.list_detail_empty_movies_lb))
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(
                            items = state.listWithMovies.movies,
                            key = { movie -> movie.id.value },
                            contentType = { "movie-result" }
                        ) { movie ->
                            MovieResultRow(
                                movie = movie,
                                onClick = { movieId ->
                                    onAction(ListDetailScreenActions.OnMovieClick(movieId))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
