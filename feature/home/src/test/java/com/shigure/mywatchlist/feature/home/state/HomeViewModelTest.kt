package com.shigure.mywatchlist.feature.home.state

import com.shigure.mywatchlist.core.domain.usecase.GetGroupedMoviesUseCase
import com.shigure.mywatchlist.core.domain.usecase.MovieCategory
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.ListsRoute
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.testing.fakes.FakeMovieRepository
import com.shigure.mywatchlist.core.testing.fakes.MainDispatcherRule
import com.shigure.mywatchlist.core.testing.fakes.RecordingNavigator
import com.shigure.mywatchlist.core.testing.fakes.testMovie
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val movieRepository = FakeMovieRepository()
    private val navigator = RecordingNavigator()

    @Test
    fun `uiState maps movies into sorted categories`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        val actionMovie = testMovie("action", genres = listOf("Drama", "Action"))
        val comedyMovie = testMovie("comedy", genres = listOf("Comedy"))
        movieRepository.moviesState.value = DataState.Success(
            data = listOf(actionMovie, comedyMovie),
            isOffline = true
        )
        val viewModel = viewModel()

        val result = viewModel.uiState.first { it is HomeState.Success }

        assertEquals(
            HomeState.Success(
                categories = listOf(
                    MovieCategory("Action", listOf(actionMovie)),
                    MovieCategory("Comedy", listOf(comedyMovie)),
                    MovieCategory("Drama", listOf(actionMovie))
                ),
                isOffline = true
            ),
            result
        )
    }

    @Test
    fun `uiState maps no connection`() = runTest(mainDispatcherRule.testDispatcher) {
        movieRepository.moviesState.value = DataState.NotConnected
        val viewModel = viewModel()

        val result = viewModel.uiState.first { it is HomeState.NotConnected }

        assertEquals(HomeState.NotConnected, result)
    }

    @Test
    fun `refresh keeps refreshing until data arrives`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        val viewModel = viewModel()
        val collectJob = launch { viewModel.uiState.collect { } }
        runCurrent()

        viewModel.handleAction(HomeScreenActions.OnRefresh)

        assertTrue(viewModel.isRefreshing.value)
        movieRepository.moviesState.value = DataState.Success(listOf(testMovie("refreshed")))
        runCurrent()
        assertFalse(viewModel.isRefreshing.value)
        collectJob.cancel()
    }

    @Test
    fun `navigation actions are delegated`() {
        val movieId = MovieId("movie-42")
        val viewModel = viewModel()

        viewModel.handleAction(HomeScreenActions.OnMovieClick(movieId))
        viewModel.handleAction(HomeScreenActions.OnNoConnectionClick)

        assertEquals(listOf(movieId), navigator.openedMovies)
        assertEquals(listOf(ListsRoute), navigator.openedTopLevels)
    }

    private fun viewModel() = HomeViewModel(
        getGroupedMoviesUseCase = GetGroupedMoviesUseCase(
            repository = movieRepository,
            defaultDispatcher = mainDispatcherRule.testDispatcher
        ),
        navigator = navigator
    )
}
