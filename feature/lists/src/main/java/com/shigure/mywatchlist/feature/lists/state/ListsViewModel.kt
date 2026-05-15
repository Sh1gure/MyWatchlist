package com.shigure.mywatchlist.feature.lists.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shigure.mywatchlist.core.domain.usecase.CreateMovieListUseCase
import com.shigure.mywatchlist.core.domain.usecase.DeleteMovieListUseCase
import com.shigure.mywatchlist.core.domain.usecase.ObserveMovieListsUseCase
import com.shigure.mywatchlist.core.domain.usecase.RenameMovieListUseCase
import com.shigure.mywatchlist.core.model.AppNavigator
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.ErrorMessages
import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.model.MovieListId
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ListsViewModel @Inject constructor(
    observeMovieListsUseCase: ObserveMovieListsUseCase,
    private val createMovieListUseCase: CreateMovieListUseCase,
    private val renameMovieListUseCase: RenameMovieListUseCase,
    private val deleteMovieListUseCase: DeleteMovieListUseCase,
    private val navigator: AppNavigator
) : ViewModel() {

    private val dialogState = MutableStateFlow<ListsDialogState>(ListsDialogState.None)

    private val contentState = observeMovieListsUseCase()
        .map { state ->
            when (state) {
                DataState.Loading -> ListsState.Loading()
                DataState.NotConnected -> ListsState.Error(ErrorMessages.NO_CONNECTION)
                is DataState.Success -> ListsState.Success(state.data, state.isOffline)
                is DataState.Error -> ListsState.Error(state.message)
            }
        }
        .catch { emit(ListsState.Error(it.message ?: ErrorMessages.UNKNOWN)) }

    val uiState: StateFlow<ListsState> = combine(
        contentState,
        dialogState
    ) { state, dialogs ->
        when (state) {
            is ListsState.Error -> state.copy(dialogState = dialogs)
            is ListsState.Loading -> state.copy(dialogState = dialogs)
            is ListsState.Success -> state.copy(dialogState = dialogs)
        }
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ListsState.Loading()
        )

    fun handleAction(action: ListsScreenActions) {
        when (action) {
            ListsScreenActions.OnConfirmCreateList -> createList()
            ListsScreenActions.OnConfirmDeleteList -> deleteList()
            ListsScreenActions.OnConfirmRenameList -> renameList()
            ListsScreenActions.OnCreateListClick -> showCreateDialog()
            ListsScreenActions.OnDismissDialog -> dismissDialog()
            is ListsScreenActions.OnCreateListNameChange -> updateCreateListName(action.name)
            is ListsScreenActions.OnDeleteListClick -> showDeleteDialog(action.list)
            is ListsScreenActions.OnListClick -> openList(action.listId)
            is ListsScreenActions.OnRenameListClick -> showRenameDialog(action.list)
            is ListsScreenActions.OnRenameListNameChange -> updateRenameListName(action.name)
        }
    }

    private fun showCreateDialog() {
        dialogState.value = ListsDialogState.Create()
    }

    private fun showRenameDialog(list: MovieList) {
        dialogState.value = ListsDialogState.Rename(list)
    }

    private fun showDeleteDialog(list: MovieList) {
        dialogState.value = ListsDialogState.Delete(list)
    }

    private fun dismissDialog() {
        dialogState.value = ListsDialogState.None
    }

    private fun updateCreateListName(name: String) {
        dialogState.update { state ->
            if (state is ListsDialogState.Create) {
                state.copy(name = name)
            } else {
                state
            }
        }
    }

    private fun updateRenameListName(name: String) {
        dialogState.update { state ->
            if (state is ListsDialogState.Rename) {
                state.copy(name = name)
            } else {
                state
            }
        }
    }

    private fun createList() {
        val state = dialogState.value as? ListsDialogState.Create ?: return
        if (state.name.isBlank()) return
        dialogState.value = ListsDialogState.None
        viewModelScope.launch {
            createMovieListUseCase(state.name)
        }
    }

    private fun renameList() {
        val state = dialogState.value as? ListsDialogState.Rename ?: return
        if (state.name.isBlank()) return
        dialogState.value = ListsDialogState.None
        viewModelScope.launch {
            renameMovieListUseCase(state.list.id, state.name)
        }
    }

    private fun deleteList() {
        val state = dialogState.value as? ListsDialogState.Delete ?: return
        dialogState.value = ListsDialogState.None
        viewModelScope.launch {
            deleteMovieListUseCase(state.list.id)
        }
    }

    private fun openList(id: MovieListId) {
        navigator.openList(id)
    }
}
