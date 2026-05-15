package com.shigure.mywatchlist.feature.lists.state

import com.shigure.mywatchlist.core.domain.usecase.CreateMovieListUseCase
import com.shigure.mywatchlist.core.domain.usecase.DeleteMovieListUseCase
import com.shigure.mywatchlist.core.domain.usecase.ObserveMovieListsUseCase
import com.shigure.mywatchlist.core.domain.usecase.RenameMovieListUseCase
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.model.MovieListId
import com.shigure.mywatchlist.core.testing.fakes.FakeMovieListRepository
import com.shigure.mywatchlist.core.testing.fakes.MainDispatcherRule
import com.shigure.mywatchlist.core.testing.fakes.RecordingNavigator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeMovieListRepository()
    private val navigator = RecordingNavigator()

    @Test
    fun `uiState maps observed lists`() = runTest(mainDispatcherRule.testDispatcher) {
        val lists = listOf(MovieList(MovieListId("watchlist"), "Watchlist", movieCount = 2))
        repository.listsState.value = DataState.Success(lists, isOffline = true)
        val viewModel = viewModel()

        val result = viewModel.uiState.first { it is ListsState.Success }

        assertEquals(ListsState.Success(lists, isOffline = true), result)
    }

    @Test
    fun `actions mutate lists and open selected list`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        val listId = MovieListId("favorites")
        val viewModel = viewModel()

        viewModel.handleAction(ListsScreenActions.OnListClick(listId))
        runCurrent()

        assertEquals(listOf(listId), navigator.openedLists)
    }

    @Test
    fun `create dialog opens dismisses types and confirms`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect() }
        runCurrent()

        viewModel.handleAction(ListsScreenActions.OnCreateListClick)
        runCurrent()

        assertEquals(ListsDialogState.Create(), viewModel.dialogState())

        viewModel.handleAction(ListsScreenActions.OnCreateListNameChange("  Favorites  "))
        runCurrent()

        assertEquals(ListsDialogState.Create("  Favorites  "), viewModel.dialogState())

        viewModel.handleAction(ListsScreenActions.OnConfirmCreateList)
        runCurrent()

        assertEquals(listOf("  Favorites  "), repository.createdNames)
        assertEquals(ListsDialogState.None, viewModel.dialogState())
    }

    @Test
    fun `create dialog ignores blank name`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect() }
        runCurrent()

        viewModel.handleAction(ListsScreenActions.OnCreateListClick)
        viewModel.handleAction(ListsScreenActions.OnCreateListNameChange("   "))
        viewModel.handleAction(ListsScreenActions.OnConfirmCreateList)
        runCurrent()

        assertEquals(emptyList<String>(), repository.createdNames)
        assertEquals(ListsDialogState.Create("   "), viewModel.dialogState())

        viewModel.handleAction(ListsScreenActions.OnDismissDialog)
        runCurrent()

        assertEquals(ListsDialogState.None, viewModel.dialogState())
    }

    @Test
    fun `rename dialog opens dismisses types and confirms`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        val list = MovieList(MovieListId("favorites"), "Favorites", movieCount = 3)
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect() }
        runCurrent()

        viewModel.handleAction(ListsScreenActions.OnRenameListClick(list))
        runCurrent()

        assertEquals(ListsDialogState.Rename(list), viewModel.dialogState())

        viewModel.handleAction(ListsScreenActions.OnRenameListNameChange("  Weekend  "))
        runCurrent()

        assertEquals(ListsDialogState.Rename(list, "  Weekend  "), viewModel.dialogState())

        viewModel.handleAction(ListsScreenActions.OnConfirmRenameList)
        runCurrent()

        assertEquals(listOf(list.id to "  Weekend  "), repository.renamedLists)
        assertEquals(ListsDialogState.None, viewModel.dialogState())
    }

    @Test
    fun `rename dialog ignores blank name`() = runTest(mainDispatcherRule.testDispatcher) {
        val list = MovieList(MovieListId("favorites"), "Favorites", movieCount = 3)
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect() }
        runCurrent()

        viewModel.handleAction(ListsScreenActions.OnRenameListClick(list))
        viewModel.handleAction(ListsScreenActions.OnRenameListNameChange("  "))
        viewModel.handleAction(ListsScreenActions.OnConfirmRenameList)
        runCurrent()

        assertEquals(emptyList<Pair<MovieListId, String>>(), repository.renamedLists)
        assertEquals(ListsDialogState.Rename(list, "  "), viewModel.dialogState())

        viewModel.handleAction(ListsScreenActions.OnDismissDialog)
        runCurrent()

        assertEquals(ListsDialogState.None, viewModel.dialogState())
    }

    @Test
    fun `delete dialog opens dismisses and confirms`() = runTest(
        mainDispatcherRule.testDispatcher
    ) {
        val list = MovieList(MovieListId("favorites"), "Favorites", movieCount = 3)
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.uiState.collect() }
        runCurrent()

        viewModel.handleAction(ListsScreenActions.OnDeleteListClick(list))
        runCurrent()

        assertEquals(ListsDialogState.Delete(list), viewModel.dialogState())

        viewModel.handleAction(ListsScreenActions.OnDismissDialog)
        runCurrent()

        assertEquals(ListsDialogState.None, viewModel.dialogState())

        viewModel.handleAction(ListsScreenActions.OnDeleteListClick(list))
        viewModel.handleAction(ListsScreenActions.OnConfirmDeleteList)
        runCurrent()

        assertEquals(listOf(list.id), repository.deletedLists)
        assertEquals(ListsDialogState.None, viewModel.dialogState())
    }

    private fun viewModel(): ListsViewModel {
        if (repository.listsState.value == DataState.Loading) {
            repository.listsState.value = DataState.Success(emptyList())
        }
        return ListsViewModel(
            observeMovieListsUseCase = ObserveMovieListsUseCase(repository),
            createMovieListUseCase = CreateMovieListUseCase(repository),
            renameMovieListUseCase = RenameMovieListUseCase(repository),
            deleteMovieListUseCase = DeleteMovieListUseCase(repository),
            navigator = navigator
        )
    }

    private suspend fun ListsViewModel.dialogState(): ListsDialogState =
        uiState.first { it !is ListsState.Loading }.dialogState
}
