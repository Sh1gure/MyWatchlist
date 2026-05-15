package com.shigure.mywatchlist.core.testing.fakes

import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId

fun testMovie(id: String = "movie-1", genres: List<String> = listOf("Action")) = Movie(
    id = MovieId(id),
    title = "Movie $id",
    backdrop = "backdrop",
    poster = "poster",
    genres = genres,
    imdbRating = 8.0,
    overview = "Overview",
    releasedOn = "2024-01-01",
    director = "Director",
    cast = listOf("Actor"),
    classification = "PG",
    length = "120 min"
)
