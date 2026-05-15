package com.shigure.mywatchlist.core.domain.usecase

import com.shigure.mywatchlist.core.data.repository.MovieRepository
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveMovieDetailUseCase @Inject constructor(private val repository: MovieRepository) {
    operator fun invoke(movieId: MovieId): Flow<DataState<Movie>> = repository.observeMovie(movieId)
}
