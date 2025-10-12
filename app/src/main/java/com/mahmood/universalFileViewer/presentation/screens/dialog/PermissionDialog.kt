package com.mahmood.universalFileViewer.presentation.screens.dialog

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun PermissionDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Storage Permission Required",
                style = MaterialTheme.typography.titleLarge,
                color = Color.Black
            )
        },
        text = {
            Text(
                text = "This app needs access to all files to function properly. Please allow access.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.DarkGray
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = "Allow",
                    color = Color.Blue
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Deny",
                    color = Color.Gray
                )
            }
        },
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 6.dp,
        containerColor = Color.White
    )
}
@Preview(showBackground = true)
@Composable
fun PermissionDialogPreview() {
    MaterialTheme {
        PermissionDialog(
            onDismiss = {},
            onConfirm = {}
        )
    }
}
