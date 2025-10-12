package com.mahmood.universalFileViewer.presentation.screens.excel

//import android.content.Context
//import android.net.Uri
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.withContext
//import org.apache.poi.hssf.usermodel.HSSFWorkbook
//import org.apache.poi.ss.usermodel.Cell
//import org.apache.poi.ss.usermodel.CellType
//import org.apache.poi.xssf.usermodel.XSSFWorkbook
//import java.io.BufferedInputStream
//import java.io.ByteArrayOutputStream
//import java.text.SimpleDateFormat
//import java.util.Locale
//
//class ExcelViewModel : ViewModel() {
//    private val _excelData = MutableStateFlow<List<ExcelData>>(emptyList())
//    val excelData: StateFlow<List<ExcelData>> = _excelData
//
//    fun processExcelFile(context: Context, uri: Uri) {
//        viewModelScope.launch {
//            val data = withContext(Dispatchers.IO) {
//                parseExcelFile(context, uri)
//            }
//            _excelData.value = data
//        }
//    }
//
//    private fun parseExcelFile(context: Context, uri: Uri): List<ExcelData> {
//        val sheets = mutableListOf<ExcelData>()
//
//        try {
//            // Read the entire input stream into a byte array
//            val byteArrayOutputStream = ByteArrayOutputStream()
//            context.contentResolver.openInputStream(uri)?.use { inputStream ->
//                val buffer = ByteArray(1024)
//                var len: Int
//                while (inputStream.read(buffer).also { len = it } > 0) {
//                    byteArrayOutputStream.write(buffer, 0, len)
//                }
//            }
//
//            // Create input streams from the byte array
//            val byteArray = byteArrayOutputStream.toByteArray()
//            val bufferedInputStream = BufferedInputStream(byteArray.inputStream())
//
//            // Try to parse as XLS first
//            val workbook = try {
//                HSSFWorkbook(bufferedInputStream)
//            } catch (e: Exception) {
//                // If XLS fails, try XLSX
//                XSSFWorkbook(byteArray.inputStream())
//            }
//
//            for (sheetIndex in 0 until workbook.numberOfSheets) {
//                val sheet = workbook.getSheetAt(sheetIndex)
//                val rows = mutableListOf<List<String>>()
//
//                // Iterate through rows
//                for (rowIndex in 0..sheet.lastRowNum) {
//                    val row = sheet.getRow(rowIndex)
//                    if (row != null) {
//                        val cellValues = mutableListOf<String>()
//
//                        // Iterate through cells in the row
//                        for (cellIndex in 0 until row.lastCellNum) {
//                            val cell = row.getCell(cellIndex)
//                            cellValues.add(getCellValueAsString(cell))
//                        }
//
//                        rows.add(cellValues)
//                    }
//                }
//
//                sheets.add(ExcelData(sheet.sheetName, rows))
//            }
//
//            // Close the workbook
//            workbook.close()
//        } catch (e: Exception) {
//            // Log the error or handle it appropriately
//            e.printStackTrace()
//        }
//
//        return sheets
//    }
//
//    private fun getCellValueAsString(cell: Cell?): String {
//        if (cell == null) return ""
//
//        return try {
//            when (cell.cellType) {
//                CellType.STRING -> cell.stringCellValue ?: ""
//                CellType.NUMERIC -> {
//                    // Check if it's a date
//                    val cellValue = cell.numericCellValue
//                    if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
//                        // Format date if needed
//                        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
//                        dateFmt.format(cell.dateCellValue)
//                    } else {
//                        // For numeric values
//                        cellValue.toString()
//                    }
//                }
//                CellType.BOOLEAN -> cell.booleanCellValue.toString()
//                CellType.FORMULA -> {
//                    try {
//                        cell.stringCellValue
//                    } catch (e: Exception) {
//                        cell.numericCellValue.toString()
//                    }
//                }
//                CellType.BLANK -> ""
//                CellType.ERROR -> ""
//                else -> cell.toString()
//            }
//        } catch (e: Exception) {
//            // Fallback
//            ""
//        }
//    }
//}
