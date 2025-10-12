package com.mahmood.universalFileViewer.domain.model


data class FileStats(
    val pdfCount: Int = 0,
    val pptCount: Int = 0,
    val docCount: Int = 0,
    val txtCount: Int = 0,
    val imageCount: Int = 0,
    val gifCount: Int = 0,
    val jsonCount: Int = 0,
    val mp4Count: Int = 0,
    val xlsCount: Int = 0,
    val totalSize: Long = 0,
    val allFilesCount: Int = 0
)


