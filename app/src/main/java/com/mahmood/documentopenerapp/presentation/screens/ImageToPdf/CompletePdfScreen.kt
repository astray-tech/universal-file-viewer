package com.mahmood.documentopenerapp.presentation.screens.ImageToPdf

import android.app.Activity
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.android.gms.ads.rewarded.RewardedAd
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.domain.model.FileInfo
import com.mahmood.documentopenerapp.presentation.viewModel.ImageToPdfViewModel
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfScreen(
    navController: NavController,
    viewModel: ImageToPdfViewModel = viewModel(),
    initialImageUri: String? = null
) {
    val state = viewModel.state.collectAsState()
    val context = LocalContext.current
    var showFileNameDialog by remember { mutableStateOf(false) }
    var fileName by remember { mutableStateOf("MyDocument_${System.currentTimeMillis()}") }
    var showEditImageDialog by remember { mutableStateOf<FileInfo?>(null) }
    val selectedFileInfos = viewModel.getSelectedFileInfos()
    var rewardedAd by remember { mutableStateOf<RewardedAd?>(null) }
    var isAdLoading by remember { mutableStateOf(false) }
    var showAdLoadingScreen by remember { mutableStateOf(false) }
    // Debug - log image count when screen is displayed
    LaunchedEffect(Unit) {
        Log.d("PdfScreen", "Selected FileInfos: ${selectedFileInfos.size}")
    }
    LaunchedEffect(initialImageUri) {
        initialImageUri?.let { uriString ->
            val uri = Uri.parse(URLDecoder.decode(uriString, StandardCharsets.UTF_8.toString()))
            viewModel.onImagesSelected(listOf(uri), context)
        }
    }
    LaunchedEffect(Unit) {
        loadRewardedAd(context) { ad ->
            rewardedAd = ad
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    "Image to PDF",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                )

            },
            navigationIcon = {
                IconButton(
                    onClick = {
                        navController.navigateUp()
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_back),
                        contentDescription = ""
                    )
                }
            }

        )

        Spacer(modifier = Modifier.height(16.dp))

        // Debug info
        Text(
            text = "Images to convert: ${selectedFileInfos.size}",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (selectedFileInfos.isEmpty()) {
            // Show a message when no images are available
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No images selected for conversion",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Text("Go back and select images")
                    }
                }
            }
        } else {
            // Grid of images to convert
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(4.dp)
            ) {
                items(selectedFileInfos) { fileInfo ->
                    val bitmap = viewModel.getSelectedImageBitmap(fileInfo, context)
                    bitmap?.let { bmp ->
                        Box(
                            modifier = Modifier
                                .size(187.dp)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    showEditImageDialog = fileInfo
                                }
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                            )

                            // Edit overlay
//                            Box(
//                                modifier = Modifier
//                                    .align(Alignment.BottomEnd)
//                                    .padding(8.dp)
//                                    .size(32.dp)
//                                    .clip(RoundedCornerShape(16.dp))
//                                    .background(MaterialTheme.colorScheme.primary)
//                            ) {
//                                Icon(
//                                    imageVector = Icons.Default.Edit,
//                                    contentDescription = "Edit Image",
//                                    tint = Color.White,
//                                    modifier = Modifier
//                                        .align(Alignment.Center)
//                                        .size(16.dp)
//                                )
//                            }
                        }
                    }
                }
            }

            // Convert button
            Button(
                onClick = { showFileNameDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0554B9)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "Convert",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFFFFF),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }

    // Filename dialog
    if (showFileNameDialog) {
        AlertDialog(
            onDismissRequest = { showFileNameDialog = false },
            title = {
                Text(
                    "Rename File?",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
            },
            text = {
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { newValue ->
                        // Only allow alphanumeric and underscore characters
                        val sanitized = newValue.replace(Regex("[^a-zA-Z0-9_]"), "")
                        fileName = sanitized
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFileNameDialog = false
                        showAdLoadingScreen = true

                        // Prepare and show ad
                        prepareAndShowRewardedAd(
                            context,
                            rewardedAd,
                            onAdReady = {
                                showAdLoadingScreen = false
                                it.show(context as Activity) { rewardItem ->
                                    viewModel.requestPdfConversion(fileName, context) { success ->
                                        if (success) {
                                            navController.navigate("result_screen/$fileName")
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Failed to create PDF: No selected images or storage issue",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            },
                            onAdFailed = {
                                fun proceedWithPdfConversion() {
                                    viewModel.requestPdfConversion(fileName, context) { success ->
                                        if (success) {
                                            navController.navigate("result_screen/$fileName")
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Failed to create PDF: No selected images or storage issue",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }


                                showAdLoadingScreen = false
                                proceedWithPdfConversion()
                            }
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0554B9)
                    )
                ) {
                    Text(
                        "OK",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }
            },

            dismissButton = {

                Button(
                    onClick = { showFileNameDialog = false },
                    border = BorderStroke(1.dp, Color(0xFF0554B9)),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFFFFF)
                    )
                ) {
                    Text(
                        "No",
                        color = Color(0xFF0554B9),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }


            },
            containerColor = Color.White
        )

    }

    if (showAdLoadingScreen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Preparing Ad...",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
        }
    }
    // Edit image dialog
    showEditImageDialog?.let { fileInfo ->
        val bitmap = viewModel.getSelectedImageBitmap(fileInfo, context)
        bitmap?.let { bmp ->
            AlertDialog(
                onDismissRequest = { showEditImageDialog = null },
                title = { Text("Edit Image") },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .height(200.dp)
                                .fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IconButton(
                                onClick = {
                                    viewModel.rotateImage(fileInfo, context)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RotateRight,
                                    contentDescription = "Rotate"
                                )
                            }

                            // Here you could add more edit options like crop, etc.
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { showEditImageDialog = null }) {
                        Text("Done")
                    }
                }
            )
        }
    }

    // Loading indicator
    if (state.value.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Processing...",
                    color = Color.White
                )
            }
        }
    }
}
