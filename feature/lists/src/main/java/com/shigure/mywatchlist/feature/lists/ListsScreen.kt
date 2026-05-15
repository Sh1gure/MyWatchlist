package com.shigure.mywatchlist.feature.lists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shigure.mywatchlist.core.model.MovieList
import com.shigure.mywatchlist.core.ui.R
import com.shigure.mywatchlist.core.ui.components.LoadingState
import com.shigure.mywatchlist.core.ui.components.MessageState
import com.shigure.mywatchlist.core.ui.components.MyWatchlistTitle
import com.shigure.mywatchlist.core.ui.components.OfflineBadge
import com.shigure.mywatchlist.feature.lists.state.ListsDialogState
import com.shigure.mywatchlist.feature.lists.state.ListsScreenActions
import com.shigure.mywatchlist.feature.lists.state.ListsState
import com.shigure.mywatchlist.feature.lists.state.ListsViewModel

@Composable
fun ListsScreen(viewModel: ListsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ListsScreenContent(
        uiState = uiState,
        onAction = viewModel::handleAction
    )
}

@Composable
fun ListsScreenContent(uiState: ListsState, onAction: (ListsScreenActions) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        MyWatchlistTitle()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Button(onClick = { onAction(ListsScreenActions.OnCreateListClick) }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(stringResource(R.string.lists_create_list_btn))
            }
        }

        when (val state = uiState) {
            is ListsState.Loading -> LoadingState()

            is ListsState.Error -> MessageState(state.message)

            is ListsState.Success -> {
                OfflineBadge(state.isOffline, Modifier.fillMaxWidth())
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.lists,
                        key = { list -> list.id.value },
                        contentType = { "movie-list" }
                    ) { list ->
                        ListItem(
                            list = list,
                            onListClick = {
                                onAction(ListsScreenActions.OnListClick(it))
                            },
                            onRenameClick = {
                                onAction(ListsScreenActions.OnRenameListClick(list))
                            },
                            onDeleteClick = {
                                onAction(ListsScreenActions.OnDeleteListClick(list))
                            }
                        )
                    }
                }
            }
        }
    }

    when (val dialogState = uiState.dialogState) {
        is ListsDialogState.Create -> {
            ListNameDialog(
                title = stringResource(R.string.lists_create_list_dialog_lb),
                name = dialogState.name,
                onNameChange = { onAction(ListsScreenActions.OnCreateListNameChange(it)) },
                onDismiss = { onAction(ListsScreenActions.OnDismissDialog) },
                onConfirm = { onAction(ListsScreenActions.OnConfirmCreateList) }
            )
        }

        is ListsDialogState.Delete -> {
            DeleteListDialog(
                list = dialogState.list,
                onDismiss = { onAction(ListsScreenActions.OnDismissDialog) },
                onConfirm = { onAction(ListsScreenActions.OnConfirmDeleteList) }
            )
        }

        is ListsDialogState.Rename -> {
            ListNameDialog(
                title = stringResource(R.string.lists_rename_list_dialog_lb),
                name = dialogState.name,
                onNameChange = { onAction(ListsScreenActions.OnRenameListNameChange(it)) },
                onDismiss = { onAction(ListsScreenActions.OnDismissDialog) },
                onConfirm = { onAction(ListsScreenActions.OnConfirmRenameList) }
            )
        }

        ListsDialogState.None -> Unit
    }
}

@Composable
private fun DeleteListDialog(list: MovieList, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.lists_delete_list_dialog_lb)) },
        text = {
            Text(stringResource(R.string.lists_delete_list_message_lb, list.name))
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.lists_delete_list_btn))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.lists_back_btn))
            }
        }
    )
}
