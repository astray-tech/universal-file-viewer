package com.mahmood.documentopenerapp.presentation.screens.excel

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ExcelGrid(sheetData: ExcelData, searchQuery: String) {
    val horizontalScrollState = rememberScrollState()
    val verticalScrollState = rememberLazyListState()
    var selectedCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    Column {
        // Column Headers (Fixed at the top)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .horizontalScroll(horizontalScrollState)
                .background(ExcelColors.HeaderBackground)
        ) {
            // Empty Box for Row Headers alignment
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .height(30.dp)
                    .border(0.5.dp, ExcelColors.GridLine)
                    .background(ExcelColors.HeaderBackground)
            )

            sheetData.rows.firstOrNull()?.forEachIndexed { index, _ ->
                ColumnHeader(index, onClick = { sortColumn(sheetData, index) })
            }
        }

        // Main Grid with Row Headers & Data Cells
        LazyColumn(state = verticalScrollState) {
            itemsIndexed(sheetData.rows) { rowIndex, row ->
                Row(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
                    // Row Header (Fixed)
                    RowHeader(rowIndex + 1)

                    // Row Cells
                    row.forEachIndexed { colIndex, cellValue ->
                        val isSelected = selectedCell == Pair(rowIndex, colIndex)
                        val matchesSearch = searchQuery.isNotEmpty() && cellValue.contains(searchQuery, ignoreCase = true)

                        Cell(
                            value = cellValue,
                            isSelected = isSelected,
                            isHighlighted = matchesSearch,  // Highlight matching text
                            onClick = { selectedCell = Pair(rowIndex, colIndex) },
                            onDoubleClick = { editCellValue(sheetData, rowIndex, colIndex) }
                        )
                    }
                }
            }
        }
    }
}






fun sortColumn(sheetData: ExcelData, columnIndex: Int) {
    sheetData.rows = sheetData.rows.sortedBy { it.getOrNull(columnIndex) ?: "" }
}

fun editCellValue(sheetData: ExcelData, row: Int, col: Int) {
    // Implement cell value editing logic
}