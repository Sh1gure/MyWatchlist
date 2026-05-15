package com.shigure.mywatchlist.core.data.remote

import com.shigure.mywatchlist.core.network.TmdbCastMemberDto
import com.shigure.mywatchlist.core.network.TmdbCreditsDto
import com.shigure.mywatchlist.core.network.TmdbCrewMemberDto
import com.shigure.mywatchlist.core.network.TmdbGenreDto
import com.shigure.mywatchlist.core.network.TmdbMovieDetailDto
import com.shigure.mywatchlist.core.network.TmdbMovieSummaryDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TmdbMovieMapperTest {

    @Test
    fun `summary maps image urls genre ids and explicit unknown fields`() {
        val movie = summaryDto().toDomain(mapOf(28 to "Action", 12 to "Adventure"))

        assertEquals("https://image.tmdb.org/t/p/w1280/backdrop.jpg", movie.backdrop)
        assertEquals("https://image.tmdb.org/t/p/w500/poster.jpg", movie.poster)
        assertEquals(listOf("Action", "Adventure"), movie.genres)
        assertEquals(7.8, movie.imdbRating, 0.0)
        assertEquals("Unknown", movie.director)
        assertEquals("Unknown", movie.classification)
        assertEquals("Unknown", movie.length)
        assertTrue(movie.cast.isEmpty())
    }

    @Test
    fun `summary null image paths map to empty strings`() {
        val movie = summaryDto(backdropPath = null, posterPath = null).toDomain(emptyMap())

        assertEquals("", movie.backdrop)
        assertEquals("", movie.poster)
    }

    @Test
    fun `detail maps image urls genres runtime director and cast`() {
        val movie = detailDto().toDomain()

        assertEquals("https://image.tmdb.org/t/p/w1280/backdrop.jpg", movie.backdrop)
        assertEquals("https://image.tmdb.org/t/p/w500/poster.jpg", movie.poster)
        assertEquals(listOf("Drama", "Thriller"), movie.genres)
        assertEquals("125 min", movie.length)
        assertEquals("Jane Director", movie.director)
        assertEquals(listOf("First Actor", "Second Actor"), movie.cast)
        assertEquals("Unknown", movie.classification)
    }

    @Test
    fun `detail null images runtime and credits map to explicit empty and unknown values`() {
        val movie = detailDto(
            backdropPath = null,
            posterPath = null,
            runtime = null,
            credits = null
        ).toDomain()

        assertEquals("", movie.backdrop)
        assertEquals("", movie.poster)
        assertEquals("Unknown", movie.length)
        assertEquals("Unknown", movie.director)
        assertTrue(movie.cast.isEmpty())
    }

    private fun summaryDto(
        backdropPath: String? = "/backdrop.jpg",
        posterPath: String? = "/poster.jpg"
    ) = TmdbMovieSummaryDto(
        id = 1,
        title = "Movie 1",
        backdropPath = backdropPath,
        posterPath = posterPath,
        genreIds = listOf(28, 12),
        voteAverage = 7.8,
        overview = "Overview",
        releaseDate = "2024-01-01"
    )

    private fun detailDto(
        backdropPath: String? = "/backdrop.jpg",
        posterPath: String? = "/poster.jpg",
        runtime: Int? = 125,
        credits: TmdbCreditsDto? = TmdbCreditsDto(
            cast = listOf(
                TmdbCastMemberDto("Second Actor", order = 1),
                TmdbCastMemberDto("First Actor", order = 0)
            ),
            crew = listOf(
                TmdbCrewMemberDto("Producer", job = "Producer"),
                TmdbCrewMemberDto("Jane Director", job = "Director")
            )
        )
    ) = TmdbMovieDetailDto(
        id = 1,
        title = "Movie 1",
        backdropPath = backdropPath,
        posterPath = posterPath,
        genres = listOf(TmdbGenreDto(18, "Drama"), TmdbGenreDto(53, "Thriller")),
        voteAverage = 7.8,
        overview = "Overview",
        releaseDate = "2024-01-01",
        runtime = runtime,
        credits = credits
    )
}
