package com.shigure.mywatchlist.feature.search.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shigure.mywatchlist.core.domain.usecase.SearchMoviesUseCase
import com.shigure.mywatchlist.core.model.AppNavigator
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.ErrorMessages
import com.shigure.mywatchlist.core.model.ListsRoute
import com.shigure.mywatchlist.core.model.MovieId
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchMoviesUseCase: SearchMoviesUseCase,
    private val navigator: AppNavigator
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val uiState: StateFlow<SearchState> = _searchQuery
        .debounce(500)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(SearchState.Idle)
            } else {
                searchMoviesUseCase(query)
                    .map { state ->
                        when (state) {
                            DataState.Loading -> SearchState.Loading
                            DataState.NotConnected -> SearchState.NotConnected
                            is DataState.Success -> SearchState.Success(state.data, state.isOffline)
                            is DataState.Error -> SearchState.Error(state.message)
                        }
                    }
                    .catch { emit(SearchState.Error(it.message ?: ErrorMessages.UNKNOWN)) }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SearchState.Idle
        )

    fun handleAction(action: SearchScreenActions) {
        when (action) {
            SearchScreenActions.OnBackClick -> onBackClick()
            SearchScreenActions.OnNoConnectionClick -> onNoConnectionClick()
            is SearchScreenActions.OnMovieClick -> onMovieClick(action.movieId)
            is SearchScreenActions.OnQueryChange -> onQueryChange(action.query)
        }
    }

    private fun onQueryChange(query: String) {
        _searchQuery.value = query
    }

    private fun onMovieClick(movieId: MovieId) {
        navigator.openMovie(movieId)
    }

    private fun onNoConnectionClick() {
        navigator.openTopLevel(ListsRoute)
    }

    private fun onBackClick() {
        navigator.navigateBack()
    }
}
