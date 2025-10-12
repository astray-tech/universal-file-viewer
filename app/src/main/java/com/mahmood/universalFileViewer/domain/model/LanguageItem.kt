package com.mahmood.universalFileViewer.domain.model

data class LanguageItem(
    val code: String,        // Language code (e.g., "en", "id", "th", "uk")
    val nameResId: String,      // Resource ID for the language name
    val flagIcon: Int        // Resource ID for the flag icon
)
