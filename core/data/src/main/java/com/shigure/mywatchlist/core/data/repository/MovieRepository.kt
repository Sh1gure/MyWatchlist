package com.shigure.mywatchlist.core.data.repository

import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    fun observeMovies(): Flow<DataState<List<Movie>>>
    fun searchMovies(query: String): Flow<DataState<List<Movie>>>
    fun observeMovie(id: MovieId): Flow<DataState<Movie>>
}
