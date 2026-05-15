package com.shigure.mywatchlist.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

@Entity(tableName = "saved_movies")
data class SavedMovieEntity(
    @PrimaryKey val id: String,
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
    val cachedAt: Long
)

@Entity(tableName = "movie_lists")
data class MovieListEntity(@PrimaryKey val id: String, val name: String)

@Entity(
    tableName = "movie_list_cross_refs",
    primaryKeys = ["movieId", "listId"],
    foreignKeys = [
        ForeignKey(
            entity = MovieListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SavedMovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movieId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index("movieId"),
        Index("listId")
    ]
)
data class MovieListCrossRef(val movieId: String, val listId: String, val addedAt: Long)

data class MovieListMovieCount(val listId: String, val movieCount: Int)

class MovieTypeConverters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(SEPARATOR)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        value.takeIf { it.isNotBlank() }?.split(SEPARATOR) ?: emptyList()

    private companion object {
        private const val SEPARATOR = "\u001F"
    }
}
