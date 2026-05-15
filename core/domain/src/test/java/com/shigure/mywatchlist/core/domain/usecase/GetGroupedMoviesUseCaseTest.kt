package com.shigure.mywatchlist.core.domain.usecase

import com.shigure.mywatchlist.core.data.repository.MovieRepository
import com.shigure.mywatchlist.core.model.DataState
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class GetGroupedMoviesUseCaseTest {

    private val repository = mock(MovieRepository::class.java)

    @Test
    fun `invoke groups movies by genre`() = runTest {
        // Given
        val useCase = GetGroupedMoviesUseCase(
            repository = repository,
            defaultDispatcher = StandardTestDispatcher(testScheduler)
        )
        val movies = listOf(
            createMovie("1", listOf("Action", "Drama")),
            createMovie("2", listOf("Action"), isFavorite = true),
            createMovie("3", listOf("Drama"))
        )
        `when`(repository.observeMovies()).thenReturn(flowOf(DataState.Success(movies)))

        // When
        val result = useCase().first()

        // Then
        assertTrue(result is DataState.Success)
        val categories = (result as DataState.Success).data
        assertEquals(2, categories.size)
        val actionCategory = categories.find { it.genre == "Action" }
        val dramaCategory = categories.find { it.genre == "Drama" }

        assertEquals(2, actionCategory?.movies?.size)
        assertEquals(2, dramaCategory?.movies?.size)
        assertTrue(actionCategory?.movies?.first { it.id == MovieId("2") }?.isFavorite == true)
    }

    private fun createMovie(id: String, genres: List<String>, isFavorite: Boolean = false) = Movie(
        id = MovieId(id),
        title = "Title $id",
        backdrop = "",
        poster = "",
        genres = genres,
        imdbRating = 8.0,
        overview = "",
        releasedOn = "2024-01-01",
        director = "",
        cast = emptyList(),
        classification = "",
        length = "",
        isFavorite = isFavorite
    )
}
