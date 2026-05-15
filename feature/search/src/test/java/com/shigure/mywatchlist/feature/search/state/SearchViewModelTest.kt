package com.shigure.mywatchlist.feature.search.state

import app.cash.turbine.test
import com.shigure.mywatchlist.core.domain.usecase.SearchMoviesUseCase
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.ListsRoute
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.testing.fakes.FakeMovieRepository
import com.shigure.mywatchlist.core.testing.fakes.MainDispatcherRule
import com.shigure.mywatchlist.core.testing.fakes.RecordingNavigator
import com.shigure.mywatchlist.core.testing.fakes.testMovie
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val movieRepository = FakeMovieRepository()
    private val navigator = RecordingNavigator()

    @Test
    fun `query change searches after debounce and maps success`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        val movie = testMovie()
        movieRepository.searchResult = flowOf(DataState.Success(listOf(movie), isOffline = true))
        val viewModel = viewModel()
        lateinit var result: SearchState.Success

        val collectJob = launch {
            result = viewModel.uiState.first { it is SearchState.Success } as SearchState.Success
        }
        runCurrent()

        viewModel.handleAction(SearchScreenActions.OnQueryChange("matrix"))
        advanceTimeBy(499)
        assertEquals(emptyList<String>(), movieRepository.searchQueries)

        advanceTimeBy(1)
        runCurrent()

        assertEquals(listOf("matrix"), movieRepository.searchQueries)
        assertEquals(SearchState.Success(listOf(movie), isOffline = true), result)
        collectJob.cancel()
    }

    @Test
    fun `blank query stays idle and does not search`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertEquals(SearchState.Idle, awaitItem())

            viewModel.handleAction(SearchScreenActions.OnQueryChange(" "))
            advanceTimeBy(500)
            runCurrent()

            expectNoEvents()
            assertEquals(emptyList<String>(), movieRepository.searchQueries)
        }
    }

    @Test
    fun `uiState maps no connection`() = runTest(mainDispatcherRule.testDispatcher) {
        movieRepository.searchResult = flowOf(DataState.NotConnected)
        val viewModel = viewModel()

        viewModel.handleAction(SearchScreenActions.OnQueryChange("matrix"))
        advanceTimeBy(500)
        runCurrent()
        val result = viewModel.uiState.first { it is SearchState.NotConnected }

        assertEquals(SearchState.NotConnected, result)
    }

    @Test
    fun `uiState maps error`() = runTest(mainDispatcherRule.testDispatcher) {
        movieRepository.searchResult = flowOf(DataState.Error("Search failed"))
        val viewModel = viewModel()

        viewModel.handleAction(SearchScreenActions.OnQueryChange("matrix"))
        advanceTimeBy(500)
        runCurrent()
        val result = viewModel.uiState.first { it is SearchState.Error }

        assertEquals(SearchState.Error("Search failed"), result)
    }

    @Test
    fun `uiState emits idle loading and success in order`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        val movie = testMovie()
        movieRepository.searchResult = flow {
            emit(DataState.Loading)
            delay(1)
            emit(DataState.Success(listOf(movie)))
        }
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertEquals(SearchState.Idle, awaitItem())

            viewModel.handleAction(SearchScreenActions.OnQueryChange("matrix"))
            advanceTimeBy(500)
            assertEquals(SearchState.Loading, awaitItem())

            advanceTimeBy(1)
            assertEquals(SearchState.Success(listOf(movie)), awaitItem())
        }
    }

    @Test
    fun `navigation actions are delegated`() {
        val viewModel = viewModel()
        val movieId = MovieId("movie-42")

        viewModel.handleAction(SearchScreenActions.OnMovieClick(movieId))
        viewModel.handleAction(SearchScreenActions.OnNoConnectionClick)
        viewModel.handleAction(SearchScreenActions.OnBackClick)

        assertEquals(listOf(movieId), navigator.openedMovies)
        assertEquals(listOf(ListsRoute), navigator.openedTopLevels)
        assertEquals(1, navigator.backClicks)
    }

    private fun viewModel() = SearchViewModel(
        searchMoviesUseCase = SearchMoviesUseCase(movieRepository),
        navigator = navigator
    )
}
