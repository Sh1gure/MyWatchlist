package com.shigure.mywatchlist.core.domain.usecase

import com.shigure.mywatchlist.core.data.repository.MovieListRepository
import com.shigure.mywatchlist.core.model.MovieListId
import javax.inject.Inject

class RenameMovieListUseCase @Inject constructor(private val repository: MovieListRepository) {
    suspend operator fun invoke(id: MovieListId, name: String) {
        repository.renameMovieList(id, name)
    }
}
