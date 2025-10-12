package com.mahmood.universalFileViewer.presentation.screens.home

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.mahmood.universalFileViewer.R
import com.mahmood.universalFileViewer.domain.model.HomeItem
import com.mahmood.universalFileViewer.presentation.navigation.Screens
import com.mahmood.universalFileViewer.presentation.screens.dialog.PermissionDialog
import com.mahmood.universalFileViewer.presentation.viewModel.FileViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: FileViewModel,
    navController: NavHostController,
    isAdVisible: Boolean = false
) {
    val context = LocalContext.current
    val showDialog = remember { mutableStateOf(false) }
    val search = remember { mutableStateOf("") }
    val refreshing = remember { mutableStateOf(false) }
    val isRefreshing by rememberUpdatedState(refreshing.value) // Ensure UI updates properly
    val scope = rememberCoroutineScope()

    // Add a state to track if we're returning from permission settings
    val hasRequestedPermission = remember { mutableStateOf(false) }
    val allFilesString = stringResource(R.string.all_files)
    val imageString = stringResource(R.string.image)
    val pptString = stringResource(R.string.ppt)
    val txtString = stringResource(R.string.txt)
    val pdfString = stringResource(R.string.pdf)
    val excelSheetString = stringResource(R.string.excel_sheet)
    val wordString = stringResource(R.string.word)
    val gifString = stringResource(R.string.gif)
    val jsonString = stringResource(R.string.json)
    val videosString = stringResource(R.string.videos)
    val imgToPdf = stringResource(R.string.img_to_pdf)
    val pdfToImg = stringResource(R.string.pdf_to_img)
    val scanToPdf = stringResource(R.string.scan_to_pdf)
    val recycleBin = stringResource(R.string.recycle_bin)
    // Request Storage Permissions
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Check if we're returning from a permission request
                if (hasRequestedPermission.value) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        if (Environment.isExternalStorageManager()) {
                            // Reset permission request flag
                            hasRequestedPermission.value = false
                            // Load files explicitly when returning with permission
                            viewModel.loadFileStats()
                        }
                    } else {
                        if (ContextCompat.checkSelfPermission(
                                context, Manifest.permission.READ_EXTERNAL_STORAGE
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            // Reset permission request flag
                            hasRequestedPermission.value = false
                            // Load files explicitly when returning with permission
                            viewModel.loadFileStats()
                        }
                    }
                } else {
                    // Regular resume, check permissions and load if granted
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        if (Environment.isExternalStorageManager()) {
                            viewModel.loadFileStats()
                        } else {
                            showDialog.value = true
                        }
                    } else {
                        if (ContextCompat.checkSelfPermission(
                                context, Manifest.permission.READ_EXTERNAL_STORAGE
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            viewModel.loadFileStats()
                        }
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                if (!Environment.isExternalStorageManager()) {
                    showDialog.value = true
                } else {
                    // Load files immediately if we already have permission
                    viewModel.loadFileStats()
                }
            }

            else -> {
                if (ContextCompat.checkSelfPermission(
                        context, Manifest.permission.READ_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context, Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    ActivityCompat.requestPermissions(
                        context as Activity,
                        arrayOf(
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                        ),
                        100
                    )
                } else {
                    // Load files immediately if we already have permission
                    viewModel.loadFileStats()
                }
            }
        }
    }

    if (showDialog.value) {
        PermissionDialog(
            onDismiss = { showDialog.value = false },
            onConfirm = {
                // Set flag that we've requested permissions
                hasRequestedPermission.value = true

                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
                context.startActivity(intent)
                showDialog.value = false
            }
        )
    }

    // Observe File Stats
    val fileStats by viewModel.fileStats.collectAsState()

    // Handle Refresh
    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            viewModel.loadFileStats()
            delay(500) // Shorter delay for better responsiveness
            refreshing.value = false
        }
    }

    // Swipe Refresh Layout
    SwipeRefresh(
        state = rememberSwipeRefreshState(isRefreshing = refreshing.value),
        onRefresh = {
            refreshing.value = true
            viewModel.loadFileStats() // Load data immediately
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                // Search Bar and Top Banner
                Box(
                    modifier = Modifier
                        .height(238.dp) // Blue background height
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF0554B9), Color(0xFF022653)),
                                start = Offset(0f, 0f),
                                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(top = 60.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .padding(vertical = 12.dp, horizontal = 7.dp)
                                .clickable {
                                    navController.navigate(Screens.SearchScreen.route)
                                    Toast.makeText(context, "Search", Toast.LENGTH_SHORT).show()
                                },
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = "Search",
                                tint = Color.Gray
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.search_field_text),
                                color = Color(0xFF4B4B4B)
                                )
                        }

                        // Banner Image - Half inside blue, half outside
                        Image(
                            painter = painterResource(R.drawable.banner_image),
                            contentDescription = "Home Banner",
                            
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)

                                .height(116.dp)
                                .offset(y = 35.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))


                // Make both sections scrollable with a single ScrollView
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {

                    // Tools Section
                    Text(
                        stringResource(R.string.tools),
                        fontSize = 26.sp,
                        color = Color(0xFF1C1E21),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Tools items with horizontal scrolling
                    val toolItems = listOf(
                        HomeItem(pdfToImg, R.drawable.pdf_to_img_tool),
                        HomeItem(imgToPdf, R.drawable.img_to_pdf_tool),
                        HomeItem(scanToPdf, R.drawable.scan_to_pdf_tool),
//                        HomeItem("Edit \nDOC", R.drawable.edit_pdf_tool),
                        HomeItem(recycleBin, R.drawable.recycle_bin_tool),
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(90.dp) // Fixed height for the row
                    ) {
                        items(toolItems.size) { index ->
                            ToolsItemCard(
                                toolItems[index],
                                onClick = {
                                    val fileType = when (toolItems[index].name) {
                                        imgToPdf -> "image/*"
                                        pdfToImg -> "application/pdf"
                                        scanToPdf -> "scan"
                                        recycleBin -> "bin"
                                        else -> ""
                                    }
                                    when {
                                        fileType == "application/pdf" -> {
                                            navController.navigate(
                                                Screens.ToolsScreen.createRoute(fileType)
                                            )
                                        }

                                        fileType.startsWith("image") -> {
                                            navController.navigate(
                                                Screens.ImagesScreen.createRoute(fileType)
                                            )
                                        }

                                        fileType == "scan" -> {
                                            navController.navigate(Screens.ScanScreen.route)
                                        }

                                        fileType == "bin" -> {
                                            navController.navigate(Screens.RecycleBinScreen.route)
                                        }
                                    }
                                },
                            )

                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Document Section
                    Text(
                        stringResource(R.string.document),
                        fontSize = 26.sp,
                        color = Color(0xFF1C1E21),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Document items without LazyColumn (to avoid nested scroll)
                    val documentItems = listOf(
                        HomeItem(stringResource(R.string.all_files), R.drawable.all_files_doc, fileStats.allFilesCount),
                        HomeItem(stringResource(R.string.excel_sheet), R.drawable.xls_files_docs, fileStats.xlsCount),
                        HomeItem(stringResource(R.string.pdf), R.drawable.pdf_files_doc, fileStats.pdfCount),
                        HomeItem(stringResource(R.string.word), R.drawable.docx_files_doc, fileStats.docCount),
                        HomeItem(stringResource(R.string.ppt), R.drawable.ppt_files_doc, fileStats.pptCount),
                        HomeItem(stringResource(R.string.image), R.drawable.image_files_doc, fileStats.imageCount),
                        HomeItem(stringResource(R.string.txt), R.drawable.txt_files_doc, fileStats.txtCount),
                        HomeItem(stringResource(R.string.gif), R.drawable.gif_files_doc, fileStats.gifCount),
                        HomeItem(stringResource(R.string.json), R.drawable.json_files_doc, fileStats.jsonCount),
                        HomeItem(stringResource(R.string.videos), R.drawable.video_files_doc, fileStats.mp4Count),
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 80.dp, start = 16.dp, end = 16.dp) // Add padding at the bottom
                    ) {
                        documentItems.forEach { item ->
                            HomeItemCard(
                                item,
                                onClick = {
                                    val fileType = when (item.name) {
                                        allFilesString -> "*/*"
                                        imageString -> "image/*"
                                        pptString -> "application/vnd.ms-powerpoint"
                                        txtString -> "text/plain"
                                        pdfString -> "application/pdf"
                                        excelSheetString -> "application/vnd.ms-excel"
                                        wordString -> "application/msword"
                                        gifString -> "image/gif"
                                        jsonString -> "application/json"
                                        videosString -> "video/mp4"
                                        else -> ""
                                    }
                                    if (fileType.isNotEmpty()) {
                                        navController.navigate(
                                            Screens.DocumentScreen.createRoute(fileType)
                                        )
                                    }
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(if (isAdVisible) 80.dp else 32.dp))
                }
            }
        }
    }
}

