package com.mahmood.universalFileViewer.presentation.screens.excel

data class ExcelData(
    val sheetName: String,
    var rows: List<List<String>>
)