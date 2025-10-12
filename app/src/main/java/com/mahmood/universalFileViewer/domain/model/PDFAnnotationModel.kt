package com.mahmood.universalFileViewer.domain.model

import android.graphics.Bitmap




// Model to represent a PDF page with rendered bitmap and annotations
data class PdfPage(
    val pageNumber: Int,
    val bitmap: Bitmap,
    val isSelected: Boolean = false
)

