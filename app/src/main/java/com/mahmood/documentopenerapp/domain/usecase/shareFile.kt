package com.mahmood.documentopenerapp.domain.usecase

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

fun shareFile(context: Context, fileUri: Uri, fileName: String) {
    try {
        val fileType = context.contentResolver.getType(fileUri) ?: "*/*"

        // Create a content URI that other apps can access using FileProvider
        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            // We need a file from the Uri
            copyUriToTempFile(context, fileUri, fileName)
        )

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_STREAM, contentUri)
            type = fileType
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        }

        // Launch the chooser dialog
        val chooserIntent = Intent.createChooser(shareIntent, "Share $fileName")
        context.startActivity(chooserIntent)
    } catch (e: Exception) {
        Toast.makeText(context, "Unable to share this file: ${e.message}", Toast.LENGTH_SHORT).show()
        Log.e("DocumentRow", "Error sharing file", e)
        println(e)
    }
}

// Helper function to create a temporary file from a Uri
private fun copyUriToTempFile(context: Context, sourceUri: Uri, fileName: String): File {
    val tempFile = File(context.cacheDir, fileName)

    context.contentResolver.openInputStream(sourceUri)?.use { input ->
        FileOutputStream(tempFile).use { output ->
            input.copyTo(output)
        }
    }

    return tempFile
}