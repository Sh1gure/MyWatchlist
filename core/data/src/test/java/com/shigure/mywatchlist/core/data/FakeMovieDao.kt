package com.shigure.mywatchlist.core.data

import com.shigure.mywatchlist.core.database.MovieDao
import com.shigure.mywatchlist.core.database.MovieListCrossRef
import com.shigure.mywatchlist.core.database.MovieListEntity
import com.shigure.mywatchlist.core.database.MovieListMovieCount
import com.shigure.mywatchlist.core.database.SavedMovieEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeMovieDao : MovieDao {
    private val movies = linkedMapOf<String, SavedMovieEntity>()
    private val lists = linkedMapOf<String, MovieListEntity>()
    private val refs = linkedSetOf<MovieListCrossRef>()
    private val listsFlow = MutableStateFlow<List<MovieListEntity>>(emptyList())
    private val refsVersion = MutableStateFlow(0)

    override suspend fun upsertSavedMovie(movie: SavedMovieEntity) {
        movies[movie.id] = movie
    }

    override suspend fun getSavedMovieById(id: String): SavedMovieEntity? = movies[id]

    override suspend fun upsertMovieList(list: MovieListEntity) {
        lists[list.id] = list
        publishLists()
    }

    override suspend fun updateMovieList(list: MovieListEntity) {
        lists[list.id] = list
        publishLists()
    }

    override suspend fun deleteMovieListById(id: String) {
        lists.remove(id)
        refs.removeAll { it.listId == id }
        publishLists()
        refsVersion.value += 1
    }

    override suspend fun getMovieListById(id: String): MovieListEntity? = lists[id]

    override fun observeMovieLists(): Flow<List<MovieListEntity>> = listsFlow

    override fun observeMovieListCounts(): Flow<List<MovieListMovieCount>> = refsVersion.map {
        refs
            .groupingBy { it.listId }
            .eachCount()
            .map { (listId, movieCount) ->
                MovieListMovieCount(listId = listId, movieCount = movieCount)
            }
    }

    override fun observeSavedMoviesInList(listId: String): Flow<List<SavedMovieEntity>> =
        refsVersion.map {
            refs
                .filter { it.listId == listId }
                .sortedByDescending { it.addedAt }
                .mapNotNull { movies[it.movieId] }
        }

    override fun observeMovieListIdsForMovie(movieId: String): Flow<List<String>> =
        refsVersion.map { refs.filter { it.movieId == movieId }.map { it.listId } }

    override suspend fun getMovieListIdsForMovie(movieId: String): List<String> =
        refs.filter { it.movieId == movieId }.map { it.listId }

    override suspend fun upsertMovieListMembership(crossRef: MovieListCrossRef) {
        refs.removeAll { it.movieId == crossRef.movieId && it.listId == crossRef.listId }
        refs.add(crossRef)
        publishLists()
        refsVersion.value += 1
    }

    override suspend fun deleteMovieFromList(movieId: String, listId: String) {
        refs.removeAll { it.movieId == movieId && it.listId == listId }
        publishLists()
        refsVersion.value += 1
    }

    override suspend fun addSavedMovieToList(movie: SavedMovieEntity, crossRef: MovieListCrossRef) {
        upsertSavedMovie(movie)
        upsertMovieListMembership(crossRef)
    }

    private fun publishLists() {
        listsFlow.value = lists.values.toList()
    }
}
