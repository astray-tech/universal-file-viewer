package com.mahmood.universalFileViewer.domain.usecase

import android.content.Context
import android.content.Intent

fun shareApp(context: Context) {
    val text = """
        Discover the Universal File Viewer app! View and convert files effortlessly:
        ✅ PDF to Image & Image to PDF
        ✅ Open and View PDF, DOC, PPT, XLS, TXT, JSON, GIF, and Images
        ✅ Smooth and Fast PDF Viewer
        ✅ Simple and User-friendly Interface
        
        Get it now on Play Store: https://play.google.com/store/apps/details?id=com.mahmood.universalFileViewer
    """.trimIndent()

    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }

    if (shareIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(shareIntent)
    }
}
