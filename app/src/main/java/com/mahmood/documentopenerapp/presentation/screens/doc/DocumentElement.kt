package com.mahmood.documentopenerapp.presentation.screens.doc

import androidx.compose.ui.text.AnnotatedString

sealed class DocumentElement {
    data class Text(val content: String) : DocumentElement()
    data class Image(val imageData: ByteArray) : DocumentElement()
}
