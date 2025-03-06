package com.mahmood.documentopenerapp.presentation.viewModel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahmood.documentopenerapp.data.source.loadPdfFromUri
import kotlinx.coroutines.launch

class PdfViewerViewModel: ViewModel() {
    private val _pdfPages = mutableStateOf<List<Bitmap>>(emptyList())
    val pdfPages: MutableState<List<Bitmap>> get() = _pdfPages

    private val _isLoading = mutableStateOf(true)
    val isLoading: MutableState<Boolean> get() = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: MutableState<String?> get() = _errorMessage

    private val _scale = mutableStateOf(1f)
    val scale: MutableState<Float> get() = _scale



    private val _offsetX = mutableStateOf(0f)
    val offsetX: MutableState<Float> get() = _offsetX

    private val _offsetY = mutableStateOf(0f)
    val offsetY: MutableState<Float> get() = _offsetY

    fun loadPdf(uri: Uri, context: Context) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _pdfPages.value = loadPdfFromUri(context, uri)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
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
