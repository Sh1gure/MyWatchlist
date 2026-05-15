package com.shigure.mywatchlist.core.network

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MovieApiService {
    @GET("movie/popular")
    suspend fun getPopularMovies(): TmdbMoviePageDto

    @GET("search/movie")
    suspend fun searchMovies(@Query("query") query: String): TmdbMoviePageDto

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: String,
        @Query("append_to_response") appendToResponse: String = "credits"
    ): TmdbMovieDetailDto

    @GET("genre/movie/list")
    suspend fun getMovieGenres(): TmdbGenreResponseDto
}
