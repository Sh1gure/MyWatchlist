package com.shigure.mywatchlist.core.domain.usecase

import com.shigure.mywatchlist.core.data.repository.MovieListRepository
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.MovieList
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveMovieListsUseCase @Inject constructor(private val repository: MovieListRepository) {
    operator fun invoke(): Flow<DataState<List<MovieList>>> = repository.observeLists()
}
