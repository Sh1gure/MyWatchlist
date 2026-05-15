package com.shigure.mywatchlist.feature.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.shigure.mywatchlist.core.domain.usecase.MovieCategory
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.ui.R
import com.shigure.mywatchlist.core.ui.components.LoadingState
import com.shigure.mywatchlist.core.ui.components.MessageState
import com.shigure.mywatchlist.core.ui.components.MyWatchlistTitle
import com.shigure.mywatchlist.core.ui.components.NoConnectionPopup
import com.shigure.mywatchlist.core.ui.components.OfflineBadge
import com.shigure.mywatchlist.core.ui.design.MyWatchlistTheme
import com.shigure.mywatchlist.feature.home.state.HomeScreenActions
import com.shigure.mywatchlist.feature.home.state.HomeState

@Composable
fun HomeScreenContent(
    uiState: HomeState,
    isRefreshing: Boolean,
    onAction: (HomeScreenActions) -> Unit
) {
    var isNoConnectionDismissed by remember(uiState) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        MyWatchlistTitle()

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { onAction(HomeScreenActions.OnRefresh) },
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (uiState) {
                    is HomeState.Loading -> RefreshableEmptyHomeState {
                        LoadingState()
                    }

                    is HomeState.Error -> RefreshableEmptyHomeState {
                        MessageState(uiState.message)
                    }

                    is HomeState.Success -> Column {
                        OfflineBadge(
                            isOffline = uiState.isOffline,
                            modifier = Modifier.fillMaxWidth()
                        )
                        HomeMovieList(uiState.categories, onAction)
                    }

                    is HomeState.NotConnected -> RefreshableEmptyHomeState {
                        MessageState(stringResource(R.string.home_no_connection_lb))
                    }
                }

                if (uiState is HomeState.NotConnected && !isNoConnectionDismissed) {
                    NoConnectionPopup(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        onDismiss = { isNoConnectionDismissed = true },
                        actionLabel = stringResource(R.string.home_open_lists_btn),
                        onActionClick = { onAction(HomeScreenActions.OnNoConnectionClick) }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MyWatchlistTheme {
        HomeScreenContent(
            uiState = HomeState.Success(
                categories = listOf(
                    MovieCategory(
                        genre = "Action",
                        movies = listOf(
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
                        )
                    )
                ),
                isOffline = false
            ),
            isRefreshing = false,
            onAction = {}
        )
    }
}
