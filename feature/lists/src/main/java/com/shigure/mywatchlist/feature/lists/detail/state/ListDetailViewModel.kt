package com.shigure.mywatchlist.feature.lists.detail.state

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shigure.mywatchlist.core.domain.flow.refreshableTrigger
import com.shigure.mywatchlist.core.domain.usecase.ObserveMovieListUseCase
import com.shigure.mywatchlist.core.model.AppNavigator
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.ErrorMessages
import com.shigure.mywatchlist.core.model.ListDetailRoute
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieListId
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ListDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeMovieListUseCase: ObserveMovieListUseCase,
    private val navigator: AppNavigator
) : ViewModel() {

    private val listId =
        MovieListId(checkNotNull(savedStateHandle[ListDetailRoute.LIST_ID_ARG]))
    private val refreshableListDetail = refreshableTrigger()

    val uiState: StateFlow<ListDetailState> = refreshableListDetail
        .flatMapLatest { observeMovieListUseCase(listId) }
        .map { state ->
            when (state) {
                DataState.Loading -> ListDetailState.Loading
                DataState.NotConnected -> ListDetailState.Error(ErrorMessages.NO_CONNECTION)
                is DataState.Success -> ListDetailState.Success(state.data, state.isOffline)
                is DataState.Error -> ListDetailState.Error(state.message)
            }
        }
        .catch { emit(ListDetailState.Error(it.message ?: ErrorMessages.UNKNOWN)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ListDetailState.Loading
        )

    fun handleAction(action: ListDetailScreenActions) {
        when (action) {
            ListDetailScreenActions.OnBackClick -> onBackClick()
            is ListDetailScreenActions.OnMovieClick -> onMovieClick(action.movieId)
        }
    }

    private fun onMovieClick(movieId: MovieId) {
        navigator.openMovie(movieId)
    }

    private fun onBackClick() {
        navigator.navigateBack()
    }
}
