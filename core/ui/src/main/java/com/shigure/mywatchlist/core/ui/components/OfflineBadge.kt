package com.shigure.mywatchlist.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shigure.mywatchlist.core.ui.R
import com.shigure.mywatchlist.core.ui.design.MyWatchlistTheme

@Composable
fun OfflineBadge(isOffline: Boolean, modifier: Modifier = Modifier) {
    if (isOffline) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.common_offline_lb),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun OfflineBadgePreview() {
    MyWatchlistTheme {
        OfflineBadge(isOffline = true)
    }
}
