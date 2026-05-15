package com.shigure.mywatchlist.core.testing.fakes

import com.shigure.mywatchlist.core.data.repository.MovieRepository
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

class FakeMovieRepository : MovieRepository {
    val moviesState = MutableStateFlow<DataState<List<Movie>>>(DataState.Loading)
    val movieState = MutableStateFlow<DataState<Movie>>(DataState.Loading)
    var searchResult: Flow<DataState<List<Movie>>> = flowOf(DataState.Success(emptyList()))
    val searchQueries = mutableListOf<String>()
    val observedMovieIds = mutableListOf<MovieId>()

    override fun observeMovies(): Flow<DataState<List<Movie>>> = moviesState

    override fun searchMovies(query: String): Flow<DataState<List<Movie>>> {
        searchQueries += query
        return searchResult
    }

    override fun observeMovie(id: MovieId): Flow<DataState<Movie>> {
        observedMovieIds += id
        return movieState
    }
}
