package com.shigure.mywatchlist.core.model

data class Movie(
    val id: MovieId,
    val title: String,
    val backdrop: String,
    val poster: String,
    val genres: List<String>,
    val imdbRating: Double,
    val overview: String,
    val releasedOn: String,
    val director: String,
    val cast: List<String>,
    val classification: String,
    val length: String,
    val isFavorite: Boolean = false
)
