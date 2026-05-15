package com.shigure.mywatchlist.core.domain.usecase

import com.shigure.mywatchlist.core.data.repository.MovieListRepository
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieListId
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveMovieMembershipsUseCase @Inject constructor(
    private val repository: MovieListRepository
) {
    operator fun invoke(movieId: MovieId): Flow<Set<MovieListId>> =
        repository.observeListIdsForMovie(movieId)
}
