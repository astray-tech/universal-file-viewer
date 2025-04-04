package com.mahmood.documentopenerapp.presentation.viewer_screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.presentation.viewModel.PdfViewerViewModel

//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun PdfViewerScreen(
//    navController: NavHostController,
//    uri: Uri,
//    viewModel: PdfViewerViewModel,
//    fileName: String
//) {
//    val context = LocalContext.current
//    val pageRenderings by remember { derivedStateOf { viewModel.pageRenderings } }
//    val isLoading by viewModel.isLoading.collectAsState()
//    val errorMessage by viewModel.errorMessage.collectAsState()
//    val currentTool = viewModel.currentTool.collectAsState()
//    val currentColor by viewModel.currentColor.collectAsState()
//    val currentLineWidth by viewModel.currentLineWidth.collectAsState()
//    val scale by viewModel.scale.collectAsState()
//    val offsetX by viewModel.offsetX.collectAsState()
//    val offsetY by viewModel.offsetY.collectAsState()
//    val selectedText by viewModel.selectedText.collectAsState()
//    val currentDrawingPath by viewModel.currentDrawingPath.collectAsState()
//    val annotations by remember { derivedStateOf { viewModel.annotations } }
//
//    val lazyListState = rememberLazyListState()
//    val totalPages = pageRenderings.size
//
//    // For text input when ADD_TEXT tool is selected
//    var showTextInputDialog by remember { mutableStateOf(false) }
//    var textInputPosition by remember { mutableStateOf(PointF(0f, 0f)) }
//    var textPageIndex by remember { mutableStateOf(0) }
//
//    // Better calculation of the current page
//    val currentPage by remember {
//        derivedStateOf {
//            val firstVisibleItem = lazyListState.firstVisibleItemIndex
//            val visibleItemsInfo = lazyListState.layoutInfo.visibleItemsInfo
//
//            if (visibleItemsInfo.isEmpty()) {
//                1
//            } else {
//                // Get the item that takes up most space on screen
//                val middleItem = visibleItemsInfo.maxByOrNull {
//                    val visibleHeight = it.size - maxOf(0, it.offset - lazyListState.firstVisibleItemScrollOffset)
//                    visibleHeight
//                }?.index ?: firstVisibleItem
//
//                (middleItem + 1).coerceIn(1, maxOf(1, totalPages))
//            }
//        }
//    }
//
//    // Remember the touch points for text selection
//    var selectionStartPoint by remember { mutableStateOf<PointF?>(null) }
//    var selectionEndPoint by remember { mutableStateOf<PointF?>(null) }
//
//    // Remember if we are currently drawing
//    var isDrawing by remember { mutableStateOf(false) }
//
//    LaunchedEffect(uri) {
//        viewModel.loadPdf(uri, context)
//    }
//
//    // Handle visible pages for lazy loading
//    LaunchedEffect(lazyListState) {
//        snapshotFlow {
//            val firstIndex = lazyListState.firstVisibleItemIndex
//            val lastIndex = (lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: firstIndex)
//            Pair(firstIndex, lastIndex)
//        }.collect { (firstIndex, lastIndex) ->
//            // Load visible pages and preload a few more
//            for (i in firstIndex..(lastIndex + 2)) {
//                if (i < pageRenderings.size) {
//                    viewModel.onPageVisible(i)
//                }
//            }
//        }
//    }
//
//    // Dialog for text input
//    if (showTextInputDialog) {
//        var inputText by remember { mutableStateOf("") }
//
//        AlertDialog(
//            onDismissRequest = {
//                showTextInputDialog = false
//            },
//            title = { Text("Add Text") },
//            text = {
//                TextField(
//                    value = inputText,
//                    onValueChange = { inputText = it },
//                    placeholder = { Text("Enter text") },
//                    modifier = Modifier.fillMaxWidth()
//                )
//            },
//            confirmButton = {
//                TextButton(onClick = {
//                    if (inputText.isNotEmpty()) {
//                        viewModel.addText(textPageIndex, textInputPosition, inputText)
//                    }
//                    showTextInputDialog = false
//                }) {
//                    Text("Add")
//                }
//            },
//            dismissButton = {
//                TextButton(onClick = {
//                    showTextInputDialog = false
//                }) {
//                    Text("Cancel")
//                }
//            }
//        )
//    }
//
//    Box(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
//        Column(modifier = Modifier
//            .fillMaxSize()
//            .background(Color(0xFFFAFAFA))) {
//
//            // Top toolbar
//            TopAppBar(
//                title = {
//                    Text(
//                        fileName,
//                        modifier = Modifier.width(200.dp),
//                        maxLines = 1,
//                        overflow = TextOverflow.Ellipsis
//                    )
//                },
//                navigationIcon = {
//                    IconButton(onClick = { navController.navigateUp() }) {
//                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
//                    }
//                },
//                actions = {
//                    // Save button
//                    IconButton(onClick = {
//                        val contentValues = ContentValues().apply {
//                            put(MediaStore.Files.FileColumns.DISPLAY_NAME, fileName)
//                            put(MediaStore.Files.FileColumns.MIME_TYPE, "application/pdf")
//                        }
//
//                        val contentUri = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
//                        val fileUri = context.contentResolver.insert(contentUri, contentValues)
//
//                        fileUri?.let {
//                            viewModel.savePdf(it, context) { success, error ->
//                                if (success) {
//                                    Toast.makeText(context, "PDF saved successfully", Toast.LENGTH_SHORT).show()
//                                } else {
//                                    Toast.makeText(context, error ?: "Failed to save PDF", Toast.LENGTH_SHORT).show()
//                                }
//                            }
//                        }
//                    }) {
//                        Icon(Icons.Default.Save, contentDescription = "Save")
//                    }
//                }
//            )
//
//            // Editing toolbar
//            EditingToolbar(
//                currentTool = currentTool.value,
//                currentColor = currentColor,
//                currentLineWidth = currentLineWidth,
//                onToolSelected = { viewModel.setCurrentTool(it) },
//                onColorSelected = { viewModel.setColor(it) },
//                onLineWidthChanged = { viewModel.setLineWidth(it) },
//                onCopySelected = {
//                    if (selectedText != null) {
//                        viewModel.copySelectedText(context)
//                        Toast.makeText(context, "Text copied to clipboard", Toast.LENGTH_SHORT).show()
//                    }
//                },
//                enableCopy = selectedText != null && currentTool.value == PdfEditTool.TEXT_SELECT
//            )
//            Box(modifier = Modifier.fillMaxSize()) {
//                when {
//                    isLoading && pageRenderings.isEmpty() -> {
//                        // Only show loading indicator for initial load
//                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
//                    }
//
//                    errorMessage != null -> {
//                        Text(
//                            text = "Error loading PDF: $errorMessage",
//                            color = Color.Red,
//                            modifier = Modifier
//                                .align(Alignment.Center)
//                                .padding(16.dp)
//                        )
//                    }
//
//                    pageRenderings.isEmpty() -> {
//                        Text(
//                            text = "No pages found in the PDF",
//                            color = Color.Black,
//                            modifier = Modifier
//                                .align(Alignment.Center)
//                                .padding(16.dp)
//                        )
//                    }
//
//                    else -> {
//                        Box(
//                            modifier = Modifier
//                                .fillMaxSize()
//                                .pointerInput(Unit) {
//                                    detectTransformGestures { _, pan, zoom, _ ->
//                                        if (currentTool.value == PdfEditTool.NONE) {
//                                            if (scale > 1f || zoom > 1f) {
//                                                val newScale = (scale * zoom).coerceIn(1f, 3f)
//                                                val newOffsetX = (offsetX + pan.x).coerceIn(
//                                                    -maxOffsetX(scale),
//                                                    maxOffsetX(scale)
//                                                )
//                                                val newOffsetY = (offsetY + pan.y).coerceIn(
//                                                    -maxOffsetY(scale),
//                                                    maxOffsetY(scale)
//                                                )
//
//                                                viewModel.updateZoomAndPan(
//                                                    newScale,
//                                                    newOffsetX,
//                                                    newOffsetY
//                                                )
//                                            }
//                                        }
//                                    }
//                                }
//                                .pointerInput(Unit) {
//                                    detectTapGestures(
//                                        onDoubleTap = {
//                                            if (currentTool.value == PdfEditTool.NONE) {
//                                                viewModel.resetZoomAndPan()
//                                            }
//                                        },
//                                        onTap = { position ->
//                                            if (currentTool.value == PdfEditTool.ADD_TEXT) {
//                                                // Calculate which page was tapped
//                                                val visibleItems = lazyListState.layoutInfo.visibleItemsInfo
//                                                for (item in visibleItems) {
//                                                    val itemBounds = Rect(
//                                                        left = 0f,
//                                                        top = item.offset.toFloat(),
//                                                        right = this.size.width.toFloat(),
//                                                        bottom = (item.offset + item.size).toFloat()
//                                                    )
//                                                    if (position.y.toInt().toFloat() in itemBounds.top..itemBounds.bottom) {
//                                                        // Found the page
//                                                        val pageIndex = item.index
//
//                                                        // Calculate the position within the page
//                                                        val pageTop = item.offset
//                                                        val relativeY = position.y - pageTop
//
//                                                        // Store the position for the dialog
//                                                        textInputPosition = PointF(position.x, relativeY)
//                                                        textPageIndex = pageIndex
//                                                        showTextInputDialog = true
//                                                        break
//                                                    }
//                                                }
//                                            }
//                                        }
//                                    )
//                                }
//                        ) {
//                            LazyColumn(
//                                state = lazyListState,
//                                modifier = Modifier
//                                    .fillMaxSize()
//                                    .graphicsLayer(
//                                        scaleX = scale,
//                                        scaleY = scale,
//                                        translationX = offsetX,
//                                        translationY = offsetY
//                                    ),
//                                verticalArrangement = Arrangement.spacedBy(16.dp),
//                                contentPadding = PaddingValues(16.dp),
//                                horizontalAlignment = Alignment.CenterHorizontally
//                            ) {
//                                itemsIndexed(pageRenderings) { index, pageBitmap ->
//                                    Box(contentAlignment = Alignment.Center) {
//                                        if (pageBitmap != null) {
//                                            Box(
//                                                modifier = Modifier
//                                                    .padding(vertical = 8.dp)
//                                                    .clip(RoundedCornerShape(10.dp))
//                                                    .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
//                                                    .pointerInput(Unit) {
//                                                        detectDragGestures(
//                                                            onDragStart = { offset ->
//                                                                when (currentTool.value) {
//                                                                    PdfEditTool.TEXT_SELECT,
//                                                                    PdfEditTool.HIGHLIGHT,
//                                                                    PdfEditTool.UNDERLINE,
//                                                                    PdfEditTool.STRIKETHROUGH -> {
//                                                                        selectionStartPoint = PointF(offset.x, offset.y)
//                                                                    }
//                                                                    PdfEditTool.DRAW -> {
//                                                                        isDrawing = true
//                                                                    }
//                                                                    else -> { /* Do nothing */ }
//                                                                }
//                                                            },
//                                                            onDrag = { change, _ ->
//                                                                when (currentTool.value) {
//                                                                    PdfEditTool.TEXT_SELECT,
//                                                                    PdfEditTool.HIGHLIGHT,
//                                                                    PdfEditTool.UNDERLINE,
//                                                                    PdfEditTool.STRIKETHROUGH -> {
//                                                                        selectionEndPoint = PointF(change.position.x, change.position.y)
//                                                                    }
//                                                                    PdfEditTool.DRAW -> {
//                                                                        if (isDrawing) {
//                                                                            val startPoint = selectionStartPoint ?: PointF(change.previousPosition.x, change.previousPosition.y)
//                                                                            val endPoint = PointF(change.position.x, change.position.y)
//                                                                            viewModel.addDrawingPoint(startPoint, endPoint)
//                                                                            selectionStartPoint = endPoint
//                                                                        }
//                                                                    }
//                                                                    else -> { /* Do nothing */ }
//                                                                }
//                                                            },
//                                                            onDragEnd = {
//                                                                when (currentTool.value) {
//                                                                    PdfEditTool.TEXT_SELECT,
//                                                                    PdfEditTool.HIGHLIGHT,
//                                                                    PdfEditTool.UNDERLINE,
//                                                                    PdfEditTool.STRIKETHROUGH -> {
//                                                                        if (selectionStartPoint != null && selectionEndPoint != null) {
//                                                                            viewModel.selectText(index, selectionStartPoint!!, selectionEndPoint!!)
//                                                                        }
//                                                                        selectionStartPoint = null
//                                                                        selectionEndPoint = null
//                                                                    }
//                                                                    PdfEditTool.DRAW -> {
//                                                                        isDrawing = false
//                                                                        viewModel.finishDrawing()
//                                                                        selectionStartPoint = null
//                                                                    }
//                                                                    else -> { /* Do nothing */ }
//                                                                }
//                                                            }
//                                                        )
//                                                    }
//                                            ) {
//                                                Image(
//                                                    bitmap = pageBitmap.asImageBitmap(),
//                                                    contentDescription = "PDF Page ${index + 1}",
//                                                    modifier = Modifier
//                                                )
//
//                                                // Draw annotations
//                                                val pageAnnotations = annotations[index] ?: emptyList()
//                                                for (annotation in pageAnnotations) {
//                                                    when (annotation) {
//                                                        is PdfAnnotation.Text -> {
//                                                            Text(
//                                                                text = annotation.text,
//                                                                color = annotation.color,
//                                                                modifier = Modifier
//                                                                    .offset(
//                                                                        x = annotation.position.x.dp,
//                                                                        y = annotation.position.y.dp
//                                                                    )
//                                                                    .background(Color.White.copy(alpha = 0.7f))
//                                                                    .padding(4.dp)
//                                                            )
//                                                        }
//                                                        is PdfAnnotation.Highlight -> {
//                                                            Canvas(
//                                                                modifier = Modifier
//                                                                    .matchParentSize()
//                                                            ) {
//                                                                drawRect(
//                                                                    color = annotation.color.copy(alpha = 0.3f),
//                                                                    topLeft = Offset(annotation.boundingBox.left, annotation.boundingBox.top),
//                                                                    size = Size(
//                                                                        annotation.boundingBox.width(),
//                                                                        annotation.boundingBox.height()
//                                                                    )
//                                                                )
//                                                            }
//                                                        }
//                                                        is PdfAnnotation.Underline -> {
//                                                            Canvas(
//                                                                modifier = Modifier
//                                                                    .matchParentSize()
//                                                            ) {
//                                                                drawLine(
//                                                                    color = annotation.color,
//                                                                    start = Offset(annotation.boundingBox.left, annotation.boundingBox.bottom),
//                                                                    end = Offset(annotation.boundingBox.right, annotation.boundingBox.bottom),
//                                                                    strokeWidth = 2f
//                                                                )
//                                                            }
//                                                        }
//                                                        is PdfAnnotation.Strikethrough -> {
//                                                            Canvas(
//                                                                modifier = Modifier
//                                                                    .matchParentSize()
//                                                            ) {
//                                                                val middle = (annotation.boundingBox.top + annotation.boundingBox.bottom) / 2
//                                                                drawLine(
//                                                                    color = annotation.color,
//                                                                    start = Offset(annotation.boundingBox.left, middle),
//                                                                    end = Offset(annotation.boundingBox.right, middle),
//                                                                    strokeWidth = 2f
//                                                                )
//                                                            }
//                                                        }
//                                                        is PdfAnnotation.Drawing -> {
//                                                            Canvas(
//                                                                modifier = Modifier
//                                                                    .matchParentSize()
//                                                            ) {
//                                                                for (path in annotation.paths) {
//                                                                    drawLine(
//                                                                        color = annotation.color,
//                                                                        start = Offset(path.first.x, path.first.y),
//                                                                        end = Offset(path.second.x, path.second.y),
//                                                                        strokeWidth = annotation.lineWidth
//                                                                    )
//                                                                }
//                                                            }
//                                                        }
//
//                                                    }
//                                                }
//
//                                                // Draw current selection or in-progress drawing
//                                                if (currentTool.value == PdfEditTool.TEXT_SELECT &&
//                                                    selectionStartPoint != null &&
//                                                    selectionEndPoint != null) {
//
//                                                    Canvas(modifier = Modifier.matchParentSize()) {
//                                                        // Draw selection rectangle
//                                                        drawRect(
//                                                            color = Color.Blue.copy(alpha = 0.2f),
//                                                            topLeft = Offset(
//                                                                minOf(selectionStartPoint!!.x, selectionEndPoint!!.x),
//                                                                minOf(selectionStartPoint!!.y, selectionEndPoint!!.y)
//                                                            ),
//                                                            size = Size(
//                                                                abs(selectionEndPoint!!.x - selectionStartPoint!!.x),
//                                                                abs(selectionEndPoint!!.y - selectionStartPoint!!.y)
//                                                            )
//                                                        )
//                                                    }
//                                                }
//
//                                                // Draw in-progress drawing
//                                                if (currentTool.value == PdfEditTool.DRAW && currentDrawingPath.isNotEmpty()) {
//                                                    Canvas(modifier = Modifier.matchParentSize()) {
//                                                        for (path in currentDrawingPath) {
//                                                            drawLine(
//                                                                color = currentColor,
//                                                                start = Offset(path.first.x, path.first.y),
//                                                                end = Offset(path.second.x, path.second.y),
//                                                                strokeWidth = currentLineWidth
//                                                            )
//                                                        }
//                                                    }
//                                                }
//
//                                                // Optional: Add a small page number indicator at the bottom right
//                                                Text(
//                                                    text = "${index + 1}",
//                                                    color = Color.Black,
//                                                    fontSize = 12.sp,
//                                                    modifier = Modifier
//                                                        .align(Alignment.BottomEnd)
//                                                        .padding(8.dp)
//                                                        .background(
//                                                            Color.White.copy(alpha = 0.7f),
//                                                            RoundedCornerShape(4.dp)
//                                                        )
//                                                        .padding(4.dp)
//                                                )
//                                            }
//                                        } else {
//                                            // Placeholder for pages that are still loading
//                                            Box(
//                                                modifier = Modifier
//                                                    .height(450.dp)  // Approximate height
//                                                    .fillMaxWidth(0.8f)
//                                                    .padding(vertical = 8.dp)
//                                                    .clip(RoundedCornerShape(10.dp))
//                                                    .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
//                                                    .background(Color.LightGray.copy(alpha = 0.3f)),
//                                                contentAlignment = Alignment.Center
//                                            ) {
//                                                Column(
//                                                    horizontalAlignment = Alignment.CenterHorizontally,
//                                                    verticalArrangement = Arrangement.Center
//                                                ) {
//                                                    CircularProgressIndicator(
//                                                        modifier = Modifier.size(48.dp),
//                                                        color = Color.Gray
//                                                    )
//                                                    Spacer(modifier = Modifier.height(8.dp))
//                                                    Text(
//                                                        text = "Loading page ${index + 1}...",
//                                                        color = Color.Gray
//                                                    )
//                                                }
//                                            }
//                                        }
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//        }
//
//        // Page indicator
//        if (!isLoading && pageRenderings.isNotEmpty()) {
//            Text(
//                text = "$currentPage / $totalPages",
//                modifier = Modifier
//                    .align(Alignment.BottomCenter)
//                    .padding(16.dp)
//                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
//                    .padding(horizontal = 12.dp, vertical = 4.dp),
//                color = Color.White,
//                fontSize = 14.sp
//            )
//        }
//    }
//}
//
//@Composable
//fun EditingToolbar(
//    currentTool: PdfEditTool,
//    currentColor: Color,
//    currentLineWidth: Float,
//    onToolSelected: (PdfEditTool) -> Unit,
//    onColorSelected: (Color) -> Unit,
//    onLineWidthChanged: (Float) -> Unit,
//    onCopySelected: () -> Unit,
//    enableCopy: Boolean
//) {
//    var showColorPicker by remember { mutableStateOf(false) }
//    var showLineWidthPicker by remember { mutableStateOf(false) }
//
//    Column {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(56.dp)
//                .background(Color.White)
//                .padding(horizontal = 8.dp),
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            // Editing tools
//            Row(verticalAlignment = Alignment.CenterVertically) {
//                // Text selection
//                IconButton(
//                    onClick = { onToolSelected(PdfEditTool.TEXT_SELECT) },
//                    modifier = Modifier.background(
//                        if (currentTool == PdfEditTool.TEXT_SELECT) Color.LightGray else Color.Transparent,
//                        RoundedCornerShape(4.dp)
//                    )
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.TextFields,
//                        contentDescription = "Select Text",
//                        tint = if (currentTool == PdfEditTool.TEXT_SELECT) Color.Blue else Color.Black
//                    )
//                }
//
//                // Highlight
//                IconButton(
//                    onClick = { onToolSelected(PdfEditTool.HIGHLIGHT) },
//                    modifier = Modifier.background(
//                        if (currentTool == PdfEditTool.HIGHLIGHT) Color.LightGray else Color.Transparent,
//                        RoundedCornerShape(4.dp)
//                    )
//                ) {
//                    Icon(
//                        painter = painterResource(id = R.drawable.ic_highlight),
//                        contentDescription = "Highlight",
//                        tint = if (currentTool == PdfEditTool.HIGHLIGHT) Color.Blue else Color.Black
//                    )
//                }
//
//                // Underline
//                IconButton(
//                    onClick = { onToolSelected(PdfEditTool.UNDERLINE) },
//                    modifier = Modifier.background(
//                        if (currentTool == PdfEditTool.UNDERLINE) Color.LightGray else Color.Transparent,
//                        RoundedCornerShape(4.dp)
//                    )
//                ) {
//                    Icon(
//                        painter = painterResource(id = R.drawable.ic_underline),
//                        contentDescription = "Underline",
//                        tint = if (currentTool == PdfEditTool.UNDERLINE) Color.Blue else Color.Black
//                    )
//                }
//
//                // Strikethrough
//                IconButton(
//                    onClick = { onToolSelected(PdfEditTool.STRIKETHROUGH) },
//                    modifier = Modifier.background(
//                        if (currentTool == PdfEditTool.STRIKETHROUGH) Color.LightGray else Color.Transparent,
//                        RoundedCornerShape(4.dp)
//                    )
//                ) {
//                    Icon(
//                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
//                        contentDescription = "Strikethrough",
//                        tint = if (currentTool == PdfEditTool.STRIKETHROUGH) Color.Blue else Color.Black
//                    )
//                }
//
//                // Add text
//                IconButton(
//                    onClick = { onToolSelected(PdfEditTool.ADD_TEXT) },
//                    modifier = Modifier.background(
//                        if (currentTool == PdfEditTool.ADD_TEXT) Color.LightGray else Color.Transparent,
//                        RoundedCornerShape(4.dp)
//                    )
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.Add,
//                        contentDescription = "Add Text",
//                        tint = if (currentTool == PdfEditTool.ADD_TEXT) Color.Blue else Color.Black
//                    )
//                }
//
//                // Draw
//                IconButton(
//                    onClick = { onToolSelected(PdfEditTool.DRAW) },
//                    modifier = Modifier.background(
//                        if (currentTool == PdfEditTool.DRAW) Color.LightGray else Color.Transparent,
//                        RoundedCornerShape(4.dp)
//                    )
//                ) {
//                    Icon(
//                        painter = painterResource(id = R.drawable.ic_launcher_background),
//                        contentDescription = "Draw",
//                        tint = if (currentTool == PdfEditTool.DRAW) Color.Blue else Color.Black
//                    )
//                }
//
//                // Color picker
//                IconButton(
//                    onClick = { showColorPicker = true }
//                ) {
//                    Box(
//                        modifier = Modifier
//                            .size(24.dp)
//                            .background(currentColor, RoundedCornerShape(12.dp))
//                            .border(1.dp, Color.Black, RoundedCornerShape(12.dp))
//                    )
//                }
//
//                // Line width (only visible when Drawing tool is selected)
//                if (currentTool == PdfEditTool.DRAW) {
//                    IconButton(
//                        onClick = { showLineWidthPicker = true }
//                    ) {
//                        Box(
//                            modifier = Modifier
//                                .width(24.dp)
//                                .height(currentLineWidth.coerceAtLeast(1f).dp)
//                                .background(Color.Black, RoundedCornerShape(4.dp))
//                        )
//                    }
//                }
//            }
//
//            // Right-side tools
//            Row(verticalAlignment = Alignment.CenterVertically) {
//                // Copy (only enabled when text is selected)
//                IconButton(
//                    onClick = { onCopySelected() },
//                    enabled = enableCopy
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.ContentCopy,
//                        contentDescription = "Copy Text",
//                        tint = if (enableCopy) Color.Black else Color.Gray
//                    )
//                }
//
//                // Pan/zoom mode (none)
//                IconButton(
//                    onClick = { onToolSelected(PdfEditTool.NONE) },
//                    modifier = Modifier.background(
//                        if (currentTool == PdfEditTool.NONE) Color.LightGray else Color.Transparent,
//                        RoundedCornerShape(4.dp)
//                    )
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.PanTool,
//                        contentDescription = "Pan/Zoom",
//                        tint = if (currentTool == PdfEditTool.NONE) Color.Blue else Color.Black
//                    )
//                }
//            }
//        }
//
//        // Display color picker if needed
//        AnimatedVisibility(visible = showColorPicker) {
//            ColorPicker(
//                currentColor = currentColor,
//                onColorSelected = {
//                    onColorSelected(it)
//                    showColorPicker = false
//                },
//                onDismiss = { showColorPicker = false }
//            )
//        }
//
//        // Display line width picker if needed
//        AnimatedVisibility(visible = showLineWidthPicker) {
//            LineWidthPicker(
//                currentLineWidth = currentLineWidth,
//                onLineWidthSelected = {
//                    onLineWidthChanged(it)
//                    showLineWidthPicker = false
//                },
//                onDismiss = { showLineWidthPicker = false }
//            )
//        }
//    }
//}
//
//@Composable
//fun ColorPicker(
//    currentColor: Color,
//    onColorSelected: (Color) -> Unit,
//    onDismiss: () -> Unit
//) {
//    val colors = listOf(
//        Color.Yellow,
//        Color.Red,
//        Color.Green,
//        Color.Blue,
//        Color.Cyan,
//        Color.Magenta,
//        Color.Black
//    )
//
//    Box(
//        modifier = Modifier
//            .fillMaxWidth()
//            .background(Color.White)
//            .padding(16.dp)
//    ) {
//        Column {
//            Text(
//                text = "Select Color",
//                style = MaterialTheme.typography.titleMedium,
//                modifier = Modifier.padding(bottom = 8.dp)
//            )
//
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                colors.forEach { color ->
//                    Box(
//                        modifier = Modifier
//                            .size(40.dp)
//                            .background(color, RoundedCornerShape(20.dp))
//                            .border(
//                                width = if (color == currentColor) 2.dp else 1.dp,
//                                color = if (color == currentColor) Color.Black else Color.Gray,
//                                shape = RoundedCornerShape(20.dp)
//                            )
//                            .clickable { onColorSelected(color) }
//                    )
//                }
//            }
//
//            TextButton(
//                onClick = { onDismiss() },
//                modifier = Modifier.align(Alignment.End)
//            ) {
//                Text("Cancel")
//            }
//        }
//    }
//}
//
//@Composable
//fun LineWidthPicker(
//    currentLineWidth: Float,
//    onLineWidthSelected: (Float) -> Unit,
//    onDismiss: () -> Unit
//) {
//    val lineWidths = listOf(2f, 5f, 8f, 12f, 16f)
//
//    Box(
//        modifier = Modifier
//            .fillMaxWidth()
//            .background(Color.White)
//            .padding(16.dp)
//    ) {
//        Column {
//            Text(
//                text = "Select Line Width",
//                style = MaterialTheme.typography.titleMedium,
//                modifier = Modifier.padding(bottom = 8.dp)
//            )
//
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                lineWidths.forEach { width ->
//                    Box(
//                        modifier = Modifier
//                            .width(40.dp)
//                            .height(width.dp)
//                            .background(Color.Black, RoundedCornerShape(width / 2))
//                            .border(
//                                width = if (width == currentLineWidth) 2.dp else 0.dp,
//                                color = Color.Blue,
//                                shape = RoundedCornerShape(width / 2)
//                            )
//                            .clickable { onLineWidthSelected(width) }
//                    )
//                }
//            }
//
//            TextButton(
//                onClick = { onDismiss() },
//                modifier = Modifier.align(Alignment.End)
//            ) {
//                Text("Cancel")
//            }
//        }
//    }
//}
//private fun maxOffsetX(scale: Float): Float = (scale - 1) * 1000
//private fun maxOffsetY(scale: Float): Float = (scale - 1) * 1000

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(
    navController: NavHostController,
    uri: Uri,
    viewModel: PdfViewerViewModel,
    fileName: String
) {
    val context = LocalContext.current
    val pdfPages by remember { derivedStateOf { viewModel.pdfPages } }
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val scale by viewModel.scale.collectAsState()
    val offsetX by viewModel.offsetX.collectAsState()
    val offsetY by viewModel.offsetY.collectAsState()
    val lazyListState = rememberLazyListState()
    val totalPages = pdfPages.size

    // Better calculation of the current page
    val currentPage by remember {
        derivedStateOf {
            val firstVisibleItem = lazyListState.firstVisibleItemIndex
            val visibleItemsInfo = lazyListState.layoutInfo.visibleItemsInfo

            if (visibleItemsInfo.isEmpty()) {
                1
            } else {
                // Get the item that takes up most space on screen
                val middleItem = visibleItemsInfo.maxByOrNull {
                    val visibleHeight =
                        it.size - maxOf(0, it.offset - lazyListState.firstVisibleItemScrollOffset)
                    visibleHeight
                }?.index ?: firstVisibleItem

                (middleItem + 1).coerceIn(1, maxOf(1, totalPages))
            }
        }
    }

    LaunchedEffect(uri) {
        viewModel.loadPdf(uri, context)
    }

    // Handle visible pages for lazy loading
    LaunchedEffect(lazyListState) {
        snapshotFlow {
            val firstIndex = lazyListState.firstVisibleItemIndex
            val lastIndex =
                (lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: firstIndex)
            Pair(firstIndex, lastIndex)
        }.collect { (firstIndex, lastIndex) ->
            // Load visible pages and preload a few more
            for (i in firstIndex..(lastIndex + 2)) {
                if (i < pdfPages.size) {
                    viewModel.onPageVisible(i)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFAFAFA))
        ) {
            TopAppBar(
                title = {
                    Text(
                        fileName,
                        modifier = Modifier.width(200.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 24.sp,
                        color = Color.Black,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = "Back", tint = Color.Black)
                    }
                },

                )

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading && pdfPages.isEmpty() -> {
                        // Only show loading indicator for initial load
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }

                    errorMessage != null -> {
                        Text(
                            text = "Error loading PDF: $errorMessage",
                            color = Color.Red,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                        )
                    }

                    pdfPages.isEmpty() -> {
                        Text(
                            text = "No pages found in the PDF",
                            color = Color.Black,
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
                                itemsIndexed(pdfPages) { index, pageBitmap ->
                                    Box(contentAlignment = Alignment.Center) {
                                        if (pageBitmap != null) {
                                            Image(
                                                bitmap = pageBitmap.asImageBitmap(),
                                                contentDescription = "PDF Page ${index + 1}",
                                                modifier = Modifier
                                                    .padding(vertical = 8.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .border(
                                                        1.dp,
                                                        Color.Black,
                                                        RoundedCornerShape(10.dp)
                                                    )
                                            )

                                            // Optional: Add a small page number indicator at the bottom right
                                            Text(
                                                text = "${index + 1}",
                                                color = Color.Black,
                                                fontSize = 12.sp,
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(8.dp)
                                                    .background(
                                                        Color.White.copy(alpha = 0.7f),
                                                        RoundedCornerShape(4.dp)
                                                    )
                                                    .padding(4.dp)
                                            )
                                        } else {
                                            // Placeholder for pages that are still loading
                                            Box(
                                                modifier = Modifier
                                                    .height(450.dp)  // Approximate height
                                                    .fillMaxWidth(0.8f)
                                                    .padding(vertical = 8.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .border(
                                                        1.dp,
                                                        Color.Black,
                                                        RoundedCornerShape(10.dp)
                                                    )
                                                    .background(Color.LightGray.copy(alpha = 0.3f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(48.dp),
                                                        color = Color.Gray
                                                    )
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Text(
                                                        text = "Loading page ${index + 1}...",
                                                        color = Color.Gray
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
            }
        }
    }
}

private fun maxOffsetX(scale: Float): Float = (scale - 1) * 1000
private fun maxOffsetY(scale: Float): Float = (scale - 1) * 1000