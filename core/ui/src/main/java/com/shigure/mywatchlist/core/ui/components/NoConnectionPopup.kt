package com.shigure.mywatchlist.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shigure.mywatchlist.core.ui.R
import com.shigure.mywatchlist.core.ui.design.MyWatchlistTheme

private val PopupContainerColor = Color(0xFF2D2C31)
private val PopupActionContentColor = Color(0xFF4C4850)
private const val SUPPORTING_TEXT_ALPHA = 0.86f

@Composable
fun NoConnectionPopup(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(28.dp),
        color = PopupContainerColor,
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.common_no_connection_title_lb),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.common_no_connection_message_lb),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = SUPPORTING_TEXT_ALPHA)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.common_no_connection_dismiss_btn),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (actionLabel != null && onActionClick != null) {
                    Button(
                        onClick = onActionClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = PopupActionContentColor
                        )
                    ) {
                        Text(actionLabel)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun NoConnectionPopupPreview() {
    MyWatchlistTheme(darkTheme = true) {
        NoConnectionPopup(
            onDismiss = {},
            actionLabel = "Go to downloads",
            onActionClick = {}
        )
    }
}
