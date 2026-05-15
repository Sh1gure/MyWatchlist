package com.shigure.mywatchlist.core.database.di

import android.content.Context
import androidx.room.Room
import com.shigure.mywatchlist.core.database.AppDatabase
import com.shigure.mywatchlist.core.database.MovieDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "my_watchlist.db"
        )
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides
    fun provideMovieDao(database: AppDatabase): MovieDao = database.movieDao()
}
