package com.mahmood.universalFileViewer.presentation.screens.excel

fun getExcelColumnName(index: Int): String {
    var columnName = ""
    var tempIndex = index
    while (tempIndex >= 0) {
        columnName = ('A' + (tempIndex % 26)) + columnName
        tempIndex = tempIndex / 26 - 1
    }
    return columnName
}