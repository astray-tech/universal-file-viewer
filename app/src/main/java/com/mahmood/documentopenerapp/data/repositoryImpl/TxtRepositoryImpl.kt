package com.mahmood.documentopenerapp.data.repositoryImpl

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.mahmood.documentopenerapp.domain.repository.FileRepository
import com.mahmood.documentopenerapp.domain.repository.TxtViewerRepository
import java.io.BufferedReader
import java.io.InputStreamReader

class TxtRepositoryImpl(private val context: Context) : TxtViewerRepository {

    override fun readTextFile(uri: Uri): String {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            inputStream?.use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
                    reader.readText()
                }
            } ?: "Error reading file"
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }

    override fun getFileName(uri: Uri): String? {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        return cursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            it.moveToFirst()
            it.getString(nameIndex)
        }
    }
}