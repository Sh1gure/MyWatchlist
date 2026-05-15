package com.shigure.mywatchlist.core.domain.usecase

import com.shigure.mywatchlist.core.data.repository.MovieListRepository
import javax.inject.Inject

class CreateMovieListUseCase @Inject constructor(private val repository: MovieListRepository) {
    suspend operator fun invoke(name: String) {
        repository.createMovieList(name)
    }
}
