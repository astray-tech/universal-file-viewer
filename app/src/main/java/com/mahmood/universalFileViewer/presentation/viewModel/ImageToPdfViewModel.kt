package com.mahmood.universalFileViewer.presentation.viewModel

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.provider.OpenableColumns
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahmood.universalFileViewer.domain.model.FileInfo
import com.mahmood.universalFileViewer.domain.model.ImageToPdfState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileDescriptor
import java.io.FileOutputStream
import java.io.IOException

class ImageToPdfViewModel : ViewModel() {
    private var _state = MutableStateFlow(ImageToPdfState())
    val state = _state.asStateFlow()

    private var savedPdfUri: Uri? = null

    fun onImagesSelected(uris: List<Uri>, context: Context) {
        Log.d("ImageToPdfViewModel", "onImagesSelected called with ${uris.size} URIs")
        viewModelScope.launch {
            // IMPORTANT FIX: Make sure to update both allImages AND selectedImages
            val newList = _state.value.allImages.toMutableList()
            val selectedImageInfos = mutableSetOf<FileInfo>()

            uris.forEach { uri ->
                try {
                    val bitmap = uriToBitmap(uri, context)
                    if (bitmap != null) {
                        newList.add(bitmap)

                        // Also create a FileInfo and add it to selectedImages
                        val fileName = getFileName(uri, context) ?: "Unknown"
                        val mimeType = context.contentResolver.getType(uri) ?: "image/*"
                        val fileInfo = FileInfo(
                            name = fileName,
                            uri = uri,
                            mimeType = mimeType,
                            size = getFileSize(uri, context) ?: 0,
                            lastModified = System.currentTimeMillis()
                        )
                        selectedImageInfos.add(fileInfo)
                    }
                } catch (e: Exception) {
                    Log.e("ImageToPdfViewModel", "Error loading image: ${e.message}")
                }
            }

            _state.value = state.value.copy(
                allImages = newList,
                selectedImages = selectedImageInfos  // Make sure to update selected images too
            )

            Log.d("ImageToPdfViewModel", "Updated state: allImages=${newList.size}, selectedImages=${selectedImageInfos.size}")
        }
    }
    fun clearSelections() {
        _state.update { it.copy(selectedImages = emptySet()) }
    }
    // Helper function to get file name from URI
    private fun getFileName(uri: Uri, context: Context): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        result = it.getString(nameIndex)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/')
            if (cut != -1) {
                result = result?.substring(cut!! + 1)
            }
        }
        return result
    }

    // Helper function to get file size
    private fun getFileSize(uri: Uri, context: Context): Long? {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIndex != -1) {
                    return it.getLong(sizeIndex)
                }
            }
        }
        return null
    }

    fun toggleImageSelection(fileInfo: FileInfo) {
        viewModelScope.launch {
            val currentSelections = _state.value.selectedImages.toMutableSet()
            if (currentSelections.contains(fileInfo)) {
                currentSelections.remove(fileInfo)
            } else {
                currentSelections.add(fileInfo)
            }
            _state.value = state.value.copy(
                selectedImages = currentSelections
            )
        }
    }

    fun getSelectedFileInfos(): List<FileInfo> {
        return _state.value.selectedImages.toList()
    }

    fun getSelectedImageBitmap(fileInfo: FileInfo, context: Context): Bitmap? {
        return if (_state.value.croppedImages.containsKey(fileInfo)) {
            _state.value.croppedImages[fileInfo]
        } else {
            // Convert URI to bitmap on demand
            runBlocking {
                uriToBitmap(fileInfo.uri, context)
            }
        }
    }

    fun updateCroppedImage(fileInfo: FileInfo, croppedBitmap: Bitmap) {
        viewModelScope.launch {
            val currentCroppedImages = _state.value.croppedImages.toMutableMap()
            currentCroppedImages[fileInfo] = croppedBitmap

            _state.value = state.value.copy(
                croppedImages = currentCroppedImages
            )
        }
    }

    fun rotateImage(fileInfo: FileInfo, context: Context) {
        viewModelScope.launch {
            val bitmap = if (_state.value.croppedImages.containsKey(fileInfo)) {
                _state.value.croppedImages[fileInfo]!!
            } else {
                uriToBitmap(fileInfo.uri, context) ?: return@launch
            }

            // Rotate bitmap by 90 degrees
            val matrix = Matrix()
            matrix.postRotate(90f)
            val rotatedBitmap = Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
            )

            val currentCroppedImages = _state.value.croppedImages.toMutableMap()
            currentCroppedImages[fileInfo] = rotatedBitmap

            _state.value = state.value.copy(
                croppedImages = currentCroppedImages
            )
        }
    }

    fun getImagesToConvert(context: Context): List<Bitmap> {
        val selectedImages = _state.value.selectedImages
        Log.d("ImageToPdfViewModel", "getImagesToConvert - Selected images: ${selectedImages.size}")

        return selectedImages.mapNotNull { fileInfo ->
            try {
                if (_state.value.croppedImages.containsKey(fileInfo)) {
                    _state.value.croppedImages[fileInfo]
                } else {
                    runBlocking {
                        val bitmap = uriToBitmap(fileInfo.uri, context)
                        if (bitmap == null) {
                            Log.e("ImageToPdfViewModel", "Failed to load bitmap for ${fileInfo.name}")
                        }
                        bitmap
                    }
                }
            } catch (e: Exception) {
                Log.e("ImageToPdfViewModel", "Error getting bitmap: ${e.message}")
                null
            }
        }
    }

    fun requestPdfConversion(fileName: String, context: Context, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _state.value = state.value.copy(isLoading = true)

            try {
                // Create directory if it doesn't exist
                val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                if (directory?.exists() != true) {
                    directory?.mkdirs()
                }

                val pdfFile = File(directory, "$fileName.pdf")
                Log.d("ImageToPdfViewModel", "Saving PDF to: ${pdfFile.absolutePath}")

                val images = getImagesToConvert(context)
                Log.d("ImageToPdfViewModel", "Creating PDF with ${images.size} images")

                if (images.isEmpty()) {
                    throw IllegalStateException("No images available for conversion")
                }

                val outputStream = FileOutputStream(pdfFile)
                createPdf(images, outputStream)

                // Save the URI for later use
                savedPdfUri = FileProvider.getUriForFile(
                    context,
                    context.packageName + ".fileprovider",
                    pdfFile
                )

                _state.value = state.value.copy(
                    isLoading = false,
                    success = true,
                    lastConvertedFileName = fileName
                )

                Log.d("ImageToPdfViewModel", "PDF creation successful: ${pdfFile.absolutePath}")
                onComplete(true)
            } catch (e: Exception) {
                Log.e("ImageToPdfViewModel", "PDF creation failed: ${e.message}", e)
                _state.value = state.value.copy(
                    isLoading = false,
                    success = false
                )
                e.printStackTrace()
                onComplete(false)
            }
        }
    }

    fun openPdf(context: Context, fileName: String) {
        savedPdfUri?.let { uri ->
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            context.startActivity(intent)
        } ?: run {
            // Try to find the file and open it
            val pdfFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "$fileName.pdf")
            if (pdfFile.exists()) {
                val uri = FileProvider.getUriForFile(
                    context,
                    context.packageName + ".fileprovider",
                    pdfFile
                )
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                }
                context.startActivity(intent)
            }
        }
    }

    fun sharePdf(context: Context, fileName: String) {
        savedPdfUri?.let { uri ->
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                type = "application/pdf"
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share PDF"))
        } ?: run {
            // Try to find the file and share it
            val pdfFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "$fileName.pdf")
            if (pdfFile.exists()) {
                val uri = FileProvider.getUriForFile(
                    context,
                    context.packageName + ".fileprovider",
                    pdfFile
                )
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_STREAM, uri)
                    type = "application/pdf"
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share PDF"))
            }
        }
    }

    private suspend fun createPdf(bitmaps: List<Bitmap>, stream: FileOutputStream) {
        withContext(Dispatchers.IO) {
            if (bitmaps.isEmpty()) {
                throw IllegalArgumentException("No images to convert to PDF")
            }

            val document = PdfDocument()
            bitmaps.forEachIndexed { index, bitmap ->
                val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, index + 1).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas
                val paint = Paint()
                canvas.drawBitmap(bitmap, 0F, 0F, paint)
                document.finishPage(page)
            }
            try {
                document.writeTo(stream)
                Log.d("ImageToPdfViewModel", "PDF document written successfully")
            } catch (e: Exception) {
                Log.e("ImageToPdfViewModel", "Error writing PDF: ${e.message}")
                throw e
            } finally {
                document.close()
                stream.close()
            }
        }
    }

    private suspend fun uriToBitmap(uri: Uri, context: Context): Bitmap? {
        return withContext(Dispatchers.IO) {
            try {
                val parcelFileDescriptor = context.contentResolver.openFileDescriptor(uri, "r")
                val fileDescriptor: FileDescriptor = parcelFileDescriptor!!.fileDescriptor
                val image = BitmapFactory.decodeFileDescriptor(fileDescriptor)
                parcelFileDescriptor.close()
                return@withContext image
            } catch (e: IOException) {
                Log.e("ImageToPdfViewModel", "Error loading bitmap from URI: ${e.message}")
                e.printStackTrace()
            }
            null
        }
    }
}

