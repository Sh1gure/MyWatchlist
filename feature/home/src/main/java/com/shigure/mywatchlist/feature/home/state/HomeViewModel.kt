package com.shigure.mywatchlist.feature.home.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shigure.mywatchlist.core.domain.flow.refresh
import com.shigure.mywatchlist.core.domain.flow.refreshableTrigger
import com.shigure.mywatchlist.core.domain.usecase.GetGroupedMoviesUseCase
import com.shigure.mywatchlist.core.domain.usecase.MovieCategory
import com.shigure.mywatchlist.core.model.AppNavigator
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.ErrorMessages
import com.shigure.mywatchlist.core.model.ListsRoute
import com.shigure.mywatchlist.core.model.MovieId
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getGroupedMoviesUseCase: GetGroupedMoviesUseCase,
    private val navigator: AppNavigator
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val refreshableMovies = refreshableTrigger()

    val uiState: StateFlow<HomeState> = refreshableMovies
        .flatMapLatest { getGroupedMoviesUseCase() }
        .onEach { state ->
            if (state !is DataState.Loading) {
                _isRefreshing.value = false
            }
        }
        .filterNot { state -> _isRefreshing.value && state is DataState.Loading }
        .map { state -> state.toHomeState() }
        .catch { emit(HomeState.Error(it.message ?: ErrorMessages.UNKNOWN)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HomeState.Loading
        )

    fun handleAction(action: HomeScreenActions) {
        when (action) {
            is HomeScreenActions.OnMovieClick -> onMovieClick(action.movieId)
            HomeScreenActions.OnNoConnectionClick -> onNoConnectionClick()
            HomeScreenActions.OnRefresh -> onRefresh()
        }
    }

    private fun onMovieClick(movieId: MovieId) {
        navigator.openMovie(movieId)
    }

    private fun onNoConnectionClick() {
        navigator.openTopLevel(ListsRoute)
    }

    private fun onRefresh() {
        if (_isRefreshing.value) return
        _isRefreshing.value = true
        refreshableMovies.refresh()
    }

    private fun DataState<List<MovieCategory>>.toHomeState(): HomeState = when (this) {
        DataState.Loading -> HomeState.Loading
        DataState.NotConnected -> HomeState.NotConnected
        is DataState.Success -> HomeState.Success(data, isOffline)
        is DataState.Error -> HomeState.Error(message)
    }
}
