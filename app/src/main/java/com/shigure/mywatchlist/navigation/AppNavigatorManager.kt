package com.shigure.mywatchlist.navigation

import com.shigure.mywatchlist.core.model.AppNavigator
import com.shigure.mywatchlist.core.model.ListDetailRoute
import com.shigure.mywatchlist.core.model.MovieDetailRoute
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.model.MovieListId
import com.shigure.mywatchlist.core.model.TopLevelRoute
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Singleton
class AppNavigatorManager @Inject constructor() : AppNavigator {
    private val _commands = MutableSharedFlow<NavigationCommand>(extraBufferCapacity = 64)
    val commands = _commands.asSharedFlow()

    override fun openMovie(movieId: MovieId) {
        _commands.tryEmit(
            NavigationCommand.OpenRoute(MovieDetailRoute(movieId.value))
        )
    }

    override fun openList(listId: MovieListId) {
        _commands.tryEmit(
            NavigationCommand.OpenRoute(ListDetailRoute(listId.value))
        )
    }

    override fun openTopLevel(screen: TopLevelRoute) {
        _commands.tryEmit(NavigationCommand.OpenTopLevelRoute(screen))
    }

    override fun navigateBack() {
        _commands.tryEmit(NavigationCommand.NavigateBack)
    }
}
