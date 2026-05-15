package com.shigure.mywatchlist.feature.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.shigure.mywatchlist.core.model.Movie
import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.model.MovieListId
import com.shigure.mywatchlist.core.ui.R

@Composable
fun ListPickerDialog(
    movie: Movie,
    lists: List<MovieList>,
    selectedListIds: Set<MovieListId>,
    onMovieListMembershipChange: (Movie, MovieListId, Boolean) -> Unit,
    onCreateListClick: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.detail_add_to_list_lb)) },
        text = {
            if (lists.isEmpty()) {
                Text(stringResource(R.string.detail_no_lists_available_lb))
            } else {
                Column {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp)
                    ) {
                        items(
                            items = lists,
                            key = { list -> list.id.value },
                            contentType = { "list-picker-item" }
                        ) { list ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = list.id in selectedListIds,
                                    onCheckedChange = { checked ->
                                        onMovieListMembershipChange(movie, list.id, checked)
                                    }
                                )
                                Text(list.name)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (lists.isEmpty()) {
                TextButton(onClick = onCreateListClick) {
                    Text(stringResource(R.string.detail_create_list_btn))
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.detail_done_btn))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.detail_back_btn))
            }
        }
    )
}

@Composable
fun CreateListDialog(
    name: String,
    onNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onCreateList: () -> Unit
) {
    val isConfirmEnabled = name.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.detail_create_list_dialog_lb)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.detail_list_name_lb)) },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                enabled = isConfirmEnabled,
                onClick = onCreateList
            ) {
                Text(stringResource(R.string.detail_done_btn))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.detail_back_btn))
            }
        }
    )
}
