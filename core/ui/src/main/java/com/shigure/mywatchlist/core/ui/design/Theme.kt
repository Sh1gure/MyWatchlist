package com.shigure.mywatchlist.core.ui.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFE50914),
    secondary = Color(0xFF564d4d),
    tertiary = Color(0xFF831010),
    background = Color(0xFF141414),
    surface = Color(0xFF141414),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFE50914),
    secondary = Color(0xFF564d4d),
    tertiary = Color(0xFF831010),
    background = Color.White,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black
)

private val LightWatchlistColors = WatchlistColors(
    ratingStar = Color(0xFFFFC107)
)

private val DarkWatchlistColors = WatchlistColors(
    ratingStar = Color(0xFFFFC107)
)

@Composable
fun MyWatchlistTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val watchlistColors = if (darkTheme) DarkWatchlistColors else LightWatchlistColors

    CompositionLocalProvider(
        LocalWatchlistColors provides watchlistColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme
        ) {
            content()
        }
    }
}

@Immutable
data class WatchlistColors(val ratingStar: Color)

val MaterialTheme.watchlistColors: WatchlistColors
    @Composable
    @ReadOnlyComposable
    get() = LocalWatchlistColors.current

private val LocalWatchlistColors = staticCompositionLocalOf {
    LightWatchlistColors
}
