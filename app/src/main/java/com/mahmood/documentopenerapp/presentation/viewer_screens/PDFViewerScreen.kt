package com.mahmood.documentopenerapp.presentation.viewer_screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mahmood.documentopenerapp.presentation.viewModel.PdfViewerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(
    navController: NavHostController,
    uri: Uri,
    viewModel: PdfViewerViewModel,
    fileName: String
) {
    val context = LocalContext.current
    val pdfPages by viewModel.pdfPages
    val isLoading by viewModel.isLoading
    val errorMessage by viewModel.errorMessage
    val scale by viewModel.scale
    val offsetX by viewModel.offsetX
    val offsetY by viewModel.offsetY
    val lazyListState = rememberLazyListState()
    val totalPages = pdfPages.size

    val currentPage by remember {
        derivedStateOf {
            (lazyListState.firstVisibleItemIndex + 1).coerceIn(1, totalPages)
        }
    }


    LaunchedEffect(uri) {
        viewModel.loadPdf(uri, context)
    }

    Box(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        Column(modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))) {
            TopAppBar(
                title = { Text(fileName,
                    modifier = Modifier.width(200.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                    ) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> {
                        // Show Loading Indicator
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }

                    errorMessage != null -> {
                        Text(
                            text = "Error loading PDF: $errorMessage",
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                        )
                    }

                    pdfPages.isEmpty() -> {
                        Text(
                            text = "No pages found in the PDF",
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                        )
                    }

                    else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        if (scale > 1f || zoom > 1f) {
                                            val newScale = (scale * zoom).coerceIn(1f, 3f)
                                            val newOffsetX = (offsetX + pan.x).coerceIn(
                                                -maxOffsetX(scale),
                                                maxOffsetX(scale)
                                            )
                                            val newOffsetY = (offsetY + pan.y).coerceIn(
                                                -maxOffsetY(scale),
                                                maxOffsetY(scale)
                                            )

                                            viewModel.updateZoomAndPan(
                                                newScale,
                                                newOffsetX,
                                                newOffsetY
                                            )
                                        }
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectTapGestures(onDoubleTap = {
                                        viewModel.resetZoomAndPan()
                                    })
                                }
                        ) {
                            LazyColumn(
                                state = lazyListState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer(
                                        scaleX = scale,
                                        scaleY = scale,
                                        translationX = offsetX,
                                        translationY = offsetY
                                    ),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                items(pdfPages) { pageBitmap ->
                                    Image(
                                        bitmap = pageBitmap.asImageBitmap(),
                                        contentDescription = "PDF Page",
                                        modifier = Modifier
                                            .padding(vertical = 8.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(1.dp, Color.Black,RoundedCornerShape(10.dp))
                                    )
                                }
                            }

                        }
                    }
                }
            }

        }
    }
}


private fun maxOffsetX(scale: Float): Float = (scale - 1) / 2
private fun maxOffsetY(scale: Float): Float = (scale - 1) / 2
