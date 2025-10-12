package com.mahmood.universalFileViewer.presentation.screens.excel

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ExcelToolbar(
    sheets: List<String>,
    selectedSheet: Int,
    onSheetSelected: (Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            sheets.forEachIndexed { index, sheetName ->
                TabButton(
                    text = sheetName,
                    selected = index == selectedSheet,
                    onClick = { onSheetSelected(index) }
                )
            }
        }
    }
}


