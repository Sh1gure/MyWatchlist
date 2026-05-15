package com.shigure.mywatchlist.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shigure.mywatchlist.core.ui.design.MyWatchlistTheme
import com.shigure.mywatchlist.core.ui.design.watchlistColors

@Composable
fun RatingStars(rating: Double, modifier: Modifier = Modifier, maxStars: Int = 5) {
    val filledStars = (rating / 2).toInt()
    Row(modifier = modifier) {
        for (i in 1..maxStars) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = if (i <=
                    filledStars
                ) {
                    MaterialTheme.watchlistColors.ratingStar
                } else {
                    Color.Gray
                },
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RatingStarsPreview() {
    MyWatchlistTheme {
        Column {
            RatingStars(rating = 9.0)
            Spacer(modifier = Modifier.height(8.dp))
            RatingStars(rating = 4.0)
        }
    }
}
