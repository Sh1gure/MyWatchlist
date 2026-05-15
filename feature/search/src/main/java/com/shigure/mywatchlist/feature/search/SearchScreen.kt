package com.shigure.mywatchlist.feature.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.ui.R
import com.shigure.mywatchlist.core.ui.components.LoadingState
import com.shigure.mywatchlist.core.ui.components.MessageState
import com.shigure.mywatchlist.core.ui.components.NoConnectionPopup
import com.shigure.mywatchlist.core.ui.components.OfflineBadge
import com.shigure.mywatchlist.core.ui.design.MyWatchlistTheme
import com.shigure.mywatchlist.feature.search.state.SearchScreenActions
import com.shigure.mywatchlist.feature.search.state.SearchState
import com.shigure.mywatchlist.feature.search.state.SearchViewModel

@Composable
fun SearchScreen(viewModel: SearchViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    SearchScreenContent(
        uiState = uiState,
        searchQuery = searchQuery,
        onAction = viewModel::handleAction
    )
}

@Composable
fun SearchScreenContent(
    uiState: SearchState,
    searchQuery: String,
    onAction: (SearchScreenActions) -> Unit
) {
    var isNoConnectionDismissed by remember(uiState) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onAction(SearchScreenActions.OnBackClick) }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.search_back_cd)
                )
            }
            TextField(
                value = searchQuery,
                onValueChange = { onAction(SearchScreenActions.OnQueryChange(it)) },
                placeholder = { Text(stringResource(R.string.search_query_hint)) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onAction(SearchScreenActions.OnQueryChange("")) }
                        ) {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription = stringResource(R.string.search_clear_cd)
                            )
                        }
                    }
                }
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (uiState) {
                is SearchState.Idle -> MessageState(
                    stringResource(R.string.search_start_searching_lb)
                )

                is SearchState.Loading -> LoadingState()

                is SearchState.NotConnected -> MessageState(
                    stringResource(R.string.search_no_connection_lb)
                )

                is SearchState.Error -> MessageState(uiState.message)

                is SearchState.Success -> Column {
                    OfflineBadge(uiState.isOffline, Modifier.fillMaxWidth())
                    SearchResultsList(uiState.results, onAction)
                }
            }

            if (uiState is SearchState.NotConnected && !isNoConnectionDismissed) {
                NoConnectionPopup(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    onDismiss = { isNoConnectionDismissed = true },
                    actionLabel = stringResource(R.string.search_open_lists_btn),
                    onActionClick = { onAction(SearchScreenActions.OnNoConnectionClick) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SearchScreenPreview() {
    MyWatchlistTheme {
        SearchScreenContent(
            uiState = SearchState.Success(
                results = listOf(
                    Movie(
                        id = MovieId("1"),
                        title = "Movie 1",
                        poster = "",
                        backdrop = "",
                        genres = listOf("Action"),
                        imdbRating = 8.5,
                        overview = "Overview",
                        releasedOn = "2024",
                        director = "Director",
                        cast = listOf("Actor"),
                        classification = "13+",
                        length = "2h"
                    )
                ),
                isOffline = false
            ),
            searchQuery = "Movie",
            onAction = {}
        )
    }
}
