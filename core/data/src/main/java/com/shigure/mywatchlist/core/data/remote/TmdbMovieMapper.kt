package com.shigure.mywatchlist.core.data.remote

import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.network.TmdbCreditsDto
import com.shigure.mywatchlist.core.network.TmdbMovieDetailDto
import com.shigure.mywatchlist.core.network.TmdbMovieSummaryDto

fun TmdbMovieSummaryDto.toDomain(genreNamesById: Map<Int, String>): Movie = Movie(
    id = MovieId(id.toString()),
    title = title,
    backdrop = backdropPath.toImageUrl(BACKDROP_IMAGE_BASE_URL),
    poster = posterPath.toImageUrl(POSTER_IMAGE_BASE_URL),
    genres = genreIds.mapNotNull { genreNamesById[it] },
    imdbRating = voteAverage,
    overview = overview,
    releasedOn = releaseDate,
    director = UNKNOWN_PERSON,
    cast = emptyList(),
    classification = UNKNOWN_CLASSIFICATION,
    length = UNKNOWN_RUNTIME
)

fun TmdbMovieDetailDto.toDomain(): Movie = Movie(
    id = MovieId(id.toString()),
    title = title,
    backdrop = backdropPath.toImageUrl(BACKDROP_IMAGE_BASE_URL),
    poster = posterPath.toImageUrl(POSTER_IMAGE_BASE_URL),
    genres = genres.map { it.name },
    imdbRating = voteAverage,
    overview = overview,
    releasedOn = releaseDate,
    director = credits.toDirector(),
    cast = credits.toCast(),
    classification = UNKNOWN_CLASSIFICATION,
    length = runtime.toDisplayRuntime()
)

private fun String?.toImageUrl(baseUrl: String): String = if (this == null) {
    ""
} else {
    "$baseUrl$this"
}

private fun Int?.toDisplayRuntime(): String = if (this == null) {
    UNKNOWN_RUNTIME
} else {
    "$this min"
}

private fun TmdbCreditsDto?.toDirector(): String = this?.crew
    ?.firstOrNull { it.job == DIRECTOR_JOB }
    ?.name
    ?: UNKNOWN_PERSON

private fun TmdbCreditsDto?.toCast(): List<String> = this?.cast
    ?.sortedBy { it.order }
    ?.map { it.name }
    ?.take(MAX_CAST_MEMBERS)
    ?: emptyList()

private const val POSTER_IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"
private const val BACKDROP_IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w1280"
private const val UNKNOWN_PERSON = "Unknown"
private const val UNKNOWN_CLASSIFICATION = "Unknown"
private const val UNKNOWN_RUNTIME = "Unknown"
private const val DIRECTOR_JOB = "Director"
private const val MAX_CAST_MEMBERS = 8
