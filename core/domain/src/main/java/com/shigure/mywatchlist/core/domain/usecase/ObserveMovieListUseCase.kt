package com.shigure.mywatchlist.core.domain.usecase

import com.shigure.mywatchlist.core.data.repository.MovieListRepository
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.MovieCollection
import com.shigure.mywatchlist.core.model.MovieListId
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveMovieListUseCase @Inject constructor(private val repository: MovieListRepository) {
    operator fun invoke(listId: MovieListId): Flow<DataState<MovieCollection>> =
        repository.observeList(listId)
}
