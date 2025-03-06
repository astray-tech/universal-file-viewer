package com.mahmood.documentopenerapp.presentation.screens.scan_to_pdf

import android.Manifest
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.io.File
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Locale
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.presentation.navigation.Screens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URLDecoder

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScanScreen(navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    var flashEnabled by remember { mutableStateOf(false) }
    var gridOverlayEnabled by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var currentZoom by remember { mutableStateOf(1.0f) } // Default zoom is 1x

    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    if (!cameraPermissionState.status.isGranted) {
        LaunchedEffect(Unit) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera Preview
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val preview = Preview.Builder().build()
                preview.setSurfaceProvider(previewView.surfaceProvider)

                imageCapture = ImageCapture.Builder().build()

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    cameraProvider.unbindAll()
                    camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture
                    )

                    // Set initial zoom
                    camera?.cameraControl?.setLinearZoom(0.0f) // 0.0f is no zoom (1x)
                } catch (exc: Exception) {
                    Toast.makeText(ctx, "Camera initialization failed", Toast.LENGTH_SHORT).show()
                }

                previewView
            }
        )

        // Top Row Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
                ,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                camera?.let { cam ->
                    try {
                        // Toggle torch mode
                        val cameraControl = cam.cameraControl
                        flashEnabled = !flashEnabled
                        if (flashEnabled) {
                            cameraControl.enableTorch(true)
                        } else {
                            cameraControl.enableTorch(false)
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Flash toggle failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }) {
                Image(
                    painter = painterResource(
                    if (flashEnabled) R.drawable.ic_flash_blue else R.drawable.ic_flash ,),

                    contentDescription = "Flash"
                )
            }
            // Close Button
//            IconButton(onClick = { navController.popBackStack() }) {
//                Icon(Icons.Default.Close, contentDescription = "Close")
//            }


            IconButton(onClick = { gridOverlayEnabled = !gridOverlayEnabled }) {
                Icon(
                    painterResource(id = R.drawable.ic_grid),
                    contentDescription = "Grid Overlay",
                    tint = if (gridOverlayEnabled) Color(0xFF0554B9) else Color(0xFF4B4B4B),
                    modifier = Modifier.size(48.dp)
                )
            }

            // Flash Toggle
//            IconButton(onClick = {
//                camera?.let { cam ->
//                    try {
//                        // Toggle torch mode
//                        val cameraControl = cam.cameraControl
//                        flashEnabled = !flashEnabled
//                        if (flashEnabled) {
//                            cameraControl.enableTorch(true)
//                        } else {
//                            cameraControl.enableTorch(false)
//                        }
//                    } catch (e: Exception) {
//                        Toast.makeText(context, "Flash toggle failed", Toast.LENGTH_SHORT).show()
//                    }
//                }
//            }) {
//                Icon(
//                    if (flashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
//                    contentDescription = "Flash"
//                )
//            }
            Spacer(modifier = Modifier.weight(1f))

            // Grid Overlay Toggle
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(painter = painterResource(R.drawable.ic_close), contentDescription = "Close")
            }


            // PDF Icon - Only show when image is captured

        }

        // Zoom Control Box (positioned above the capture button)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 132.dp), // Place it above the capture button
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                modifier = Modifier
                    .height(40.dp)
                    .wrapContentWidth()
                    .clip(RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0x66000000)
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                ) {
                    ZoomOption(text = "0.5x", isSelected = currentZoom == 0.5f) {
                        currentZoom = 0.5f
                        camera?.cameraControl?.setLinearZoom(0.0f) // 0.0f is min zoom (approximately 0.5x)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ZoomOption(text = "1x", isSelected = currentZoom == 1.0f) {
                        currentZoom = 1.0f
                        camera?.cameraControl?.setLinearZoom(0.25f) // 0.25f for 1x zoom
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ZoomOption(text = "1.5x", isSelected = currentZoom == 1.5f) {
                        currentZoom = 1.5f
                        camera?.cameraControl?.setLinearZoom(0.5f) // 0.5f for 1.5x zoom
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ZoomOption(text = "2x", isSelected = currentZoom == 2.0f) {
                        currentZoom = 2.0f
                        camera?.cameraControl?.setLinearZoom(0.75f) // 0.75f for 2x zoom
                    }
                }
            }
        }

        // Capture Button and Preview Area
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 32.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xA8000000))
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Captured Image Preview (Left)
                Spacer(modifier = Modifier.width(16.dp))

                if (capturedImageUri != null) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(6.dp))
                    ) {
                        AsyncImage(
                            model = capturedImageUri,
                            contentDescription = "Captured Image Preview",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }else{
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(6.dp))
                    ){
                        Image(
                            painterResource(R.drawable.ic_image_null), contentDescription = "",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }

                // Spacer pushes the button to center
                Spacer(modifier = Modifier.weight(1f))

                // Capture Button (Centered)
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(4.dp, Color(0xFF797979), CircleShape)
                        .padding(4.dp) // Space between border and background
                        .background(Color(0xFFD9D9D9))
                        .clickable {
                            if (capturedImageUri == null) {
                                isScanning = true
                                captureImage(
                                    context,
                                    imageCapture!!,
                                    onImageCaptured = { uri ->
                                        capturedImageUri = uri
                                        isScanning = false
                                    }
                                )
                            } else {
                                // Reset the captured image
                                capturedImageUri = null
                            }
                        }
                )

                // Spacer to balance the Row layout
                Spacer(modifier = Modifier.weight(1f))
                if (capturedImageUri != null) {

                        Image(
                           painterResource(R.drawable.ic_import_available),
                            contentDescription = "Convert to PDF",
                            modifier = Modifier.size(48.dp).clickable{
                                capturedImageUri?.let { uri ->
                                    // You might need to create a method in your ViewModel to handle single image selection
                                    navController.navigate("pdf_screen?imageUri=${URLEncoder.encode(uri.toString(), StandardCharsets.UTF_8.toString())}")
                                }
                            }
                        )
                }else{
                    Image(
                        painterResource(R.drawable.ic_import_none),
                        contentDescription = "Convert to PDF",
                        modifier = Modifier.size(48.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
            }
        }


        // Optional Grid Overlay
        if (gridOverlayEnabled) {
            GridOverlay()
        }

        // Scan Animation Overlay
        if (isScanning) {
            ScanAnimation(
                modifier = Modifier.fillMaxSize(),
                color = Color.Green.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun ZoomOption(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            // Circular background for selected option
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF000000)) // Material Blue
                    ,
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        } else {
            // Just text for unselected options
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color(0x80000000)) // Material Blue
                ,
                contentAlignment = Alignment.Center
            ) {
            Text(
                text = text,
                color = Color.LightGray,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp
            )}
        }
    }
}

@Composable
fun PreviewScreen(navController: NavController, imageUriString: String?) {
    val context = LocalContext.current

    // Decode the URI
    val decodedUriString = imageUriString?.let {
        URLDecoder.decode(it, StandardCharsets.UTF_8.toString())
    }
    val imageUri = decodedUriString?.let { Uri.parse(it) }

    var isScanning by remember { mutableStateOf(true) }
    var processingComplete by remember { mutableStateOf(false) }

    // Use LaunchedEffect to simulate scanning process
    LaunchedEffect(Unit) {
        delay(3000) // Simulate scanning process
        isScanning = false
        processingComplete = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background image slightly blurred
        imageUri?.let { uri ->
            AsyncImage(
                model = uri,
                contentDescription = "Blurred Background",
                modifier = Modifier
                    .fillMaxSize()
                    .blur(radius = 10.dp),
                contentScale = ContentScale.Crop
            )
        }

        // Scan Animation Overlay
        if (isScanning) {
            ScanAnimation(
                modifier = Modifier.fillMaxSize(),
                color = Color.Green.copy(alpha = 0.7f)
            )
        }

        // Main Content
        Box(
            modifier = Modifier
                .fillMaxSize()
            ,
            contentAlignment = Alignment.Center
        ) {
            if (isScanning) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Scanning Document...",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator(color = Color.White)
                }
            } else if (processingComplete) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Image Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .background(Color.LightGray.copy(alpha = 0.8f)),
                        contentAlignment = Alignment.Center
                    ) {
                        imageUri?.let { uri ->
                            AsyncImage(
                                model = uri,
                                contentDescription = "Captured Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    // Import / Process Section
//                    Box(
//                        modifier = Modifier
//                            .weight(1f)
//                            .fillMaxHeight()
//                            .background(Color.White.copy(alpha = 0.9f)),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Column(
//                            horizontalAlignment = Alignment.CenterHorizontally,
//                            verticalArrangement = Arrangement.Center
//                        ) {
//                            Button(
//                                onClick = {
//                                    imageUri?.let { uri ->
//                                        context.createPdfFromImage(uri) {
//                                            // Handle PDF creation
//                                        }
//                                    }
//                                }
//                            ) {
//                                Text("Convert to PDF")
//                            }
//                        }
//                    }
                }
            }
        }
    }
}



@Composable
fun ScanAnimation(
    modifier: Modifier = Modifier,
    color: Color = Color.Green.copy(alpha = 0.7f),
    duration: Int = 2000
) {
    // Animation states
    val infiniteTransition = rememberInfiniteTransition()

    // Animated values for scan line movement
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(duration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    // Animated values for opacity
    val opacity by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(duration, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Draw border rectangle
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(width, 0f)
                lineTo(width, height)
                lineTo(0f, height)
                close()
            }

            // Border
            drawPath(
                path = path,
                color = color.copy(alpha = 0.3f),
                style = Stroke(width = 4f)
            )

            // Scanning line
            val scanLine = Offset(0f, scanLineY * height)
            drawLine(
                color = color.copy(alpha = opacity),
                start = Offset(0f, scanLine.y),
                end = Offset(width, scanLine.y),
                strokeWidth = 4f
            )
        }
    }
}
fun captureImage(
    context: Context,
    imageCapture: ImageCapture,
    onImageCaptured: (Uri) -> Unit
) {
    val photoFile = File(
        context.getOutputDirectory(),
        SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US)
            .format(System.currentTimeMillis()) + ".jpg"
    )

    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                val savedUri = Uri.fromFile(photoFile)
                onImageCaptured(savedUri)
            }

            override fun onError(exc: ImageCaptureException) {
                Toast.makeText(context, "Photo capture failed: ${exc.message}", Toast.LENGTH_SHORT).show()
            }
        }
    )
}



fun Context.getOutputDirectory(): File {
    val mediaDir = externalMediaDirs.firstOrNull()?.let {
        File(it, "ScanToPdfApp").apply { mkdirs() }
    }
    return if (mediaDir != null && mediaDir.exists()) mediaDir else filesDir
}

fun Context.createPdfFromImage(imageUri: Uri, onComplete: () -> Unit) {
    // Implement PDF conversion logic here
    // This is a placeholder implementation
    kotlinx.coroutines.GlobalScope.launch {
        delay(2000) // Simulate processing
        onComplete()
    }
}

// Grid Overlay Composable
@Composable
fun GridOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                // Vertical lines
                for (i in 1..2) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.5f),
                        start = Offset(size.width * i / 3, 0f),
                        end = Offset(size.width * i / 3, size.height)
                    )
                }
                // Horizontal lines
                for (i in 1..2) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.5f),
                        start = Offset(0f, size.height * i / 3),
                        end = Offset(size.width, size.height * i / 3)
                    )
                }
            }
    )
}