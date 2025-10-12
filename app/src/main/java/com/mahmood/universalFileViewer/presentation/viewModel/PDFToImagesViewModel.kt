package com.mahmood.universalFileViewer.presentation.viewModel

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahmood.universalFileViewer.domain.model.PdfPage
import com.mahmood.universalFileViewer.presentation.screens.pdftoimg.ImageFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class PdfToImagesViewModel : ViewModel() {
    var pdfUri by mutableStateOf<Uri?>(null)
    var pdfPages = mutableStateListOf<PdfPage>()
    var convertedImageUris = mutableStateListOf<Uri>()
    var selectedFormat by mutableStateOf<ImageFormat>(ImageFormat.JPG)

    fun loadPdfPages(context: Context, uri: Uri) {
        pdfUri = uri
        pdfPages.clear()

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    val input = context.contentResolver.openFileDescriptor(uri, "r")
                    input?.use { parcelFileDescriptor ->
                        val renderer = PdfRenderer(parcelFileDescriptor)
                        for (i in 0 until renderer.pageCount) {
                            renderer.openPage(i).use { page ->
                                val bitmap = Bitmap.createBitmap(
                                    page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888
                                )
                                page.render(
                                    bitmap,
                                    null,
                                    null,
                                    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                                )
                                pdfPages.add(PdfPage(i + 1, bitmap))
                            }
                        }
                        renderer.close()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun togglePageSelection(pageNumber: Int) {
        val index = pdfPages.indexOfFirst { it.pageNumber == pageNumber }
        if (index != -1) {
            pdfPages[index] = pdfPages[index].copy(isSelected = !pdfPages[index].isSelected)
        }
    }

    fun getSelectedPages(): List<PdfPage> {
        return pdfPages.filter { it.isSelected }
    }

    fun convertToImages(context: Context, format: ImageFormat) {
        convertedImageUris.clear()
        selectedFormat = format
        val selectedPages = getSelectedPages()

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                for (page in selectedPages) {
                    val filename = "pdf_page_${page.pageNumber}_${System.currentTimeMillis()}"
                    val extension = when (format) {
                        ImageFormat.JPG -> ".jpg"
                        ImageFormat.PNG -> ".png"
                    }

                    // Create a new bitmap with a white background
                    val bitmapWithBg = Bitmap.createBitmap(page.bitmap.width, page.bitmap.height, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmapWithBg)
                    canvas.drawColor(Color.WHITE) // Fill with white
                    canvas.drawBitmap(page.bitmap, 0f, 0f, null) // Draw the original bitmap on top

                    // Save to cache
                    val cacheFile = File(context.cacheDir, "$filename$extension")
                    FileOutputStream(cacheFile).use { out ->
                        bitmapWithBg.compress(
                            when (format) {
                                ImageFormat.JPG -> Bitmap.CompressFormat.JPEG
                                ImageFormat.PNG -> Bitmap.CompressFormat.PNG
                            },
                            90,
                            out
                        )
                    }

                    convertedImageUris.add(Uri.fromFile(cacheFile))
                }
            }
        }
    }


    fun saveToGallery(context: Context) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                convertedImageUris.forEach { uri ->
                    try {
                        val bitmap = android.graphics.BitmapFactory.decodeFile(uri.path)
                        val filename = "PDF_Image_${System.currentTimeMillis()}"

                        // Use the correct MIME type based on selected format
                        val mimeType = when (selectedFormat) {
                            ImageFormat.JPG -> "image/jpeg"
                            ImageFormat.PNG -> "image/png"
                        }

                        val extension = when (selectedFormat) {
                            ImageFormat.JPG -> ".jpg"
                            ImageFormat.PNG -> ".png"
                        }

                        val contentValues = ContentValues().apply {
                            put(MediaStore.Images.Media.DISPLAY_NAME, "$filename$extension")
                            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                            put(MediaStore.Images.Media.DATE_ADDED, System.currentTimeMillis())
                        }

                        val resolver = context.contentResolver
                        val imageUri = resolver.insert(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            contentValues
                        )

                        imageUri?.let {
                            resolver.openOutputStream(it)?.use { output ->
                                bitmap.compress(
                                    when (selectedFormat) {
                                        ImageFormat.JPG -> Bitmap.CompressFormat.JPEG
                                        ImageFormat.PNG -> Bitmap.CompressFormat.PNG
                                    },
                                    90,
                                    output
                                )
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    fun shareImages(context: Context) {
        if (convertedImageUris.isEmpty()) return

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND_MULTIPLE
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(convertedImageUris))
            // Use correct MIME type for sharing
            type = when (selectedFormat) {
                ImageFormat.JPG -> "image/jpeg"
                ImageFormat.PNG -> "image/png"
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Share Images"))
    }
}