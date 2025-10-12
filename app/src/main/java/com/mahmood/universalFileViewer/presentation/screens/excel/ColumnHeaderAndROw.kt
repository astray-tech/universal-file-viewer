package com.mahmood.universalFileViewer.presentation.screens.excel

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ColumnHeader(index: Int, onClick: () -> Unit) {
    val columnName = getExcelColumnName(index)
    Box(
        modifier = Modifier
            .width(120.dp)
            .height(30.dp)
            .border(0.5.dp, ExcelColors.GridLine)
            .background(ExcelColors.HeaderBackground)
            .clickable(onClick = onClick), // Make the header clickable
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = columnName,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = ExcelColors.HeaderText
        )
    }
}


@Composable
fun RowHeader(rowNumber: Int) {
    Box(
        modifier = Modifier
            .width(50.dp)
            .height(25.dp)
            .border(0.5.dp, ExcelColors.GridLine)
            .background(ExcelColors.HeaderBackground),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = rowNumber.toString(),
            fontSize = 12.sp,
            color = ExcelColors.HeaderText
        )
    }
}
