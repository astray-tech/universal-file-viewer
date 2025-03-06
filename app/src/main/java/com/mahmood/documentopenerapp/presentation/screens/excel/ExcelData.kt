package com.mahmood.documentopenerapp.presentation.screens.excel

data class ExcelData(
    val sheetName: String,
    var rows: List<List<String>>
)