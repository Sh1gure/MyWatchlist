package com.shigure.mywatchlist.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        SavedMovieEntity::class,
        MovieListEntity::class,
        MovieListCrossRef::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(MovieTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
}
