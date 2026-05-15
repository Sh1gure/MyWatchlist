package com.shigure.mywatchlist.core.data.local

import com.shigure.mywatchlist.core.database.MovieListEntity
import com.shigure.mywatchlist.core.database.SavedMovieEntity
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.model.MovieListId

fun Movie.toEntity(): SavedMovieEntity = SavedMovieEntity(
    id = id.value,
    title = title,
    backdrop = backdrop,
    poster = poster,
    genres = genres,
    imdbRating = imdbRating,
    overview = overview,
    releasedOn = releasedOn,
    director = director,
    cast = cast,
    classification = classification,
    length = length,
    cachedAt = System.currentTimeMillis()
)

fun SavedMovieEntity.toDomain(): Movie = Movie(
    id = MovieId(id),
    title = title,
    backdrop = backdrop,
    poster = poster,
    genres = genres,
    imdbRating = imdbRating,
    overview = overview,
    releasedOn = releasedOn,
    director = director,
    cast = cast,
    classification = classification,
    length = length
)

fun MovieListEntity.toDomain(movieCount: Int = 0): MovieList = MovieList(
    id = MovieListId(id),
    name = name,
    movieCount = movieCount
)
