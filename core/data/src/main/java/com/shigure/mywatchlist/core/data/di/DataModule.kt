package com.shigure.mywatchlist.core.data.di

import com.shigure.mywatchlist.core.data.local.RoomMovieListRepository
import com.shigure.mywatchlist.core.data.remote.NetworkMovieRepository
import com.shigure.mywatchlist.core.data.repository.MovieListRepository
import com.shigure.mywatchlist.core.data.repository.MovieRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindMovieRepository(movieRepositoryImpl: NetworkMovieRepository): MovieRepository

    @Binds
    @Singleton
    abstract fun bindMovieListRepository(
        movieListRepositoryImpl: RoomMovieListRepository
    ): MovieListRepository
}
