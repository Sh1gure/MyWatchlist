package com.shigure.mywatchlist.core.data.repository

import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieCollection
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.model.MovieListId
import kotlinx.coroutines.flow.Flow

interface MovieListRepository {
    fun observeLists(): Flow<DataState<List<MovieList>>>
    fun observeList(id: MovieListId): Flow<DataState<MovieCollection>>
    fun observeListIdsForMovie(movieId: MovieId): Flow<Set<MovieListId>>
    suspend fun createMovieList(name: String)
    suspend fun renameMovieList(id: MovieListId, name: String)
    suspend fun deleteMovieList(id: MovieListId)
    suspend fun addMovieToList(movie: Movie, listId: MovieListId)
    suspend fun removeMovieFromList(movieId: MovieId, listId: MovieListId)
}
