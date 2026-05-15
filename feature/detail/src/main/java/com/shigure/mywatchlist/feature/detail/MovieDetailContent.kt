package com.shigure.mywatchlist.feature.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.ui.R
import com.shigure.mywatchlist.core.ui.components.OfflineBadge
import com.shigure.mywatchlist.core.ui.components.RatingStars
import com.shigure.mywatchlist.core.ui.formatReleaseDate

@Composable
fun MovieDetailContent(movie: Movie, isOffline: Boolean) {
    val releaseDate = remember(movie.releasedOn) { formatReleaseDate(movie.releasedOn) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
            AsyncImage(
                model = movie.backdrop,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                AsyncImage(
                    model = movie.poster,
                    contentDescription = null,
                    modifier = Modifier
                        .width(100.dp)
                        .height(150.dp),
                    contentScale = ContentScale.Crop
                )

                Column(modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)) {
                    Text(
                        text = "${movie.title} (${movie.imdbRating})",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            OfflineBadge(isOffline = isOffline)
            RatingStars(rating = movie.imdbRating)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$releaseDate | " +
                    "${movie.length} | ${movie.director}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.detail_movie_cast_lb, movie.cast.joinToString(", ")),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.detail_movie_description_lb, movie.overview),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
