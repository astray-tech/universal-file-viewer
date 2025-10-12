package com.mahmood.universalFileViewer.presentation.screens.documents_screen

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.mahmood.universalFileViewer.R
import com.mahmood.universalFileViewer.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.universalFileViewer.domain.model.FileInfo
import com.mahmood.universalFileViewer.presentation.navigation.Screens
import com.mahmood.universalFileViewer.presentation.screens.dialog.FileInfoScreen
import com.mahmood.universalFileViewer.presentation.screens.dialog.RenameFileDialog
import com.mahmood.universalFileViewer.presentation.screens.doc.lib.CustomDocViewerActivity
import com.mahmood.universalFileViewer.presentation.screens.doc.lib.copyFileToCache
import com.mahmood.universalFileViewer.presentation.viewModel.FileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.mahmood.universalFileViewer.ads.AdManager
import com.mahmood.universalFileViewer.data.database.AppDatabase
import com.mahmood.universalFileViewer.domain.repository.RecycleBinRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentRow(
    fileInfo: FileInfo,
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: FileViewModel,
    fileRepository: FileRepositoryImpl,
    adManager: AdManager,
    isBookmarkScreen: Boolean = false
) {
    val context = LocalContext.current
    val activity = context as? AppCompatActivity

    val recycleBinRepository = RecycleBinRepository(context, AppDatabase.getDatabase(context).recycleBinDao())
    var showRenameDialog by remember { mutableStateOf(false) }
    var showFileInfoDialog by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }

    // Check if file is bookmarked
    val isBookmarked by viewModel.isBookmarked(fileInfo).collectAsState(initial = false)

    val fileIcon = when (fileInfo.mimeType) {
        "application/pdf" -> R.drawable.pdf_files_doc
        "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> R.drawable.docx_files_doc
        "application/vnd.ms-powerpoint", "application/vnd.openxmlformats-officedocument.presentationml.presentation" -> R.drawable.ppt_files_doc
        "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" -> R.drawable.xls_files_docs
        "text/plain" -> R.drawable.txt_files_doc
        "image/jpeg", "image/png", "image/webp" -> R.drawable.image_files_doc
        "image/gif" -> R.drawable.gif_files_doc
        "application/json" -> R.drawable.json_files_doc
        "video/mp4" -> R.drawable.video_files_doc
        else -> R.drawable.all_files_doc
    }

    // Function to determine if file should show thumbnail - ENHANCED
    val shouldShowThumbnail = remember(fileInfo.mimeType, fileInfo.uri) {
        val isImage = fileInfo.mimeType.startsWith("image/")
        val isVideo = fileInfo.mimeType.startsWith("video/")
        val shouldShow = isImage || isVideo

        // Enhanced debug logging
        Log.d("DocumentRow", "=== THUMBNAIL CHECK ===")
        Log.d("DocumentRow", "File: ${fileInfo.name}")
        Log.d("DocumentRow", "MimeType: '${fileInfo.mimeType}' (length: ${fileInfo.mimeType.length})")
        Log.d("DocumentRow", "Is Image: $isImage")
        Log.d("DocumentRow", "Is Video: $isVideo")
        Log.d("DocumentRow", "Should Show: $shouldShow")
        Log.d("DocumentRow", "URI: ${fileInfo.uri}")

        shouldShow
    }

    // FIXED: Helper function to create ImageRequest with enhanced video support
    fun createImageRequest(uri: Uri): ImageRequest {
        Log.d("DocumentRow", "Creating ImageRequest for URI: $uri, MimeType: ${fileInfo.mimeType}")

        return ImageRequest.Builder(context)
            .data(uri)
            .crossfade(200) // Shorter crossfade for faster appearance
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .apply {
                if (fileInfo.mimeType.startsWith("video/")) {
                    Log.d("DocumentRow", "Setting video frame extraction for: ${fileInfo.name}")

                    // SOLUTION: Use 1000ms (1 second) instead of 0ms
                    // This eliminates the 2-3 second delay by finding a reliable keyframe
                    videoFrameMillis(1000)

                    // Add video-specific configurations for better performance
                    allowHardware(false) // Sometimes helps with video decoding
                }
            }
            .listener(
                onStart = {
                    Log.d("DocumentRow", "Started loading thumbnail for: ${fileInfo.name}")
                },
                onSuccess = { _, result ->
                    Log.d("DocumentRow", "Successfully loaded thumbnail for: ${fileInfo.name}")
                    Log.d("DocumentRow", "Result type: ${result.drawable::class.simpleName}")
                },
                onError = { _, result ->
                    Log.e("DocumentRow", "Failed to load thumbnail for: ${fileInfo.name}")
                    Log.e("DocumentRow", "Error: ${result.throwable?.message}")
                    Log.e("DocumentRow", "Error type: ${result.throwable?.javaClass?.simpleName}")
                    result.throwable?.printStackTrace()
                }
            )
            .build()
    }

    // Bottom sheet content
    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 30.dp)
            ) {
                // File header information
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Thumbnail/Icon in bottom sheet - ENHANCED
                    if (shouldShowThumbnail) {
                        AsyncImage(
                            model = createImageRequest(fileInfo.uri),
                            contentDescription = "File Thumbnail",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(48.dp)
                                .height(59.dp)
                                .clip(RoundedCornerShape(8.dp))
                                , // Debug background
                            error = painterResource(fileIcon),
                            placeholder = painterResource(fileIcon),
                            fallback = painterResource(fileIcon),
                            onLoading = {
                                Log.d("DocumentRow", "Loading thumbnail in bottom sheet for: ${fileInfo.name}")
                            },
                            onSuccess = {
                                Log.d("DocumentRow", "Thumbnail loaded successfully in bottom sheet for: ${fileInfo.name}")
                            },
                            onError = {
                                Log.e("DocumentRow", "Thumbnail failed in bottom sheet for: ${fileInfo.name}")
                            }
                        )
                    } else {
                        Image(
                            painter = painterResource(fileIcon),
                            contentDescription = "Document Icon",
                            modifier = Modifier
                                .width(48.dp)
                                .height(59.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = fileInfo.name,
                            style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                            color = Color(0xFF1D1B20),
                            modifier = Modifier.width(200.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row {
                            Text(
                                text = SimpleDateFormat(
                                    "dd/MM/yy",
                                    Locale.getDefault()
                                ).format(Date(fileInfo.lastModified)),
                                style = TextStyle(fontSize = 12.sp),
                                maxLines = 1,
                                color = Color(0xFF4B4B4B)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = buildString {
                                    val sizeInBytes = fileInfo.size
                                    if (sizeInBytes > 1024 * 1024) {
                                        append(
                                            String.format(
                                                "%.2f",
                                                sizeInBytes / (1024.0 * 1024.0)
                                            )
                                        )
                                        append(" MB")
                                    } else {
                                        append(String.format("%.2f", sizeInBytes / 1024.0))
                                        append(" KB")
                                    }
                                },
                                style = TextStyle(fontSize = 12.sp),
                                maxLines = 1,
                                color = Color(0xFF4B4B4B)
                            )
                        }
                    }
                }

                // Bookmark action
                BottomSheetActionRow(
                    icon = if (isBookmarked) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark,
                    title = if (isBookmarked) "Remove Bookmark" else "Add Bookmark",
                    onClick = {
                        viewModel.toggleBookmark(fileInfo, isBookmarked)
                        showBottomSheet = false
                    }
                )

                // Action rows
                BottomSheetActionRow(
                    icon = R.drawable.ic_rename,
                    title = "Rename",
                    onClick = {
                        showRenameDialog = true
                        showBottomSheet = false
                    }
                )

                BottomSheetActionRow(
                    icon = R.drawable.ic_share,
                    title = "Share",
                    onClick = {
                        shareFile(context, fileInfo)
                        showBottomSheet = false
                    }
                )

                BottomSheetActionRow(
                    icon = R.drawable.ic_info,
                    title = "Info",
                    onClick = {
                        showFileInfoDialog = true
                        showBottomSheet = false
                    }
                )

                BottomSheetActionRow(
                    icon = R.drawable.ic_delete_withbg,
                    title = "Delete",
                    onClick = {
                        CoroutineScope(Dispatchers.IO).launch {
                            val success = recycleBinRepository.moveToRecycleBin(fileInfo) {
                                if (isBookmarkScreen) {
                                    viewModel.loadBookmarksByType(viewModel.currentBookmarkType.value)
                                }
                            }

                            withContext(Dispatchers.Main) {
                                if (success) {
                                    Toast.makeText(context, "${fileInfo.name} moved to Recycle Bin", Toast.LENGTH_SHORT).show()
                                    viewModel.removeFileFromCurrentList(fileInfo)
                                } else {
                                    Toast.makeText(context, "Failed to delete ${fileInfo.name}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        showBottomSheet = false
                    }
                )
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable {
                // Show ad before navigation
                activity?.let {
                    adManager.showInterstitialAd(it) {
                        // Navigation logic moved inside ad callback
                        fileRepository.updateLastViewedTime(fileInfo.uri.toString())
                        val encodedUri = Uri.encode(fileInfo.uri.toString())

                        when {
                            fileInfo.mimeType == "application/pdf" -> navController.navigate(
                                Screens.PDFViewerScreen.createRoute(
                                    encodedUri,
                                    fileInfo.name
                                )
                            )

                            fileInfo.mimeType.startsWith("video/") -> navController.navigate(
                                Screens.MediaPlayerScreen.createRoute(
                                    encodedUri,
                                    fileInfo.name
                                )
                            )

                            fileInfo.mimeType == "text/plain" -> navController.navigate(
                                Screens.TxtViewerScreen.createRoute(
                                    encodedUri,
                                    fileInfo.name
                                )
                            )

                            fileInfo.mimeType == "application/json" -> navController.navigate(
                                Screens.JsonViewerScreen.createRoute(
                                    encodedUri,
                                    fileInfo.name
                                )
                            )

                            fileInfo.mimeType == "image/gif" -> navController.navigate(
                                Screens.GifViewerScreen.createRoute(
                                    encodedUri,
                                    fileInfo.name
                                )
                            )

                            fileInfo.mimeType.startsWith("image/") -> navController.navigate(
                                Screens.ImgViewerScreen.createRoute(
                                    encodedUri,
                                    fileInfo.name
                                )
                            )

                            fileInfo.mimeType.contains("word") -> {
                                activity.let {
                                    val docFilePath = copyFileToCache(context, fileInfo.uri)
                                    if (docFilePath != null) {
                                        val fileUri = Uri.fromFile(File(docFilePath))
                                        CustomDocViewerActivity.launchCustomDocViewer(
                                            activity = it,
                                            docSourceType = 1,
                                            path = fileUri.toString()
                                        )
                                    }
                                }
                            }

                            fileInfo.mimeType.contains("powerpoint") || fileInfo.mimeType.contains("presentation") -> {
                                activity.let {
                                    val docFilePath = copyFileToCache(context, fileInfo.uri)
                                    if (docFilePath != null) {
                                        val fileUri = Uri.fromFile(File(docFilePath))
                                        CustomDocViewerActivity.launchCustomDocViewer(
                                            activity = it,
                                            docSourceType = 1,
                                            path = fileUri.toString()
                                        )
                                    }
                                }
                            }

                            fileInfo.mimeType.contains("excel") || fileInfo.mimeType.contains("spreadsheet") -> {
                                activity.let {
                                    val docFilePath = copyFileToCache(context, fileInfo.uri)
                                    if (docFilePath != null) {
                                        val fileUri = Uri.fromFile(File(docFilePath))
                                        CustomDocViewerActivity.launchCustomDocViewer(
                                            activity = it,
                                            docSourceType = 1,
                                            path = fileUri.toString()
                                        )
                                    }
                                }
                            }
                        }
                    }
                } ?: run {
                    // Fallback if activity is null (direct navigation)
                    fileRepository.updateLastViewedTime(fileInfo.uri.toString())
                    val encodedUri = Uri.encode(fileInfo.uri.toString())
                }
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Main thumbnail/icon in the row - ENHANCED
        if (shouldShowThumbnail) {
            AsyncImage(
                model = createImageRequest(fileInfo.uri),
                contentDescription = "File Thumbnail",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(48.dp)
                    .height(65.dp)
                    .clip(RoundedCornerShape(8.dp))
                    , // Debug background to see if space is allocated
                error = painterResource(fileIcon),
                placeholder = painterResource(fileIcon),
                fallback = painterResource(fileIcon),
                onLoading = {
                    Log.d("DocumentRow", "Loading thumbnail in main row for: ${fileInfo.name}")
                },
                onSuccess = {
                    Log.d("DocumentRow", "Thumbnail loaded successfully in main row for: ${fileInfo.name}")
                },
                onError = {
                    Log.e("DocumentRow", "Thumbnail failed in main row for: ${fileInfo.name}")
                }
            )
        } else {
            Image(
                painter = painterResource(fileIcon),
                contentDescription = "Document Icon",
                modifier = Modifier
                    .width(48.dp)
                    .height(65.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fileInfo.name,
                style = TextStyle(fontSize = 16.sp),
                color = Color(0xFF1D1B20),
                modifier = Modifier.width(150.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text(
                    text = SimpleDateFormat(
                        "dd/MM/yy",
                        Locale.getDefault()
                    ).format(Date(fileInfo.lastModified)),
                    style = TextStyle(fontSize = 11.sp),
                    maxLines = 1,
                    color = Color(0xFF4B4B4B),
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = buildString {
                        val sizeInBytes = fileInfo.size
                        if (sizeInBytes > 1024 * 1024) {
                            append(String.format("%.2f", sizeInBytes / (1024.0 * 1024.0)))
                            append(" MB")
                        } else {
                            append(String.format("%.2f", sizeInBytes / 1024.0))
                            append(" KB")
                        }
                    },
                    style = TextStyle(fontSize = 11.sp),
                    maxLines = 1,
                    color = Color(0xFF4B4B4B),
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            painter = painterResource(if (isBookmarked) R.drawable.ic_star_filled else R.drawable.ic_star_outline),
            contentDescription = "Bookmark",
            tint = if (isBookmarked) Color(0xFFFFC107) else Color.Gray,
            modifier = Modifier.clickable {
                viewModel.toggleBookmark(fileInfo, isBookmarked)
            }
        )
        Spacer(modifier = Modifier.width(16.dp))
        Icon(
            painter = painterResource(R.drawable.ic_more),
            contentDescription = "More options",
            tint = Color.Black,
            modifier = Modifier.clickable {
                showBottomSheet = true
            }
        )
    }
    Spacer(modifier = Modifier.height(6.dp))

    HorizontalDivider(
        modifier = Modifier
            .height(1.dp)
            .padding(horizontal = 16.dp),
        color = Color(0xFFE7F3FF)
    )
    Spacer(modifier = Modifier.height(6.dp))

    if (showRenameDialog) {
        RenameFileDialog(
            currentFileName = fileInfo.name,
            onRename = { newName ->
                val success = renameFile(context, fileInfo.uri, newName)
                viewModel.forceRefresh(fileInfo.mimeType)
                showRenameDialog = false
            },
            onDismiss = {
                showRenameDialog = false
            }
        )
    }

    if (showFileInfoDialog) {
        FileInfoScreen(
            fileInfo,
            onDismiss = { showFileInfoDialog = false },
            updateLastViewed = {
                fileRepository.updateLastViewedTime(it)
            }
        )
    }
}

fun getTimeSinceDeleted(deletedAt: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - deletedAt

    return when {
        diff < 60 * 1000 -> "just now"
        diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} minutes ago"
        diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} hours ago"
        else -> "${diff / (24 * 60 * 60 * 1000)} days ago"
    }
}
fun renameFile(context: Context, fileUri: Uri, newFileName: String): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val contentResolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, newFileName)
        }
        val updatedRows = contentResolver.update(fileUri, values, null, null)
        if (updatedRows > 0) {
            Toast.makeText(context, "File renamed successfully", Toast.LENGTH_SHORT).show()
            true
        } else {
            Toast.makeText(context, "Rename failed", Toast.LENGTH_SHORT).show()
            false
        }
    } else {
        val oldFile = File(fileUri.path ?: return false)
        val newFile = File(oldFile.parent, newFileName)
        if (oldFile.renameTo(newFile)) {
            Toast.makeText(context, "File renamed successfully", Toast.LENGTH_SHORT).show()
            true
        } else {
            Toast.makeText(context, "Rename failed", Toast.LENGTH_SHORT).show()
            false
        }
    }
}
fun shareFile(context: Context, fileInfo: FileInfo) {
    val fileUri = fileInfo.uri

    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = fileInfo.mimeType
        putExtra(Intent.EXTRA_STREAM, fileUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) // Required for file access
    }

    context.startActivity(Intent.createChooser(shareIntent, "Share File"))
}

@Composable
fun PDFRow(
    modifier: Modifier = Modifier,
    fileInfo: FileInfo,
    navController: NavHostController,
) {

    var isFavourite by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val fileIcon = when (fileInfo.mimeType) {
        "application/pdf" -> R.drawable.pdf_files_doc // PDF icon
        "image/jpeg", "image/png", "image/webp" -> R.drawable.image_files_doc // Image icon
        else -> R.drawable.docx_files_doc // Default unknown icon
    }
    val activity = context as? AppCompatActivity


    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable {
                // Open the document using an Intent
                val encodedUri = Uri.encode(fileInfo.uri.toString())
                when (fileInfo.mimeType) {
                    "application/pdf" -> navController.navigate(
                        Screens.PDFToImagesScreen.createRoute(
                            encodedUri,
                            fileInfo.name
                        )
                    )

                    "image/jpeg", "image/png", "image/webp" -> navController.navigate(
                        Screens.ImgViewerScreen.createRoute(
                            encodedUri,
                            fileInfo.name
                        )
                    )


                }
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(fileIcon),
            contentDescription = "Document Icon",
            modifier = Modifier.width(48.dp).height(65.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fileInfo.name,
                style = TextStyle(fontSize = 16.sp),
                color = Color.Black,
                modifier = Modifier.width(150.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Size: ${fileInfo.size / 1024} KB",
                style = TextStyle(fontSize = 12.sp, color = Color.Gray),
                maxLines = 1,
                color = Color.Black,

                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            painter = painterResource(if (isFavourite) R.drawable.ic_star_filled else R.drawable.ic_star_outline),
            contentDescription = "Star",
            tint = if (isFavourite) Color.Yellow else Color.Gray,
            modifier = Modifier.clickable {
                isFavourite = !isFavourite
            }
        )
    }
    Spacer(modifier = Modifier.height(6.dp))

    HorizontalDivider(modifier = Modifier.height(1.dp).padding(horizontal = 16.dp),
        color = Color(0xFFE7F3FF)
    )
    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
fun ImageItem(
    fileInfo: FileInfo,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .border(width = 1.dp, color = Color(0xFDE3E3E3), shape = RoundedCornerShape(8.dp))

            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        // State for loading
        var isLoading by remember { mutableStateOf(true) }
        var isError by remember { mutableStateOf(false) }

        // Use SubcomposeAsyncImage instead of AsyncImage
        Box{
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(fileInfo.uri)
                    .crossfade(true)
                    .size(300) // Target size for thumbnails
                    .build(),
                contentDescription = fileInfo.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onLoading = { isLoading = true },
                onSuccess = { isLoading = false; isError = false },
                onError = { isLoading = false; isError = true },
                loading = {
                    Box(modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ){
                        CircularProgressIndicator(
                            modifier = Modifier.size(25.dp)
                        )
                    }

                },
                error = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BrokenImage,
                            contentDescription = "Failed to load",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            "Error",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            )

        }


        // Selected indicator
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_selected),
                    contentDescription = "Selected",
                )
            }
        }else{
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_selected_whote),
                    contentDescription = "Selected"
                )
            }
        }

        // Show filename at bottom

    }
}

