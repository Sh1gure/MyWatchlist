package com.shigure.mywatchlist.core.domain.usecase

import com.shigure.mywatchlist.core.data.repository.MovieListRepository
import com.shigure.mywatchlist.core.model.MovieListId
import javax.inject.Inject

class DeleteMovieListUseCase @Inject constructor(private val repository: MovieListRepository) {
    suspend operator fun invoke(id: MovieListId) {
        repository.deleteMovieList(id)
    }
}
