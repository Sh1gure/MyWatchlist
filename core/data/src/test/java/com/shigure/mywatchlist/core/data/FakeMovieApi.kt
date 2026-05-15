package com.shigure.mywatchlist.core.data

import com.shigure.mywatchlist.core.network.MovieApiService
import com.shigure.mywatchlist.core.network.TmdbCastMemberDto
import com.shigure.mywatchlist.core.network.TmdbCreditsDto
import com.shigure.mywatchlist.core.network.TmdbCrewMemberDto
import com.shigure.mywatchlist.core.network.TmdbGenreDto
import com.shigure.mywatchlist.core.network.TmdbGenreResponseDto
import com.shigure.mywatchlist.core.network.TmdbMovieDetailDto
import com.shigure.mywatchlist.core.network.TmdbMoviePageDto
import com.shigure.mywatchlist.core.network.TmdbMovieSummaryDto
import java.io.IOException

class FakeMovieApi(
    private val popularMovies: List<TmdbMovieSummaryDto> = listOf(testMovieSummaryDto(1)),
    private val searchResults: List<TmdbMovieSummaryDto> = popularMovies,
    private val detailMovie: TmdbMovieDetailDto = testMovieDetailDto(1),
    private val genres: List<TmdbGenreDto> = listOf(testGenreDto())
) : MovieApiService {
    var getPopularMoviesCalls = 0
        private set
    var searchMoviesCalls = 0
        private set
    var getMovieDetailCalls = 0
        private set
    var lastDetailAppendToResponse: String? = null
        private set
    var getMovieGenresCalls = 0
        private set

    override suspend fun getPopularMovies(): TmdbMoviePageDto {
        getPopularMoviesCalls += 1
        return TmdbMoviePageDto(popularMovies)
    }

    override suspend fun searchMovies(query: String): TmdbMoviePageDto {
        searchMoviesCalls += 1
        return TmdbMoviePageDto(searchResults)
    }

    override suspend fun getMovieDetail(
        movieId: String,
        appendToResponse: String
    ): TmdbMovieDetailDto {
        getMovieDetailCalls += 1
        lastDetailAppendToResponse = appendToResponse
        return detailMovie
    }

    override suspend fun getMovieGenres(): TmdbGenreResponseDto {
        getMovieGenresCalls += 1
        return TmdbGenreResponseDto(genres)
    }
}

@Suppress("TooGenericExceptionThrown")
class FailingMovieApi : MovieApiService {
    override suspend fun getPopularMovies(): TmdbMoviePageDto = throw RuntimeException("Offline")
    override suspend fun searchMovies(query: String): TmdbMoviePageDto = throw RuntimeException(
        "Offline"
    )

    override suspend fun getMovieDetail(
        movieId: String,
        appendToResponse: String
    ): TmdbMovieDetailDto = throw RuntimeException("Offline")

    override suspend fun getMovieGenres(): TmdbGenreResponseDto = throw RuntimeException("Offline")
}

class ConnectionFailingMovieApi : MovieApiService {
    override suspend fun getPopularMovies(): TmdbMoviePageDto = throw IOException("Offline")
    override suspend fun searchMovies(query: String): TmdbMoviePageDto = throw IOException(
        "Offline"
    )

    override suspend fun getMovieDetail(
        movieId: String,
        appendToResponse: String
    ): TmdbMovieDetailDto = throw IOException("Offline")

    override suspend fun getMovieGenres(): TmdbGenreResponseDto = throw IOException("Offline")
}

fun testMovieSummaryDto(id: Int, title: String = "Movie $id") = TmdbMovieSummaryDto(
    id = id,
    title = title,
    backdropPath = "/backdrop$id.jpg",
    posterPath = "/poster$id.jpg",
    genreIds = listOf(TEST_GENRE_ID),
    voteAverage = 8.0,
    overview = "Overview",
    releaseDate = "2024-01-01"
)

fun testMovieDetailDto(id: Int, title: String = "Movie $id") = TmdbMovieDetailDto(
    id = id,
    title = title,
    backdropPath = "/backdrop$id.jpg",
    posterPath = "/poster$id.jpg",
    genres = listOf(testGenreDto()),
    voteAverage = 8.0,
    overview = "Overview",
    releaseDate = "2024-01-01",
    runtime = 120,
    credits = TmdbCreditsDto(
        cast = listOf(
            TmdbCastMemberDto("Lead Actor", order = 0),
            TmdbCastMemberDto("Supporting Actor", order = 1)
        ),
        crew = listOf(TmdbCrewMemberDto("Movie Director", job = "Director"))
    )
)

fun testGenreDto(id: Int = TEST_GENRE_ID, name: String = "Action") = TmdbGenreDto(
    id = id,
    name = name
)

private const val TEST_GENRE_ID = 28
