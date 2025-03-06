package com.mahmood.documentopenerapp.presentation.screens.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RenameFileDialog(
    currentFileName: String,
    onRename: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newFileName by remember { mutableStateOf(currentFileName) }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Rename File ?",
            style = TextStyle(
                fontSize = 23.sp,
                fontWeight = FontWeight.SemiBold
            )
            ) },
        text = {
            Column {
                OutlinedTextField(
                    value = newFileName,
                    onValueChange = { newFileName = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF4B4B4B),
                        unfocusedBorderColor = Color(0xFF4B4B4B)
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onRename(newFileName) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0554B9),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Yes",
                    modifier = Modifier.padding(horizontal = 6.dp),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = { onDismiss() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF0554B9)
                ),
                border = BorderStroke(1.dp, Color(0xFF0554B9)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("No",
                    modifier = Modifier.padding(horizontal = 6.dp),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    )
            }
        },
        containerColor = Color.White
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewRenameFileDialog() {
    RenameFileDialog(
        currentFileName = "1421.pdf",
        onRename = { newName ->
            println("Renaming to: $newName")
        },
        onDismiss = {
            println("Dialog dismissed")
        }
    )
}