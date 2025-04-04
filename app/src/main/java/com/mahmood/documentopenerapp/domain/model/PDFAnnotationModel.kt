package com.mahmood.documentopenerapp.domain.model

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

// Edit modes
enum class EditMode {
    NONE,
    ADD_TEXT,
    HIGHLIGHT,
    UNDERLINE
}

// PDF annotation models
//sealed class PdfAnnotation {
//    data class TextAnnotation(
//        val text: String,
//        val position: Offset,
//        val textSize: Float,
//        val color: Color
//    ) : PdfAnnotation()
//
//    data class HighlightAnnotation(
//        val startPosition: Offset,
//        val endPosition: Offset,
//        val color: Color
//    ) : PdfAnnotation()
//
//    data class UnderlineAnnotation(
//        val startPosition: Offset,
//        val endPosition: Offset,
//        val color: Color
//    ) : PdfAnnotation()
//}

// Model to represent a PDF page with rendered bitmap and annotations
data class PdfPage(
    val pageNumber: Int,
    val bitmap: Bitmap,
    val isSelected: Boolean = false
)

// Helper class for text selection
data class TextSelection(
    val pageIndex: Int,
    val startPosition: Offset,
    val endPosition: Offset,
    val selectedText: String = ""
)