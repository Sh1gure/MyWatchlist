package com.shigure.mywatchlist.core.data.local

import com.shigure.mywatchlist.core.data.di.IoDispatcher
import com.shigure.mywatchlist.core.data.repository.MovieListRepository
import com.shigure.mywatchlist.core.database.MovieDao
import com.shigure.mywatchlist.core.database.MovieListCrossRef
import com.shigure.mywatchlist.core.database.MovieListEntity
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.ErrorMessages
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieCollection
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.model.MovieListId
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RoomMovieListRepository @Inject constructor(
    private val movieDao: MovieDao,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : MovieListRepository {

    override fun observeLists(): Flow<DataState<List<MovieList>>> = flow {
        emit(DataState.Loading)
        emitAll(
            combine(
                movieDao.observeMovieLists(),
                movieDao.observeMovieListCounts()
            ) { lists, counts ->
                val countsByListId = counts.associate { it.listId to it.movieCount }
                DataState.Success(
                    lists.map { list ->
                        list.toDomain(movieCount = countsByListId[list.id] ?: 0)
                    }
                )
            }
        )
    }.flowOn(ioDispatcher)

    override fun observeList(id: MovieListId): Flow<DataState<MovieCollection>> = flow {
        emit(DataState.Loading)
        emitAll(
            combine(
                movieDao.observeMovieLists(),
                movieDao.observeSavedMoviesInList(id.value)
            ) { lists, movies ->
                val list = lists.firstOrNull { it.id == id.value }
                if (list == null) {
                    DataState.Error(ErrorMessages.LIST_NOT_FOUND)
                } else {
                    DataState.Success(
                        MovieCollection(
                            list = list.toDomain(movieCount = movies.size),
                            movies = movies.map { it.toDomain() }
                        )
                    )
                }
            }
        )
    }.flowOn(ioDispatcher)

    override fun observeListIdsForMovie(movieId: MovieId): Flow<Set<MovieListId>> =
        movieDao.observeMovieListIdsForMovie(movieId.value).map { ids ->
            ids.map(::MovieListId).toSet()
        }.flowOn(ioDispatcher)

    override suspend fun createMovieList(name: String) = withContext(ioDispatcher) {
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) return@withContext
        movieDao.upsertMovieList(
            MovieListEntity(
                id = UUID.randomUUID().toString(),
                name = trimmedName
            )
        )
    }

    override suspend fun renameMovieList(id: MovieListId, name: String) = withContext(
        ioDispatcher
    ) {
        val list = movieDao.getMovieListById(id.value) ?: return@withContext
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) return@withContext
        movieDao.updateMovieList(list.copy(name = trimmedName))
    }

    override suspend fun deleteMovieList(id: MovieListId) = withContext(ioDispatcher) {
        movieDao.deleteMovieListById(id.value)
    }

    override suspend fun addMovieToList(movie: Movie, listId: MovieListId) =
        withContext(ioDispatcher) {
            movieDao.addSavedMovieToList(
                movie = movie.toEntity(),
                crossRef = MovieListCrossRef(
                    movieId = movie.id.value,
                    listId = listId.value,
                    addedAt = System.currentTimeMillis()
                )
            )
        }

    override suspend fun removeMovieFromList(movieId: MovieId, listId: MovieListId) =
        withContext(ioDispatcher) {
            movieDao.deleteMovieFromList(movieId.value, listId.value)
        }
}
