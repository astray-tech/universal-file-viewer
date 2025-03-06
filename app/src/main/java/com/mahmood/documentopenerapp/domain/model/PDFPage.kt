package com.mahmood.documentopenerapp.domain.model

import android.graphics.Bitmap

data class PdfPage(
    val pageNumber: Int,
    val bitmap: Bitmap,
    var isSelected: Boolean = false
)
