package com.shigure.mywatchlist.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedMovie(movie: SavedMovieEntity)

    @Query("SELECT * FROM saved_movies WHERE id = :id")
    suspend fun getSavedMovieById(id: String): SavedMovieEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMovieList(list: MovieListEntity)

    @Update
    suspend fun updateMovieList(list: MovieListEntity)

    @Query("DELETE FROM movie_lists WHERE id = :id")
    suspend fun deleteMovieListById(id: String)

    @Query("SELECT * FROM movie_lists WHERE id = :id")
    suspend fun getMovieListById(id: String): MovieListEntity?

    @Query("SELECT * FROM movie_lists ORDER BY name COLLATE NOCASE ASC")
    fun observeMovieLists(): Flow<List<MovieListEntity>>

    @Query(
        """
        SELECT listId, COUNT(*) AS movieCount
        FROM movie_list_cross_refs
        GROUP BY listId
        """
    )
    fun observeMovieListCounts(): Flow<List<MovieListMovieCount>>

    @Query(
        """
        SELECT saved_movies.* FROM saved_movies
        INNER JOIN movie_list_cross_refs ON saved_movies.id = movie_list_cross_refs.movieId
        WHERE movie_list_cross_refs.listId = :listId
        ORDER BY movie_list_cross_refs.addedAt DESC
        """
    )
    fun observeSavedMoviesInList(listId: String): Flow<List<SavedMovieEntity>>

    @Query("SELECT listId FROM movie_list_cross_refs WHERE movieId = :movieId")
    fun observeMovieListIdsForMovie(movieId: String): Flow<List<String>>

    @Query("SELECT listId FROM movie_list_cross_refs WHERE movieId = :movieId")
    suspend fun getMovieListIdsForMovie(movieId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMovieListMembership(crossRef: MovieListCrossRef)

    @Query("DELETE FROM movie_list_cross_refs WHERE movieId = :movieId AND listId = :listId")
    suspend fun deleteMovieFromList(movieId: String, listId: String)

    @Transaction
    suspend fun addSavedMovieToList(movie: SavedMovieEntity, crossRef: MovieListCrossRef) {
        upsertSavedMovie(movie)
        upsertMovieListMembership(crossRef)
    }
}
