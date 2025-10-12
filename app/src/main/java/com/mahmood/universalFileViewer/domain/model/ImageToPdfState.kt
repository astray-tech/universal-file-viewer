package com.mahmood.universalFileViewer.domain.model

import android.graphics.Bitmap

data class ImageToPdfState(
    val allImages: List<Bitmap> = emptyList(),
    val selectedImages: Set<FileInfo> = emptySet(),
    val croppedImages: Map<FileInfo, Bitmap> = emptyMap(),
    val isLoading: Boolean = false,
    val success: Boolean = false,
    val lastConvertedFileName: String = ""
)