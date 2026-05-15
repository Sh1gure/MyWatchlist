package com.shigure.mywatchlist.navigation.di

import com.shigure.mywatchlist.core.model.AppNavigator
import com.shigure.mywatchlist.navigation.AppNavigatorManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface NavigationModule {
    @Binds
    fun bindsAppNavigator(navigator: AppNavigatorManager): AppNavigator
}
