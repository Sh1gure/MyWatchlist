package com.shigure.mywatchlist.core.testing.fakes

import com.shigure.mywatchlist.core.data.repository.MovieListRepository
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieCollection
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.model.MovieListId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeMovieListRepository : MovieListRepository {
    val listsState = MutableStateFlow<DataState<List<MovieList>>>(DataState.Loading)
    val listState = MutableStateFlow<DataState<MovieCollection>>(DataState.Loading)
    val membershipState = MutableStateFlow<Set<MovieListId>>(emptySet())
    val observedListIds = mutableListOf<MovieListId>()
    val observedMembershipMovieIds = mutableListOf<MovieId>()
    val createdNames = mutableListOf<String>()
    val renamedLists = mutableListOf<Pair<MovieListId, String>>()
    val deletedLists = mutableListOf<MovieListId>()
    val addedMovies = mutableListOf<Pair<Movie, MovieListId>>()
    val removedMovies = mutableListOf<Pair<MovieId, MovieListId>>()

    override fun observeLists(): Flow<DataState<List<MovieList>>> = listsState

    override fun observeList(id: MovieListId): Flow<DataState<MovieCollection>> {
        observedListIds += id
        return listState
    }

    override fun observeListIdsForMovie(movieId: MovieId): Flow<Set<MovieListId>> {
        observedMembershipMovieIds += movieId
        return membershipState
    }

    override suspend fun createMovieList(name: String) {
        createdNames += name
    }

    override suspend fun renameMovieList(id: MovieListId, name: String) {
        renamedLists += id to name
    }

    override suspend fun deleteMovieList(id: MovieListId) {
        deletedLists += id
    }

    override suspend fun addMovieToList(movie: Movie, listId: MovieListId) {
        addedMovies += movie to listId
    }

    override suspend fun removeMovieFromList(movieId: MovieId, listId: MovieListId) {
        removedMovies += movieId to listId
    }
}
