package com.shigure.mywatchlist.core.domain.usecase

import com.shigure.mywatchlist.core.data.di.DefaultDispatcher
import com.shigure.mywatchlist.core.data.repository.MovieRepository
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.Movie
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

data class MovieCategory(val genre: String, val movies: List<Movie>)

class GetGroupedMoviesUseCase @Inject constructor(
    private val repository: MovieRepository,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) {
    operator fun invoke(): Flow<DataState<List<MovieCategory>>> =
        repository.observeMovies().map { state ->
            state.mapData { movies ->
                movies
                    .flatMap { it.genres }
                    .distinct()
                    .sorted()
                    .map { genre ->
                        MovieCategory(
                            genre = genre,
                            movies = movies.filter { it.genres.contains(genre) }
                        )
                    }
            }
        }.flowOn(defaultDispatcher)
}

inline fun <T, R> DataState<T>.mapData(transform: (T) -> R): DataState<R> = when (this) {
    DataState.Loading -> DataState.Loading
    DataState.NotConnected -> DataState.NotConnected
    is DataState.Success -> DataState.Success(transform(data), isOffline)
    is DataState.Error -> DataState.Error(message, cachedData?.let(transform))
}
