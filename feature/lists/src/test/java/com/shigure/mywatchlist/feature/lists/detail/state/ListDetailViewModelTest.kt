package com.shigure.mywatchlist.feature.lists.detail.state

import androidx.lifecycle.SavedStateHandle
import com.shigure.mywatchlist.core.domain.usecase.ObserveMovieListUseCase
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.ListDetailRoute
import com.shigure.mywatchlist.core.model.MovieCollection
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.model.MovieListId
import com.shigure.mywatchlist.core.testing.fakes.FakeMovieListRepository
import com.shigure.mywatchlist.core.testing.fakes.MainDispatcherRule
import com.shigure.mywatchlist.core.testing.fakes.RecordingNavigator
import com.shigure.mywatchlist.core.testing.fakes.testMovie
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeMovieListRepository()
    private val navigator = RecordingNavigator()

    @Test
    fun `uiState uses saved list id and maps observed list`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        val listId = MovieListId("favorites")
        val collection = MovieCollection(
            list = MovieList(listId, "Favorites", movieCount = 1),
            movies = listOf(testMovie())
        )
        repository.listState.value = DataState.Success(collection, isOffline = true)
        val viewModel = viewModel(listId)

        val result = viewModel.uiState.first {
            it is ListDetailState.Success
        } as ListDetailState.Success

        assertEquals(listOf(listId), repository.observedListIds)
        assertEquals(ListDetailState.Success(collection, isOffline = true), result)
    }

    @Test
    fun `navigation actions are delegated`() {
        val movieId = MovieId("movie-42")
        val viewModel = viewModel(MovieListId("favorites"))

        viewModel.handleAction(ListDetailScreenActions.OnMovieClick(movieId))
        viewModel.handleAction(ListDetailScreenActions.OnBackClick)

        assertEquals(listOf(movieId), navigator.openedMovies)
        assertEquals(1, navigator.backClicks)
    }

    private fun viewModel(listId: MovieListId) = ListDetailViewModel(
        savedStateHandle = SavedStateHandle(mapOf(ListDetailRoute.LIST_ID_ARG to listId.value)),
        observeMovieListUseCase = ObserveMovieListUseCase(repository),
        navigator = navigator
    )
}
