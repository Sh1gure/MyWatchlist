package com.shigure.mywatchlist.core.data.remote

import com.shigure.mywatchlist.core.data.di.IoDispatcher
import com.shigure.mywatchlist.core.data.local.toDomain
import com.shigure.mywatchlist.core.data.repository.MovieRepository
import com.shigure.mywatchlist.core.database.MovieDao
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.ErrorMessages
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.network.MovieApiService
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class NetworkMovieRepository @Inject constructor(
    private val apiService: MovieApiService,
    private val movieDao: MovieDao,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : MovieRepository {

    private val genreCacheMutex = Mutex()
    private var cachedGenreNamesById: Map<Int, String>? = null

    override fun observeMovies(): Flow<DataState<List<Movie>>> = flow {
        emit(DataState.Loading)
        runCatching {
            val genreNamesById = getGenreNamesById()
            apiService.getPopularMovies().results.map { it.toDomain(genreNamesById) }
        }.onSuccess { movies ->
            emit(DataState.Success(movies))
        }.onFailure { error ->
            if (error.isConnectionError()) {
                emit(DataState.NotConnected)
            } else {
                emit(DataState.Error(error.displayMessage()))
            }
        }
    }.flowOn(ioDispatcher)

    override fun searchMovies(query: String): Flow<DataState<List<Movie>>> = flow {
        if (query.isBlank()) {
            emit(DataState.Success(emptyList()))
            return@flow
        }

        emit(DataState.Loading)
        runCatching {
            val genreNamesById = getGenreNamesById()
            apiService.searchMovies(query).results.map { it.toDomain(genreNamesById) }
        }.onSuccess { movies ->
            emit(DataState.Success(movies))
        }.onFailure { error ->
            if (error.isConnectionError()) {
                emit(DataState.NotConnected)
            } else {
                emit(DataState.Error(error.displayMessage()))
            }
        }
    }.flowOn(ioDispatcher)

    override fun observeMovie(id: MovieId): Flow<DataState<Movie>> = flow {
        emit(DataState.Loading)

        runCatching {
            apiService.getMovieDetail(id.value).toDomain()
        }.onSuccess { movie ->
            emit(DataState.Success(movie))
        }.onFailure { error ->
            val fallbackState = if (error.isConnectionError()) {
                DataState.NotConnected
            } else {
                DataState.Error(error.displayMessage())
            }
            emitOfflineMovieOrState(id, fallbackState)
        }
    }.flowOn(ioDispatcher)

    private suspend fun FlowCollector<DataState<Movie>>.emitOfflineMovieOrState(
        id: MovieId,
        fallbackState: DataState<Movie>
    ) {
        val savedMovie = movieDao.getSavedMovieById(id.value)
        if (savedMovie == null) {
            emit(fallbackState)
        } else {
            emit(
                DataState.Success(
                    savedMovie.toDomain(),
                    isOffline = true
                )
            )
        }
    }

    private suspend fun getGenreNamesById(): Map<Int, String> =
        cachedGenreNamesById ?: genreCacheMutex.withLock {
            cachedGenreNamesById ?: apiService.getMovieGenres()
                .genres
                .associate { it.id to it.name }
                .also { cachedGenreNamesById = it }
        }
}

private fun Throwable.isConnectionError(): Boolean =
    this is UnknownHostException || this is SocketTimeoutException || this is IOException

private fun Throwable.displayMessage(): String = message ?: ErrorMessages.UNKNOWN
