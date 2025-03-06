package com.mahmood.documentopenerapp.presentation.screens.doc

data class DocumentContent(
    val elements: List<DocumentElement>,
    val errorMessage: String? = null
)