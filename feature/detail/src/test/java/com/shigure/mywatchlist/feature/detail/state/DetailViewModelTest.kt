package com.shigure.mywatchlist.feature.detail.state

import androidx.lifecycle.SavedStateHandle
import com.shigure.mywatchlist.core.domain.usecase.AddMovieToListUseCase
import com.shigure.mywatchlist.core.domain.usecase.CreateMovieListUseCase
import com.shigure.mywatchlist.core.domain.usecase.ObserveMovieDetailUseCase
import com.shigure.mywatchlist.core.domain.usecase.ObserveMovieListsUseCase
import com.shigure.mywatchlist.core.domain.usecase.ObserveMovieMembershipsUseCase
import com.shigure.mywatchlist.core.domain.usecase.RemoveMovieFromListUseCase
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.ErrorMessages
import com.shigure.mywatchlist.core.model.ListsRoute
import com.shigure.mywatchlist.core.model.MovieDetailRoute
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.model.MovieListId
import com.shigure.mywatchlist.core.testing.fakes.FakeMovieListRepository
import com.shigure.mywatchlist.core.testing.fakes.FakeMovieRepository
import com.shigure.mywatchlist.core.testing.fakes.MainDispatcherRule
import com.shigure.mywatchlist.core.testing.fakes.RecordingNavigator
import com.shigure.mywatchlist.core.testing.fakes.testMovie
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val movieRepository = FakeMovieRepository()
    private val listRepository = FakeMovieListRepository()
    private val navigator = RecordingNavigator()

    @Test
    fun `uiState combines movie lists and selected memberships`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        val movieId = MovieId("movie-1")
        val movie = testMovie(movieId.value)
        val listId = MovieListId("watchlist")
        val movieList = MovieList(listId, "Watchlist", movieCount = 1)
        movieRepository.movieState.value = DataState.Success(movie)
        listRepository.listsState.value = DataState.Success(listOf(movieList), isOffline = true)
        listRepository.membershipState.value = setOf(listId)
        val viewModel = viewModel(movieId)

        val result = viewModel.uiState.first { it is DetailState.Success } as DetailState.Success

        assertEquals(listOf(movieId), movieRepository.observedMovieIds)
        assertEquals(movie, result.movie)
        assertEquals(listOf(movieList), result.lists)
        assertEquals(setOf(listId), result.selectedListIds)
        assertTrue(result.isOffline)
    }

    @Test
    fun `uiState maps no connection to no connection error`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        movieRepository.movieState.value = DataState.NotConnected
        val viewModel = viewModel(MovieId("offline"))

        val result = viewModel.uiState.first { it is DetailState.Error }

        assertEquals(
            DetailState.Error(
                message = ErrorMessages.NO_CONNECTION,
                isNoConnection = true
            ),
            result
        )
    }

    @Test
    fun `uiState maps movie error`() = runTest(mainDispatcherRule.testDispatcher) {
        movieRepository.movieState.value = DataState.Error("Movie failed")
        val viewModel = viewModel(MovieId("broken"))

        val result = viewModel.uiState.first { it is DetailState.Error }

        assertEquals(DetailState.Error("Movie failed"), result)
    }

    @Test
    fun `actions create lists update memberships and navigate`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        val movie = testMovie()
        val listId = MovieListId("favorites")
        val viewModel = viewModel(movie.id)

        viewModel.handleAction(
            DetailScreenActions.OnMovieListMembershipChange(
                movie = movie,
                listId = listId,
                isInList = true
            )
        )
        viewModel.handleAction(
            DetailScreenActions.OnMovieListMembershipChange(
                movie = movie,
                listId = listId,
                isInList = false
            )
        )
        viewModel.handleAction(DetailScreenActions.OnNoConnectionClick)
        viewModel.handleAction(DetailScreenActions.OnBackClick)
        runCurrent()

        assertEquals(listOf(movie to listId), listRepository.addedMovies)
        assertEquals(listOf(movie.id to listId), listRepository.removedMovies)
        assertEquals(listOf(ListsRoute), navigator.openedTopLevels)
        assertEquals(1, navigator.backClicks)
    }

    @Test
    fun `list picker opens and dismisses from state`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        movieRepository.movieState.value = DataState.Success(testMovie())
        listRepository.listsState.value = DataState.Success(emptyList())
        val viewModel = viewModel(MovieId("movie-1"))
        viewModel.successState()

        viewModel.handleAction(DetailScreenActions.OnAddToListClick)
        runCurrent()

        val opened = viewModel.successState()
        assertEquals(
            DetailDialogState(isListPickerVisible = true),
            opened.dialogState
        )

        viewModel.handleAction(DetailScreenActions.OnDismissListPicker)
        runCurrent()

        val dismissed = viewModel.successState()
        assertEquals(DetailDialogState(), dismissed.dialogState)
    }

    @Test
    fun `create list from picker flow is state driven`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        movieRepository.movieState.value = DataState.Success(testMovie())
        listRepository.listsState.value = DataState.Success(emptyList())
        val viewModel = viewModel(MovieId("movie-1"))
        viewModel.successState()

        viewModel.handleAction(DetailScreenActions.OnAddToListClick)
        viewModel.handleAction(DetailScreenActions.OnCreateListClick)
        runCurrent()

        assertEquals(
            DetailDialogState(createListName = ""),
            viewModel.successState().dialogState
        )

        viewModel.handleAction(DetailScreenActions.OnCreateListNameChange("  Favorites  "))
        viewModel.handleAction(DetailScreenActions.OnConfirmCreateList)
        runCurrent()

        assertEquals(listOf("  Favorites  "), listRepository.createdNames)
        assertEquals(
            DetailDialogState(isListPickerVisible = true),
            viewModel.successState().dialogState
        )
    }

    @Test
    fun `create list dialog dismiss returns to picker and blank confirm is ignored`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        movieRepository.movieState.value = DataState.Success(testMovie())
        listRepository.listsState.value = DataState.Success(emptyList())
        val viewModel = viewModel(MovieId("movie-1"))
        viewModel.successState()

        viewModel.handleAction(DetailScreenActions.OnCreateListClick)
        viewModel.handleAction(DetailScreenActions.OnConfirmCreateList)
        runCurrent()

        assertEquals(emptyList<String>(), listRepository.createdNames)

        viewModel.handleAction(DetailScreenActions.OnDismissCreateList)
        runCurrent()

        assertEquals(
            DetailDialogState(isListPickerVisible = true),
            viewModel.successState().dialogState
        )
    }

    private fun viewModel(movieId: MovieId) = DetailViewModel(
        savedStateHandle = SavedStateHandle(mapOf(MovieDetailRoute.MOVIE_ID_ARG to movieId.value)),
        observeMovieDetailUseCase = ObserveMovieDetailUseCase(movieRepository),
        observeMovieListsUseCase = ObserveMovieListsUseCase(listRepository),
        observeMovieMembershipsUseCase = ObserveMovieMembershipsUseCase(listRepository),
        createMovieListUseCase = CreateMovieListUseCase(listRepository),
        addMovieToListUseCase = AddMovieToListUseCase(listRepository),
        removeMovieFromListUseCase = RemoveMovieFromListUseCase(listRepository),
        navigator = navigator
    )

    private suspend fun DetailViewModel.successState(): DetailState.Success =
        uiState.first { it is DetailState.Success } as DetailState.Success
}
