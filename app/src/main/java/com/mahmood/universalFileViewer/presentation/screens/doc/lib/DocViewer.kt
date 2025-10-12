package com.mahmood.universalFileViewer.presentation.screens.doc.lib

import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

fun copyFileToCache(context: android.content.Context, uri: Uri): String? {
    val contentResolver = context.contentResolver
    val fileName = getFileName(contentResolver, uri) ?: "temp_doc.docx"
    val cacheFile = File(context.cacheDir, fileName)

    try {
        val inputStream: InputStream? = contentResolver.openInputStream(uri)
        val outputStream = FileOutputStream(cacheFile)
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        return cacheFile.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return null
}


fun getFileName(contentResolver: android.content.ContentResolver, uri: Uri): String? {
    var name: String? = null
    val cursor = contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        if (it.moveToFirst()) {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1) {
                name = it.getString(nameIndex)
            }
        }
    }
    return name
}