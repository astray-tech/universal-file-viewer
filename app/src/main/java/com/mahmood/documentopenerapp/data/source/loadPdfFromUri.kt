package com.mahmood.documentopenerapp.data.source

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

suspend fun loadPdfFromUri(context: Context, uri: Uri): List<Bitmap> = withContext(Dispatchers.IO) {
    val contentResolver = context.contentResolver
    val input = when (uri.scheme) {
        ContentResolver.SCHEME_CONTENT -> contentResolver.openFileDescriptor(uri, "r")
        ContentResolver.SCHEME_FILE -> ParcelFileDescriptor.open(
            File(uri.path),
            ParcelFileDescriptor.MODE_READ_ONLY
        )
        else -> throw IllegalArgumentException("Unsupported URI scheme: ${uri.scheme}")
    }

    input?.use { parcelFileDescriptor ->
        val renderer = PdfRenderer(parcelFileDescriptor)
        val pages = mutableListOf<Bitmap>()

        // Only load first few pages initially
        val pagesToLoad = minOf(renderer.pageCount, 5)
        for (i in 0 until pagesToLoad) {
            renderer.openPage(i).use { page ->
                val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                pages.add(bitmap)
            }
        }
        renderer.close()
        pages
    } ?: throw IOException("Could not open PDF file")
}
