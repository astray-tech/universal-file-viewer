package com.mahmood.universalFileViewer.presentation.screens.excel

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) ExcelColors.SelectedCell else ExcelColors.HeaderBackground
        ),
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .height(32.dp)
    ) {
        Text(
            text = text,
            color = ExcelColors.HeaderText,
            fontSize = 12.sp
        )
    }
}