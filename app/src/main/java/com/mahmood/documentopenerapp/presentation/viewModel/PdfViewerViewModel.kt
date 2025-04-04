package com.mahmood.documentopenerapp.presentation.viewModel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahmood.documentopenerapp.domain.model.EditMode
import com.mahmood.documentopenerapp.domain.model.PdfAnnotation
import com.mahmood.documentopenerapp.domain.model.PdfEditTool
import com.mahmood.documentopenerapp.domain.model.SelectedText

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.collections.set
import kotlin.collections.toMutableList
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

//class PdfViewerViewModel : ViewModel() {
//    // PDF document
//    private var pdfDocument: PDDocument? = null
//
//    // Editing state
//    private val _currentPage = MutableStateFlow(0)
//    val currentPage: StateFlow<Int> = _currentPage
//
//    private val _totalPages = MutableStateFlow(0)
//    val totalPages: StateFlow<Int> = _totalPages
//
//    private val _isLoading = MutableStateFlow(true)
//    val isLoading: StateFlow<Boolean> = _isLoading
//
//    private val _errorMessage = MutableStateFlow<String?>(null)
//    val errorMessage: StateFlow<String?> = _errorMessage
//
//    // PDF page renderings
//    private val _pageRenderings = mutableStateListOf<Bitmap?>()
//    val pageRenderings: List<Bitmap?> = _pageRenderings
//
//    // Annotations list for each page
//    private val _annotations = mutableStateMapOf<Int, MutableList<PdfAnnotation>>()
//    val annotations: Map<Int, List<PdfAnnotation>> = _annotations
//
//    // Current tool selection
//    private val _currentTool = MutableStateFlow(PdfEditTool.NONE)
//    val currentTool: StateFlow<PdfEditTool> = _currentTool
//
//    // Current color selection for annotations
//    private val _currentColor = MutableStateFlow(Color.Yellow)
//    val currentColor: StateFlow<Color> = _currentColor
//
//    // Current line width for drawing
//    private val _currentLineWidth = MutableStateFlow(5f)
//    val currentLineWidth: StateFlow<Float> = _currentLineWidth
//
//    // Scale for zooming
//    private val _scale = MutableStateFlow(1f)
//    val scale: StateFlow<Float> = _scale
//
//    private val _offsetX = MutableStateFlow(0f)
//    val offsetX: StateFlow<Float> = _offsetX
//
//    private val _offsetY = MutableStateFlow(0f)
//    val offsetY: StateFlow<Float> = _offsetY
//
//    // Text selection
//    private val _selectedText = MutableStateFlow<SelectedText?>(null)
//    val selectedText: StateFlow<SelectedText?> = _selectedText
//
//    // Temporary path for drawing
//    private val _currentDrawingPath = MutableStateFlow<List<Pair<PointF, PointF>>>(emptyList())
//    val currentDrawingPath: StateFlow<List<Pair<PointF, PointF>>> = _currentDrawingPath
//
//    override fun onCleared() {
//        closeDocument()
//        super.onCleared()
//    }
//
//    private fun closeDocument() {
//        pdfDocument?.close()
//        pdfDocument = null
//        _pageRenderings.clear()
//        _annotations.clear()
//    }
//
//    fun loadPdf(uri: Uri, context: Context) {
//        viewModelScope.launch {
//            try {
//                _isLoading.value = true
//                _errorMessage.value = null
//
//                // Close any existing document
//                closeDocument()
//
//                // Initialize PDFBox
//                PDFBoxResourceLoader.init(context.applicationContext)
//
//                // Load the PDF from the URI
//                val inputStream = context.contentResolver.openInputStream(uri)
//                pdfDocument = PDDocument.load(inputStream)
//
//                // Get the total number of pages
//                val pageCount = pdfDocument!!.numberOfPages
//                _totalPages.value = pageCount
//
//                // Initialize page renderings and annotations
//                _pageRenderings.clear()
//                for (i in 0 until pageCount) {
//                    _pageRenderings.add(null)
//                    _annotations[i] = mutableListOf()
//                }
//
//                // Set current page to the first page
//                _currentPage.value = 0
//
//                // Load first few pages
//                for (i in 0 until minOf(3, pageCount)) {
//                    renderPage(i)
//                }
//
//            } catch (e: Exception) {
//                _errorMessage.value = "Error loading PDF: ${e.message}"
//                e.printStackTrace()
//            } finally {
//                _isLoading.value = false
//            }
//        }
//    }
//
//    private fun renderPage(pageIndex: Int) {
//        if (pageIndex < 0 || pageIndex >= _totalPages.value || pdfDocument == null) {
//            return
//        }
//
//        viewModelScope.launch(Dispatchers.IO) {
//            try {
//                // Get the PDF page
//                val page = pdfDocument!!.getPage(pageIndex)
//
//                // Create PDFRenderer for this page
//                val renderer = PDFRenderer(pdfDocument)
//
//                // Render at a higher resolution for better quality
//                val scale = 2.0f
//                val bitmap = renderer.renderImage(pageIndex, scale)
//
//                // Update the rendering
//                _pageRenderings[pageIndex] = bitmap
//
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
//    }
//
//    fun onPageVisible(pageIndex: Int) {
//        if (_pageRenderings[pageIndex] == null) {
//            renderPage(pageIndex)
//        }
//
//        // Preload next pages
//        for (i in 1..2) {
//            val nextPage = pageIndex + i
//            if (nextPage < _totalPages.value && _pageRenderings[nextPage] == null) {
//                renderPage(nextPage)
//            }
//        }
//    }
//
//    fun setCurrentTool(tool: PdfEditTool) {
//        _currentTool.value = tool
//        // Clear selection when changing tools
//        if (tool != PdfEditTool.TEXT_SELECT && tool != PdfEditTool.HIGHLIGHT &&
//            tool != PdfEditTool.UNDERLINE && tool != PdfEditTool.STRIKETHROUGH) {
//            _selectedText.value = null
//        }
//        // Clear drawing path when not in drawing mode
//        if (tool != PdfEditTool.DRAW) {
//            _currentDrawingPath.value = emptyList()
//        }
//    }
//
//    fun setColor(color: Color) {
//        _currentColor.value = color
//    }
//
//    fun setLineWidth(width: Float) {
//        _currentLineWidth.value = width
//    }
//
//    fun updateZoomAndPan(scale: Float, offsetX: Float, offsetY: Float) {
//        _scale.value = scale
//        _offsetX.value = offsetX
//        _offsetY.value = offsetY
//    }
//
//    fun resetZoomAndPan() {
//        _scale.value = 1f
//        _offsetX.value = 0f
//        _offsetY.value = 0f
//    }
//
//    fun selectText(pageIndex: Int, start: PointF, end: PointF) {
//        if (currentTool.value == PdfEditTool.TEXT_SELECT ||
//            currentTool.value == PdfEditTool.HIGHLIGHT ||
//            currentTool.value == PdfEditTool.UNDERLINE ||
//            currentTool.value == PdfEditTool.STRIKETHROUGH) {
//
//            viewModelScope.launch(Dispatchers.IO) {
//                try {
//                    val page = pdfDocument?.getPage(pageIndex) ?: return@launch
//
//                    // Extract text from the PDF page at the given coordinates
//                    val pageSize = page.mediaBox
//                    val pageWidth = pageSize.width
//                    val pageHeight = pageSize.height
//
//                    // Convert screen coordinates to PDF coordinates
//                    val startX = start.x * pageWidth / _pageRenderings[pageIndex]!!.width
//                    val startY = pageHeight - (start.y * pageHeight / _pageRenderings[pageIndex]!!.height)
//                    val endX = end.x * pageWidth / _pageRenderings[pageIndex]!!.width
//                    val endY = pageHeight - (end.y * pageHeight / _pageRenderings[pageIndex]!!.height)
//
//                    // Get PDFTextStripper to extract text from the region
//                    val stripper = PDFTextStripper()
//                    stripper.startPage = pageIndex + 1
//                    stripper.endPage = pageIndex + 1
//
//                    // Set the region to extract text from
//                    val region = PDRectangle(
//                        min(startX, endX).toFloat(),
//                        min(startY, endY).toFloat(),
//                        abs(endX - startX).toFloat(),
//                        abs(endY - startY).toFloat()
//                    )
//
//                    // Extract text from the region
//                    val text = stripper.getText(pdfDocument)
//
//                    // Create a SelectedText object with page coordinates
//                    val selectedText = SelectedText(
//                        text = text,
//                        pageIndex = pageIndex,
//                        boundingBox = RectF(
//                            min(start.x, end.x),
//                            min(start.y, end.y),
//                            max(start.x, end.x),
//                            max(start.y, end.y)
//                        )
//                    )
//
//                    // Update the selected text
//                    _selectedText.value = selectedText
//
//                    // If the tool is HIGHLIGHT, UNDERLINE, or STRIKETHROUGH, apply it immediately
//                    when (currentTool.value) {
//                        PdfEditTool.HIGHLIGHT -> addHighlight(selectedText)
//                        PdfEditTool.UNDERLINE -> addUnderline(selectedText)
//                        PdfEditTool.STRIKETHROUGH -> addStrikethrough(selectedText)
//                        else -> { /* Do nothing */ }
//                    }
//
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                }
//            }
//        }
//    }
//
//    fun addDrawingPoint(start: PointF, end: PointF) {
//        if (currentTool.value == PdfEditTool.DRAW) {
//            val currentPath = _currentDrawingPath.value.toMutableList()
//            currentPath.add(Pair(start, end))
//            _currentDrawingPath.value = currentPath
//        }
//    }
//
//    fun finishDrawing() {
//        if (currentTool.value == PdfEditTool.DRAW && _currentDrawingPath.value.isNotEmpty()) {
//            val pageIndex = _currentPage.value
//            val path = _currentDrawingPath.value
//
//            // Create a new drawing annotation
//            val drawingAnnotation = PdfAnnotation.Drawing(
//                pageIndex = pageIndex,
//                paths = path.toList(),
//                color = _currentColor.value,
//                lineWidth = _currentLineWidth.value
//            )
//
//            // Add the annotation to the current page
//            val pageAnnotations = _annotations[pageIndex] ?: mutableListOf()
//            pageAnnotations.add(drawingAnnotation)
//            _annotations[pageIndex] = pageAnnotations.toMutableList()
//
//            // Clear the current drawing path
//            _currentDrawingPath.value = emptyList()
//
//            // Save the annotation to the PDF document
//            saveAnnotationToPdf(drawingAnnotation)
//        }
//    }
//
//    fun addText(pageIndex: Int, position: PointF, text: String) {
//        if (text.isBlank()) return
//
//        // Create a new text annotation
//        val textAnnotation = PdfAnnotation.Text(
//            pageIndex = pageIndex,
//            position = position,
//            text = text,
//            color = _currentColor.value
//        )
//
//        // Add the annotation to the current page
//        val pageAnnotations = _annotations[pageIndex] ?: mutableListOf()
//        pageAnnotations.add(textAnnotation)
//        _annotations[pageIndex] = pageAnnotations.toMutableList()
//
//        // Save the annotation to the PDF document
//        saveAnnotationToPdf(textAnnotation)
//    }
//
//    private fun addHighlight(selection: SelectedText) {
//        // Create a highlight annotation
//        val highlightAnnotation = PdfAnnotation.Highlight(
//            pageIndex = selection.pageIndex,
//            boundingBox = selection.boundingBox,
//            color = _currentColor.value
//        )
//
//        // Add the annotation to the current page
//        val pageAnnotations = _annotations[selection.pageIndex] ?: mutableListOf()
//        pageAnnotations.add(highlightAnnotation)
//        _annotations[selection.pageIndex] = pageAnnotations.toMutableList()
//
//        // Clear the selection
//        _selectedText.value = null
//
//        // Save the annotation to the PDF document
//        saveAnnotationToPdf(highlightAnnotation)
//    }
//
//    private fun addUnderline(selection: SelectedText) {
//        // Create an underline annotation
//        val underlineAnnotation = PdfAnnotation.Underline(
//            pageIndex = selection.pageIndex,
//            boundingBox = selection.boundingBox,
//            color = _currentColor.value
//        )
//
//        // Add the annotation to the current page
//        val pageAnnotations = _annotations[selection.pageIndex] ?: mutableListOf()
//        pageAnnotations.add(underlineAnnotation)
//        _annotations[selection.pageIndex] = pageAnnotations.toMutableList()
//
//        // Clear the selection
//        _selectedText.value = null
//
//        // Save the annotation to the PDF document
//        saveAnnotationToPdf(underlineAnnotation)
//    }
//
//    private fun addStrikethrough(selection: SelectedText) {
//        // Create a strikethrough annotation
//        val strikethroughAnnotation = PdfAnnotation.Strikethrough(
//            pageIndex = selection.pageIndex,
//            boundingBox = selection.boundingBox,
//            color = _currentColor.value
//        )
//
//        // Add the annotation to the current page
//        val pageAnnotations = _annotations[selection.pageIndex] ?: mutableListOf()
//        pageAnnotations.add(strikethroughAnnotation)
//        _annotations[selection.pageIndex] = pageAnnotations.toMutableList()
//
//        // Clear the selection
//        _selectedText.value = null
//
//        // Save the annotation to the PDF document
//        saveAnnotationToPdf(strikethroughAnnotation)
//    }
//
//    private fun saveAnnotationToPdf(annotation: PdfAnnotation) {
//        viewModelScope.launch(Dispatchers.IO) {
//            try {
//                val page = pdfDocument?.getPage(annotation.pageIndex) ?: return@launch
//
//                // Convert to PDF coordinates
//                when (annotation) {
//                    is PdfAnnotation.Text -> {
//                        // Create a text annotation
//                        val textAnnotation = PDAnnotationText()
//                        textAnnotation.contents = annotation.text
//
//                        // Set position
//                        val pageHeight = page.mediaBox.height
//                        val x = annotation.position.x
//                        val y = pageHeight - annotation.position.y
//
//                        textAnnotation.rectangle = PDRectangle(x, y, 50f, 50f)
//
//                        // Set color using PDDeviceRGB
//                        val colorComponents = floatArrayOf(
//                            annotation.color.red / 255f,
//                            annotation.color.green / 255f,
//                            annotation.color.blue / 255f
//                        )
//                        textAnnotation.color = PDColor(colorComponents, PDDeviceRGB.INSTANCE)
//
//                        // Add to page
//                        page.annotations.add(textAnnotation)
//                    }
//
//                    is PdfAnnotation.Highlight -> {
//                        // Create a highlight annotation using the factory method
//                        val highlightAnnotation = PDAnnotationTextMarkup(PDAnnotationTextMarkup.SUB_TYPE_HIGHLIGHT)
////
//                        // Convert to PDF coordinates
//                        val pageWidth = page.mediaBox.width
//                        val pageHeight = page.mediaBox.height
//
//                        val x1 = annotation.boundingBox.left * pageWidth / _pageRenderings[annotation.pageIndex]!!.width
//                        val y1 = pageHeight - (annotation.boundingBox.top * pageHeight / _pageRenderings[annotation.pageIndex]!!.height)
//                        val x2 = annotation.boundingBox.right * pageWidth / _pageRenderings[annotation.pageIndex]!!.width
//                        val y2 = pageHeight - (annotation.boundingBox.bottom * pageHeight / _pageRenderings[annotation.pageIndex]!!.height)
//
//                        // Set the quad points (PDF uses a different coordinate system)
//                        val quads = floatArrayOf(
//                            x1, y2,
//                            x2, y2,
//                            x1, y1,
//                            x2, y1
//                        )
//                        highlightAnnotation.quadPoints = quads
//
//                        // Set rectangle
//                        highlightAnnotation.rectangle = PDRectangle(x1, y1, x2 - x1, y2 - y1)
//
//                        // Set color
//                        val colorComponents = floatArrayOf(
//                            annotation.color.red / 255f,
//                            annotation.color.green / 255f,
//                            annotation.color.blue / 255f
//                        )
//                        highlightAnnotation.color = PDColor(colorComponents, PDDeviceRGB.INSTANCE)
//
//                        // Add to page
//                        page.annotations.add(highlightAnnotation)
//                    }
//
//                    is PdfAnnotation.Underline -> {
//                        // Create an underline annotation using the factory method
//                        val underlineAnnotation = PDAnnotationTextMarkup(PDAnnotationTextMarkup.SUB_TYPE_UNDERLINE)
//
//
//                        // Convert to PDF coordinates
//                        val pageWidth = page.mediaBox.width
//                        val pageHeight = page.mediaBox.height
//
//                        val x1 = annotation.boundingBox.left * pageWidth / _pageRenderings[annotation.pageIndex]!!.width
//                        val y1 = pageHeight - (annotation.boundingBox.top * pageHeight / _pageRenderings[annotation.pageIndex]!!.height)
//                        val x2 = annotation.boundingBox.right * pageWidth / _pageRenderings[annotation.pageIndex]!!.width
//                        val y2 = pageHeight - (annotation.boundingBox.bottom * pageHeight / _pageRenderings[annotation.pageIndex]!!.height)
//
//                        // Set the quad points
//                        val quads = floatArrayOf(
//                            x1, y2,
//                            x2, y2,
//                            x1, y1,
//                            x2, y1
//                        )
//                        underlineAnnotation.quadPoints = quads
//
//                        // Set rectangle
//                        underlineAnnotation.rectangle = PDRectangle(x1, y1, x2 - x1, y2 - y1)
//
//                        // Set color
//                        val colorComponents = floatArrayOf(
//                            annotation.color.red / 255f,
//                            annotation.color.green / 255f,
//                            annotation.color.blue / 255f
//                        )
//                        underlineAnnotation.color = PDColor(colorComponents, PDDeviceRGB.INSTANCE)
//
//                        // Add to page
//                        page.annotations.add(underlineAnnotation)
//                    }
//
//                    is PdfAnnotation.Strikethrough -> {
//                        // Create a strikethrough annotation using the factory method
//                        val strikethroughAnnotation = PDAnnotationTextMarkup(PDAnnotationTextMarkup.SUB_TYPE_STRIKEOUT)
//
//                        // Convert to PDF coordinates
//                        val pageWidth = page.mediaBox.width
//                        val pageHeight = page.mediaBox.height
//
//                        val x1 = annotation.boundingBox.left * pageWidth / _pageRenderings[annotation.pageIndex]!!.width
//                        val y1 = pageHeight - (annotation.boundingBox.top * pageHeight / _pageRenderings[annotation.pageIndex]!!.height)
//                        val x2 = annotation.boundingBox.right * pageWidth / _pageRenderings[annotation.pageIndex]!!.width
//                        val y2 = pageHeight - (annotation.boundingBox.bottom * pageHeight / _pageRenderings[annotation.pageIndex]!!.height)
//
//                        // Set the quad points
//                        val quads = floatArrayOf(
//                            x1, y2,
//                            x2, y2,
//                            x1, y1,
//                            x2, y1
//                        )
//                        strikethroughAnnotation.quadPoints = quads
//
//                        // Set rectangle
//                        strikethroughAnnotation.rectangle = PDRectangle(x1, y1, x2 - x1, y2 - y1)
//
//                        // Set color
//                        val colorComponents = floatArrayOf(
//                            annotation.color.red / 255f,
//                            annotation.color.green / 255f,
//                            annotation.color.blue / 255f
//                        )
//                        strikethroughAnnotation.color = PDColor(colorComponents, PDDeviceRGB.INSTANCE)
//
//                        // Add to page
//                        page.annotations.add(strikethroughAnnotation)
//                    }
//
//                    is PdfAnnotation.Drawing -> {
//                        // For each line segment
//                        for (path in annotation.paths) {
//                            val line = PDAnnotationLine()
//
//                            // Convert to PDF coordinates
//                            val pageWidth = page.mediaBox.width
//                            val pageHeight = page.mediaBox.height
//
//                            val x1 = path.first.x * pageWidth / _pageRenderings[annotation.pageIndex]!!.width
//                            val y1 = pageHeight - (path.first.y * pageHeight / _pageRenderings[annotation.pageIndex]!!.height)
//                            val x2 = path.second.x * pageWidth / _pageRenderings[annotation.pageIndex]!!.width
//                            val y2 = pageHeight - (path.second.y * pageHeight / _pageRenderings[annotation.pageIndex]!!.height)
//
//                            // Set line coordinates
//                            line.line = floatArrayOf(x1, y1, x2, y2)
//
//                            // Set line properties
//                            val colorComponents = floatArrayOf(
//                                annotation.color.red / 255f,
//                                annotation.color.green / 255f,
//                                annotation.color.blue / 255f
//                            )
//                            line.color = PDColor(colorComponents, PDDeviceRGB.INSTANCE)
//
//                            // Set line width - corrected to use PDBorderStyleDictionary
//                            val borderStyle = PDBorderStyleDictionary()
//                            borderStyle.width = annotation.lineWidth
//                            line.setBorderStyle(borderStyle)
//
//                            // Add to page
//                            page.annotations.add(line)
//                        }
//                    }
//
//
//                }
//
//                // Re-render the page to show the annotation
//                renderPage(annotation.pageIndex)
//
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
//    }
//
//    fun savePdf(uri: Uri, context: Context, onComplete: (Boolean, String?) -> Unit) {
//        viewModelScope.launch(Dispatchers.IO) {
//            try {
//                // Get output stream from URI
//                val outputStream = context.contentResolver.openOutputStream(uri)
//
//                // Save the document
//                pdfDocument?.save(outputStream)
//                pdfDocument?.close()
//
//                // Reload the document
//                val inputStream = context.contentResolver.openInputStream(uri)
//                pdfDocument = PDDocument.load(inputStream)
//
//                withContext(Dispatchers.Main) {
//                    onComplete(true, null)
//                }
//            } catch (e: Exception) {
//                e.printStackTrace()
//                withContext(Dispatchers.Main) {
//                    onComplete(false, "Failed to save PDF: ${e.message}")
//                }
//            }
//        }
//    }
//
//    fun copySelectedText(context: Context) {
//        val text = _selectedText.value?.text ?: return
//
//        // Copy to clipboard
//        val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
//        val clip = ClipData.newPlainText("PDF Text", text)
//        clipboardManager.setPrimaryClip(clip)
//
//        // Clear selection
//        _selectedText.value = null
//    }
//}



class PdfViewerViewModel : ViewModel() {
    private val _pdfPages = mutableStateListOf<Bitmap?>()
    val pdfPages: List<Bitmap?> get() = _pdfPages

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

    private val _scale = MutableStateFlow(1f)
    val scale: StateFlow<Float> get() = _scale

    private val _offsetX = MutableStateFlow(0f)
    val offsetX: StateFlow<Float> get() = _offsetX

    private val _offsetY = MutableStateFlow(0f)
    val offsetY: StateFlow<Float> get() = _offsetY

    private var pdfRenderer: PdfRenderer? = null
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var totalPageCount = 0
    private val loadingJobs = mutableMapOf<Int, Job>()

    override fun onCleared() {
        closeRenderer()
        super.onCleared()
    }

    private fun closeRenderer() {
        loadingJobs.values.forEach { it.cancel() }
        loadingJobs.clear()
        pdfRenderer?.close()
        fileDescriptor?.close()
        pdfRenderer = null
        fileDescriptor = null
    }

    fun loadPdf(uri: Uri, context: Context) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                _pdfPages.clear()

                // Close any existing renderer
                closeRenderer()

                // Open the PDF file
                fileDescriptor = when (uri.scheme) {
                    ContentResolver.SCHEME_CONTENT -> context.contentResolver.openFileDescriptor(uri, "r")
                    ContentResolver.SCHEME_FILE -> ParcelFileDescriptor.open(
                        File(uri.path),
                        ParcelFileDescriptor.MODE_READ_ONLY
                    )
                    else -> throw IllegalArgumentException("Unsupported URI scheme: ${uri.scheme}")
                }

                fileDescriptor?.let {
                    pdfRenderer = PdfRenderer(it)
                    totalPageCount = pdfRenderer!!.pageCount

                    // Initialize the list with placeholders
                    for (i in 0 until totalPageCount) {
                        _pdfPages.add(null)
                    }

                    // Load the first few pages immediately
                    val initialPagesToLoad = minOf(totalPageCount, 3)
                    for (i in 0 until initialPagesToLoad) {
                        loadPageAsync(i)
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Unknown error occurred"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadPageAsync(pageIndex: Int) {
        if (pageIndex < 0 || pageIndex >= totalPageCount || _pdfPages[pageIndex] != null) {
            return
        }

        // Cancel any existing job for this page
        loadingJobs[pageIndex]?.cancel()

        loadingJobs[pageIndex] = viewModelScope.launch(Dispatchers.IO) {
            try {
                pdfRenderer?.let { renderer ->
                    renderer.openPage(pageIndex).use { page ->
                        val bitmap = Bitmap.createBitmap(
                            page.width,
                            page.height,
                            Bitmap.Config.ARGB_8888
                        )
                        page.render(
                            bitmap,
                            null,
                            null,
                            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                        )

                        // Update the page in the list
                        _pdfPages[pageIndex] = bitmap
                    }
                }
            } catch (e: Exception) {
                // Handle rendering error
            } finally {
                loadingJobs.remove(pageIndex)
            }
        }
    }

    // Call this method when user scrolls to load pages on demand
    fun onPageVisible(pageIndex: Int) {
        loadPageAsync(pageIndex)

        // Preload next few pages
        for (i in 1..2) {
            val nextPageIndex = pageIndex + i
            if (nextPageIndex < totalPageCount) {
                loadPageAsync(nextPageIndex)
            }
        }
    }

    fun updateZoomAndPan(scale: Float, offsetX: Float, offsetY: Float) {
        _scale.value = scale
        _offsetX.value = offsetX
        _offsetY.value = offsetY
    }

    fun resetZoomAndPan() {
        _scale.value = 1f
        _offsetX.value = 0f
        _offsetY.value = 0f
    }
}
