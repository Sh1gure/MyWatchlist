package com.shigure.mywatchlist.feature.detail.state

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shigure.mywatchlist.core.domain.flow.refreshableTrigger
import com.shigure.mywatchlist.core.domain.usecase.AddMovieToListUseCase
import com.shigure.mywatchlist.core.domain.usecase.CreateMovieListUseCase
import com.shigure.mywatchlist.core.domain.usecase.ObserveMovieDetailUseCase
import com.shigure.mywatchlist.core.domain.usecase.ObserveMovieListsUseCase
import com.shigure.mywatchlist.core.domain.usecase.ObserveMovieMembershipsUseCase
import com.shigure.mywatchlist.core.domain.usecase.RemoveMovieFromListUseCase
import com.shigure.mywatchlist.core.model.AppNavigator
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.ErrorMessages
import com.shigure.mywatchlist.core.model.ListsRoute
import com.shigure.mywatchlist.core.model.MovieDetailRoute
import com.shigure.mywatchlist.core.model.MovieId
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeMovieDetailUseCase: ObserveMovieDetailUseCase,
    observeMovieListsUseCase: ObserveMovieListsUseCase,
    observeMovieMembershipsUseCase: ObserveMovieMembershipsUseCase,
    private val createMovieListUseCase: CreateMovieListUseCase,
    private val addMovieToListUseCase: AddMovieToListUseCase,
    private val removeMovieFromListUseCase: RemoveMovieFromListUseCase,
    private val navigator: AppNavigator
) : ViewModel() {

    private val movieId =
        MovieId(checkNotNull(savedStateHandle[MovieDetailRoute.MOVIE_ID_ARG]))
    private val refreshableDetail = refreshableTrigger()
    private val dialogState = MutableStateFlow(DetailDialogState())

    private val contentState = refreshableDetail
        .flatMapLatest {
            combine(
                observeMovieDetailUseCase(movieId),
                observeMovieListsUseCase(),
                observeMovieMembershipsUseCase(movieId)
            ) { movieState, listsState, selectedListIds ->
                when (movieState) {
                    DataState.Loading -> DetailState.Loading

                    DataState.NotConnected -> DetailState.Error(
                        message = ErrorMessages.NO_CONNECTION,
                        isNoConnection = true
                    )

                    is DataState.Error -> DetailState.Error(movieState.message)

                    is DataState.Success -> {
                        val lists = (listsState as? DataState.Success)?.data.orEmpty()
                        DetailState.Success(
                            movie = movieState.data,
                            lists = lists,
                            selectedListIds = selectedListIds,
                            isOffline =
                                movieState.isOffline ||
                                    ((listsState as? DataState.Success)?.isOffline == true)
                        )
                    }
                }
            }
        }
        .catch { emit(DetailState.Error(it.message ?: ErrorMessages.UNKNOWN)) }

    val uiState: StateFlow<DetailState> = combine(
        contentState,
        dialogState
    ) { state, dialogs ->
        when (state) {
            is DetailState.Success -> state.copy(dialogState = dialogs)
            else -> state
        }
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DetailState.Loading
        )

    fun handleAction(action: DetailScreenActions) {
        when (action) {
            DetailScreenActions.OnBackClick -> onBackClick()
            DetailScreenActions.OnNoConnectionClick -> onNoConnectionClick()
            DetailScreenActions.OnAddToListClick -> showListPicker()
            DetailScreenActions.OnCreateListClick -> showCreateListDialog()
            DetailScreenActions.OnDismissCreateList -> dismissCreateListDialog()
            DetailScreenActions.OnDismissListPicker -> dismissListPicker()
            DetailScreenActions.OnConfirmCreateList -> createList()
            is DetailScreenActions.OnCreateListNameChange -> updateCreateListName(action.name)
            is DetailScreenActions.OnMovieListMembershipChange -> updateMovieListMembership(action)
        }
    }

    private fun showListPicker() {
        dialogState.value = DetailDialogState(isListPickerVisible = true)
    }

    private fun dismissListPicker() {
        dialogState.value = DetailDialogState()
    }

    private fun showCreateListDialog() {
        dialogState.value = DetailDialogState(createListName = "")
    }

    private fun dismissCreateListDialog() {
        dialogState.value = DetailDialogState(isListPickerVisible = true)
    }

    private fun updateCreateListName(name: String) {
        dialogState.update { state ->
            state.copy(createListName = name)
        }
    }

    private fun createList() {
        val name = dialogState.value.createListName.orEmpty()
        if (name.isBlank()) return
        dialogState.value = DetailDialogState(isListPickerVisible = true)
        viewModelScope.launch {
            createMovieListUseCase(name)
        }
    }

    private fun updateMovieListMembership(action: DetailScreenActions.OnMovieListMembershipChange) {
        viewModelScope.launch {
            if (action.isInList) {
                addMovieToListUseCase(action.movie, action.listId)
            } else {
                removeMovieFromListUseCase(action.movie.id, action.listId)
            }
        }
    }

    private fun onBackClick() {
        navigator.navigateBack()
    }

    private fun onNoConnectionClick() {
        navigator.openTopLevel(ListsRoute)
    }
}
