package com.shigure.mywatchlist.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.ui.R

@Composable
fun MoviePosterCard(movie: Movie, onClick: (MovieId) -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .width(120.dp)
            .height(180.dp)
            .clickable { onClick(movie.id) }
    ) {
        AsyncImage(
            model = movie.poster,
            contentDescription = stringResource(R.string.common_movie_poster_cd, movie.title),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}
