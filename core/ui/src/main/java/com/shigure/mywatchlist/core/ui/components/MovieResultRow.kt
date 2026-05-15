package com.shigure.mywatchlist.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieId
import com.shigure.mywatchlist.core.ui.R
import com.shigure.mywatchlist.core.ui.design.MyWatchlistTheme
import com.shigure.mywatchlist.core.ui.formatReleaseDate

@Composable
fun MovieResultRow(movie: Movie, onClick: (MovieId) -> Unit, modifier: Modifier = Modifier) {
    val releaseDate = remember(movie.releasedOn) { formatReleaseDate(movie.releasedOn) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(movie.id) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = movie.poster,
            contentDescription = stringResource(R.string.common_movie_poster_cd, movie.title),
            modifier = Modifier
                .width(60.dp)
                .height(90.dp),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier.padding(start = 16.dp)) {
            Text(movie.title, style = MaterialTheme.typography.titleMedium)
            Text(releaseDate, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MovieResultRowPreview() {
    MyWatchlistTheme {
        MovieResultRow(
            movie = previewMovie,
            onClick = {}
        )
    }
}

private val previewMovie = Movie(
    id = MovieId("preview-movie"),
    title = "The Dark Knight",
    backdrop = "",
    poster = "",
    genres = listOf("Action", "Drama"),
    imdbRating = 9.0,
    overview = "Batman faces a criminal mastermind who brings chaos to Gotham.",
    releasedOn = "2008-07-18T00:00:00",
    director = "Christopher Nolan",
    cast = listOf("Christian Bale", "Heath Ledger"),
    classification = "13+",
    length = "2h 32m",
    isFavorite = true
)
