package com.mahmood.documentopenerapp.domain.model

import android.graphics.Bitmap
import android.graphics.PointF
import android.graphics.RectF
import androidx.compose.ui.graphics.Color

enum class PdfEditTool {
    NONE,
    TEXT_SELECT,
    HIGHLIGHT,
    UNDERLINE,
    STRIKETHROUGH,
    ADD_TEXT,
    DRAW
}

data class SelectedText(
    val text: String,
    val pageIndex: Int,
    val boundingBox: RectF
)

sealed class PdfAnnotation {
    abstract val pageIndex: Int

    data class Text(
        override val pageIndex: Int,
        val position: PointF,
        val text: String,
        val color: Color
    ) : PdfAnnotation()

    data class Highlight(
        override val pageIndex: Int,
        val boundingBox: RectF,
        val color: Color
    ) : PdfAnnotation()

    data class Underline(
        override val pageIndex: Int,
        val boundingBox: RectF,
        val color: Color
    ) : PdfAnnotation()

    data class Strikethrough(
        override val pageIndex: Int,
        val boundingBox: RectF,
        val color: Color
    ) : PdfAnnotation()

    data class Drawing(
        override val pageIndex: Int,
        val paths: List<Pair<PointF, PointF>>,
        val color: Color,
        val lineWidth: Float
    ) : PdfAnnotation()
}


//data class PdfPage(
//    val pageNumber: Int,
//    val bitmap: Bitmap,
//    var isSelected: Boolean = false
//)
