package com.shigure.mywatchlist.core.domain.usecase

import com.shigure.mywatchlist.core.data.repository.MovieListRepository
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieListId
import javax.inject.Inject

class RemoveMovieFromListUseCase @Inject constructor(private val repository: MovieListRepository) {
    suspend operator fun invoke(movieId: MovieId, listId: MovieListId) {
        repository.removeMovieFromList(movieId, listId)
    }
}
