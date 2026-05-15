package com.shigure.mywatchlist.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shigure.mywatchlist.core.domain.usecase.MovieCategory
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.ui.components.MoviePosterCard
import com.shigure.mywatchlist.feature.home.state.HomeScreenActions

@Composable
fun HomeMovieList(categories: List<MovieCategory>, onAction: (HomeScreenActions) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        items(
            items = categories,
            key = { category -> category.genre },
            contentType = { "movie-category" }
        ) { category ->
            CategoryRow(category, onAction)
        }
    }
}

@Composable
private fun CategoryRow(category: MovieCategory, onAction: (HomeScreenActions) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = category.genre,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = category.movies,
                key = { movie -> movie.id.value },
                contentType = { "movie-poster" }
            ) { movie ->
                MovieItem(movie, onAction)
            }
        }
    }
}

@Composable
private fun MovieItem(movie: Movie, onAction: (HomeScreenActions) -> Unit) {
    MoviePosterCard(
        movie = movie,
        onClick = { movieId -> onAction(HomeScreenActions.OnMovieClick(movieId)) }
    )
}
