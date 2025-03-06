package com.mahmood.documentopenerapp.presentation.screens.doc

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import org.apache.poi.xwpf.usermodel.*
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.mahmood.documentopenerapp.presentation.screens.doc.lib.CustomDocViewerActivity
import com.mahmood.documentopenerapp.presentation.screens.doc.lib.copyFileToCache
import java.io.File


@Composable
fun DocumentViewerScreen(context: Context, uri: Uri) {
    val context = LocalContext.current
    val activity = context as? AppCompatActivity

    var pickedDocUri by remember { mutableStateOf<Uri?>(uri) }
    var docFilePath by remember { mutableStateOf<String?>(null) }



    // Process external URI if provided
    LaunchedEffect(uri) {
        docFilePath?.let { path ->
            val fileUri = Uri.fromFile(File(path))

            activity?.let {
                CustomDocViewerActivity.launchCustomDocViewer(
                    activity = it,
                    docSourceType = 1,
                    path = fileUri.toString()
                )
            }
        }
    }
}

fun ByteArray.decodeImage(): ImageBitmap? {
    return try {
        android.graphics.BitmapFactory.decodeByteArray(this, 0, size)?.asImageBitmap()
    } catch (e: Exception) {
        Log.e("DocumentViewer", "Error decoding image", e)
        null
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onNavigate: (Boolean) -> Unit,
    resultsCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Search...") }
        )
        if (resultsCount > 0) {
            Text(
                "Results: $resultsCount",
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(onClick = { onNavigate(false) }) {
                Text("↑")
            }
            IconButton(onClick = { onNavigate(true) }) {
                Text("↓")
            }
        }
    }
}

@Composable
fun TableElement(
    rows: List<List<AnnotatedString>>,
    scale: Float
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { cell ->
                        Text(
                            text = cell,
                            fontSize = (14 * scale).sp,
                            modifier = Modifier
                                .weight(1f)
                                .padding(4.dp)
                        )
                    }
                }
                Divider()
            }
        }
    }
}

@Composable
fun ImageElement(
    imageData: ByteArray,
    scale: Float
) {
    AsyncImage(
        model = imageData,
        contentDescription = "Document image",
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .scale(scale)
    )
}

//suspend fun loadDocument(context: Context, uri: Uri): DocumentContent {
//    return withContext(Dispatchers.IO) {
//        try {
//            val inputStream = context.contentResolver.openInputStream(uri)
//            inputStream?.use { stream ->
//                when {
//                    uri.toString().endsWith(".docx", ignoreCase = true) -> {
//                        val document = XWPFDocument(stream)
//                        val elements = mutableListOf<DocumentElement>()
//
//                        document.bodyElements.forEach { element ->
//                            when (element) {
//                                is XWPFParagraph -> {
//                                    elements.add(DocumentElement.Paragraph(
//                                        convertParagraphToAnnotatedString(element)
//                                    ))
//                                }
//                                is XWPFTable -> {
//                                    elements.add(DocumentElement.Table(
//                                        convertTableToAnnotatedStrings(element)
//                                    ))
//                                }
//                                is XWPFPicture -> {
//                                    element.getPictureData()?.data?.let { imageData ->
//                                        elements.add(DocumentElement.Image(imageData))
//                                    }
//                                }
//                            }
//                        }
//
//                        document.close()
//                        DocumentContent(elements)
//                    }
//                    uri.toString().endsWith(".doc", ignoreCase = true) -> {
//                        val document = HWPFDocument(stream)
//                        val elements = mutableListOf<DocumentElement>()
//
//                        // Process the main text range
//                        val range = document.range
//
//                        // Extract tables and paragraphs
//                        var currentParagraph = 0
//                        while (currentParagraph < range.numParagraphs()) {
//                            val paragraph = range.getParagraph(currentParagraph)
//
//                            if (paragraph.isInTable) {
//                                // We found a table, let's process it
//                                val rows = mutableListOf<List<AnnotatedString>>()
//
//                                var rowIdx = 0
//                                while (currentParagraph < range.numParagraphs() &&
//                                    range.getParagraph(currentParagraph).isInTable) {
//                                    val cell = range.getParagraph(currentParagraph)
//
//                                    // If this is the start of a new row
//                                    if (cell.isTableRowEnd) {
//                                        rowIdx++
//                                    }
//
//                                    // Ensure we have a list for this row
//                                    while (rows.size <= rowIdx) {
//                                        rows.add(mutableListOf())
//                                    }
//
//                                    // Add cell content to current row
//                                    (rows[rowIdx] as MutableList<AnnotatedString>).add(
//                                        buildAnnotatedString {
//                                            append(cell.text().trim())
//                                        }
//                                    )
//
//                                    currentParagraph++
//                                }
//
//                                if (rows.isNotEmpty()) {
//                                    elements.add(DocumentElement.Table(rows))
//                                }
//                            } else {
//                                // Regular paragraph
//                                val text = paragraph.text().trim()
//                                if (text.isNotEmpty()) {
//                                    elements.add(DocumentElement.Paragraph(
//                                        buildAnnotatedString {
//                                            append(text)
//                                        }
//                                    ))
//                                }
//                                currentParagraph++
//                            }
//                        }
//
//                        document.close()
//                        DocumentContent(elements)
//                    }
//                    else -> DocumentContent(
//                        elements = emptyList(),
//                        error = "Unsupported file format"
//                    )
//                }
//            } ?: DocumentContent(
//                elements = emptyList(),
//                error = "Could not open file"
//            )
//        } catch (e: Exception) {
//            DocumentContent(
//                elements = emptyList(),
//                error = "Error reading document: ${e.localizedMessage}"
//            )
//        }
//    }
//}
