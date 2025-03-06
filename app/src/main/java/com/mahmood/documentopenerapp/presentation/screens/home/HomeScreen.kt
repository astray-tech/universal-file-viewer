package com.mahmood.documentopenerapp.presentation.screens.home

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.navigation.NavHostController
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.domain.model.HomeItem
import com.mahmood.documentopenerapp.presentation.navigation.Screens
import com.mahmood.documentopenerapp.presentation.screens.dialog.PermissionDialog
import com.mahmood.documentopenerapp.presentation.viewModel.FileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: FileViewModel,
    navController: NavHostController
) {
    val context = LocalContext.current
    val showDialog = remember { mutableStateOf(false) }
    val search = remember { mutableStateOf("") }
    val refreshing = remember { mutableStateOf(false) }
    val isRefreshing by rememberUpdatedState(refreshing.value) // Ensure UI updates properly
    val scope = rememberCoroutineScope()
    // Request Storage Permissions
    LaunchedEffect(Unit) {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                if (!Environment.isExternalStorageManager()) {
                    showDialog.value = true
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
                }
            }
        }
    }

    if (showDialog.value) {
        PermissionDialog(
            onDismiss = { showDialog.value = false },
            onConfirm = {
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

    // Load Data Initially
    LaunchedEffect(Unit) {
        viewModel.loadFileStats()
    }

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

                // Search Bar
                Box(
                    modifier = Modifier
                        .height(238.dp) // Blue background height
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF0554B9), Color(0xFF022653)),
                                start = Offset(0f, 0f), // Top-left corner
                                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY) // Bottom-right corner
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
                                .padding(vertical = 12.dp, horizontal = 7.dp).clickable{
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
                            Text(stringResource(R.string.search_field_text))
                        }


                        // Banner Image - Half inside blue, half outside
                        Image(
                            painter = painterResource(R.drawable.home_banner),
                            contentDescription = "Home Banner",
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .width(378.dp)
                                .height(116.dp) // Control height
                                .offset(y = 35.dp), // Push half of the image outside
                        )
                    }
                }


                Spacer(
                    modifier = Modifier
                        .height(20.dp)

                )
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        stringResource(R.string.tools), fontSize = 26.sp,
                        color = Color(0xFF1C1E21),
                        fontWeight = FontWeight.Bold

                    )
                    Spacer(
                        modifier = Modifier
                            .height(16.dp)

                    )
                    val toolItems = listOf(
                        HomeItem("IMG to PDF", R.drawable.pdf_to_img_tool),
                        HomeItem("PDF to IMG", R.drawable.img_to_pdf_tool),
                        HomeItem("Scan to PDF", R.drawable.scan_to_pdf_tool),
                        HomeItem("Edit DOC", R.drawable.edit_pdf_tool),
                        HomeItem("Add Text", R.drawable.add_text_tool),
                    )

                    LazyRow(

                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(toolItems.size) { index ->
                            ToolsItemCard(
                                toolItems[index],
                                onClick = {
                                    val fileType = when (toolItems[index].name) {
                                        "IMG to PDF" -> "image/*"
                                        "PDF to IMG" -> "application/pdf"
                                        "Scan to PDF" -> "scan" // Add this line
                                        else -> ""
                                    }
                                    when {
                                        fileType == "application/pdf" -> {
                                            navController.navigate(
                                                Screens.ToolsScreen.createRoute(
                                                    fileType
                                                )
                                            )
                                        }
                                        fileType.startsWith("image") -> {
                                            navController.navigate(
                                                Screens.ImagesScreen.createRoute(
                                                    fileType
                                                )
                                            )
                                        }
                                        fileType == "scan" -> { // Add this block
                                            navController.navigate(Screens.ScanScreen.route)
                                        }
                                    }

                                }
                            )
                        }
                    }
                    Spacer(
                        modifier = Modifier
                            .height(16.dp)

                    )
                    Text(
                        stringResource(R.string.document), fontSize = 26.sp,
                        color = Color(0xFF1C1E21),
                        fontWeight = FontWeight.Bold

                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val documentItems = listOf(
                        HomeItem("All files", R.drawable.all_files_doc, fileStats.allFilesCount),
                        HomeItem("Excel Sheet", R.drawable.xls_files_docs, fileStats.xlsCount),

                        HomeItem("PDF", R.drawable.pdf_files_doc, fileStats.pdfCount),
                        HomeItem("Word", R.drawable.docx_files_doc, fileStats.docCount),
                        HomeItem("Power point", R.drawable.ppt_files_doc, fileStats.pptCount),
                        HomeItem("Image", R.drawable.image_files_doc, fileStats.imageCount),
                        HomeItem("TXT", R.drawable.txt_files_doc, fileStats.txtCount),
                        HomeItem("GIF", R.drawable.gif_files_doc, fileStats.gifCount),
                        HomeItem("JSON", R.drawable.json_files_doc, fileStats.jsonCount),
                        HomeItem("Videos", R.drawable.video_files_doc, fileStats.mp4Count),
                    )

                    LazyColumn(
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        items(documentItems.size) { index ->
                            HomeItemCard(
                                documentItems[index],
                                onClick = {
                                    val fileType = when (documentItems[index].name) {
                                        "All files" -> "*/*"
                                        "Image" -> "image/*"
                                        "Power point" -> "application/vnd.ms-powerpoint"
                                        "TXT" -> "text/plain"
                                        "PDF" -> "application/pdf"
                                        "Excel Sheet" -> "application/vnd.ms-excel"
                                        "Word" -> "application/msword"
                                        "GIF" -> "image/gif"
                                        "JSON" -> "application/json"
                                        "Videos" -> "video/mp4"
                                        else -> ""
                                    }
                                    if (fileType.isNotEmpty()) {
                                            navController.navigate(
                                                Screens.DocumentScreen.createRoute(
                                                    fileType
                                                )
                                            )


                                    }

                                }
                            )
                            if (index == documentItems.size - 1) {
                                Spacer(modifier = Modifier.height(70.dp))
                            }
                        }
                    }

                    // Tools Section


                }
            }
        }


    }
}

