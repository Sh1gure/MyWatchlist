package com.shigure.mywatchlist.feature.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.model.MovieListId
import com.shigure.mywatchlist.core.ui.R
import com.shigure.mywatchlist.core.ui.components.LoadingState
import com.shigure.mywatchlist.core.ui.components.MessageState
import com.shigure.mywatchlist.core.ui.components.NoConnectionPopup
import com.shigure.mywatchlist.core.ui.design.MyWatchlistTheme
import com.shigure.mywatchlist.feature.detail.state.DetailScreenActions
import com.shigure.mywatchlist.feature.detail.state.DetailState

@Composable
fun DetailScreenContent(uiState: DetailState, onAction: (DetailScreenActions) -> Unit) {
    var isNoConnectionDismissed by remember(uiState) { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        when (uiState) {
            is DetailState.Loading -> LoadingState()

            is DetailState.Error -> MessageState(uiState.message)

            is DetailState.Success -> {
                MovieDetailContent(uiState.movie, uiState.isOffline)
            }
        }

        DetailBackButton(onAction)

        when (uiState) {
            is DetailState.Success -> {
                IconButton(
                    onClick = { onAction(DetailScreenActions.OnAddToListClick) },
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopEnd)
                        .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.PlaylistAdd,
                        contentDescription = stringResource(R.string.detail_add_to_list_cd),
                        tint = Color.White
                    )
                }

                if (uiState.dialogState.isListPickerVisible) {
                    ListPickerDialog(
                        movie = uiState.movie,
                        lists = uiState.lists,
                        selectedListIds = uiState.selectedListIds,
                        onMovieListMembershipChange = { movie, listId, isInList ->
                            onAction(
                                DetailScreenActions.OnMovieListMembershipChange(
                                    movie = movie,
                                    listId = listId,
                                    isInList = isInList
                                )
                            )
                        },
                        onCreateListClick = {
                            onAction(DetailScreenActions.OnCreateListClick)
                        },
                        onDismiss = { onAction(DetailScreenActions.OnDismissListPicker) }
                    )
                }

                val createListName = uiState.dialogState.createListName
                if (createListName != null) {
                    CreateListDialog(
                        name = createListName,
                        onNameChange = {
                            onAction(DetailScreenActions.OnCreateListNameChange(it))
                        },
                        onDismiss = {
                            onAction(DetailScreenActions.OnDismissCreateList)
                        },
                        onCreateList = {
                            onAction(DetailScreenActions.OnConfirmCreateList)
                        }
                    )
                }
            }

            else -> Unit
        }

        if (uiState is DetailState.Error && uiState.isNoConnection && !isNoConnectionDismissed) {
            NoConnectionPopup(
                modifier = Modifier.align(Alignment.BottomCenter),
                onDismiss = { isNoConnectionDismissed = true },
                actionLabel = stringResource(R.string.detail_open_lists_btn),
                onActionClick = { onAction(DetailScreenActions.OnNoConnectionClick) }
            )
        }
    }
}

@Composable
private fun BoxScope.DetailBackButton(onAction: (DetailScreenActions) -> Unit) {
    IconButton(
        onClick = { onAction(DetailScreenActions.OnBackClick) },
        modifier = Modifier
            .padding(16.dp)
            .align(Alignment.TopStart)
            .background(Color.Black.copy(alpha = 0.3f), CircleShape)
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.detail_back_cd),
            tint = Color.White
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    MyWatchlistTheme {
        DetailScreenContent(
            uiState = DetailState.Success(
                movie = Movie(
                    id = MovieId("1"),
                    title = "The Dark Knight",
                    poster = "",
                    backdrop = "",
                    genres = listOf("Action", "Drama"),
                    imdbRating = 9.0,
                    overview = "When the menace known as the Joker wreaks havoc and chaos on the " +
                        "people of Gotham, Batman must accept one of the greatest psychological " +
                        "and physical tests of his ability to fight injustice.",
                    releasedOn = "2008-07-18T00:00:00",
                    director = "Christopher Nolan",
                    cast = listOf("Christian Bale", "Heath Ledger"),
                    classification = "13+",
                    length = "2h 32m",
                    isFavorite = true
                ),
                lists = listOf(MovieList(MovieListId("watchlist"), "Watchlist", 1)),
                selectedListIds = setOf(MovieListId("watchlist"))
            ),
            onAction = {}
        )
    }
}
