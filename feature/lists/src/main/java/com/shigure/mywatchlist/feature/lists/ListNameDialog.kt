package com.shigure.mywatchlist.feature.lists

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.shigure.mywatchlist.core.ui.R

@Composable
fun ListNameDialog(
    title: String,
    name: String,
    onNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val isConfirmEnabled = name.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.lists_list_name_lb)) },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                enabled = isConfirmEnabled,
                onClick = onConfirm
            ) {
                Text(stringResource(R.string.lists_done_btn))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.lists_back_btn))
            }
        }
    )
}
