package com.mahmood.documentopenerapp.presentation.screens.doc

import android.content.Context
import android.net.Uri
import android.util.Log
import org.apache.commons.compress.archivers.dump.InvalidFormatException
import org.apache.poi.hwpf.HWPFDocument
import org.apache.poi.hwpf.extractor.WordExtractor
import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.IOException
import java.io.InputStream

fun readDocumentFromUri(context: Context, uri: Uri): DocumentContent {
    return try {
        val mimeType = context.contentResolver.getType(uri)
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            when (mimeType) {
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> readDocx(inputStream)
                "application/msword" -> readDoc(inputStream)
                else -> DocumentContent(emptyList(), "Unsupported file format")
            }
        } ?: DocumentContent(emptyList(), "Unable to open file")
    } catch (e: Exception) {
        Log.e("DocumentViewer", "Error reading document", e)
        DocumentContent(emptyList(), "Error: ${e.localizedMessage}")
    }
}

private fun readDocx(inputStream: InputStream): DocumentContent {
    return try {
        val document = XWPFDocument(inputStream)
        val elements = mutableListOf<DocumentElement>()
        for (paragraph in document.paragraphs) {
            elements.add(DocumentElement.Text(paragraph.text))
            for (run in paragraph.runs) {
                for (picture in run.embeddedPictures) {
                    elements.add(DocumentElement.Image(picture.pictureData.data))
                }
            }
        }
        DocumentContent(elements)
    } catch (e: InvalidFormatException) {
        DocumentContent(emptyList(), "Invalid DOCX format")
    } catch (e: IOException) {
        DocumentContent(emptyList(), "Error reading DOCX file")
    }
}

private fun readDoc(inputStream: InputStream): DocumentContent {
    return try {
        val document = HWPFDocument(inputStream)
        val extractor = WordExtractor(document)
        val text = extractor.text
        DocumentContent(listOf(DocumentElement.Text(text)))
    } catch (e: IOException) {
        DocumentContent(emptyList(), "Error reading DOC file")
    }
}