package com.shigure.mywatchlist.core.network

import com.google.gson.annotations.SerializedName

data class TmdbMoviePageDto(@SerializedName("results") val results: List<TmdbMovieSummaryDto>)

data class TmdbMovieSummaryDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("genre_ids") val genreIds: List<Int>,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("overview") val overview: String,
    @SerializedName("release_date") val releaseDate: String
)

data class TmdbMovieDetailDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("genres") val genres: List<TmdbGenreDto>,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("overview") val overview: String,
    @SerializedName("release_date") val releaseDate: String,
    @SerializedName("runtime") val runtime: Int?
)

data class TmdbGenreResponseDto(@SerializedName("genres") val genres: List<TmdbGenreDto>)

data class TmdbGenreDto(@SerializedName("id") val id: Int, @SerializedName("name") val name: String)
