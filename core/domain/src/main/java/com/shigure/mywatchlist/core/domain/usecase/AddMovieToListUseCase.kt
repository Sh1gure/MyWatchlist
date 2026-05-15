package com.shigure.mywatchlist.core.domain.usecase

import com.shigure.mywatchlist.core.data.repository.MovieListRepository
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieListId
import javax.inject.Inject

class AddMovieToListUseCase @Inject constructor(private val repository: MovieListRepository) {
    suspend operator fun invoke(movie: Movie, listId: MovieListId) {
        repository.addMovieToList(movie, listId)
    }
}
