package com.mahmood.documentopenerapp.presentation.screens.documents_screen

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.documentopenerapp.domain.model.FileInfo
import com.mahmood.documentopenerapp.domain.usecase.shareFile
import com.mahmood.documentopenerapp.presentation.navigation.Screens
import com.mahmood.documentopenerapp.presentation.screens.dialog.FileInfoScreen
import com.mahmood.documentopenerapp.presentation.screens.dialog.RenameFileDialog
import com.mahmood.documentopenerapp.presentation.screens.doc.lib.CustomDocViewerActivity
import com.mahmood.documentopenerapp.presentation.screens.doc.lib.copyFileToCache
import com.mahmood.documentopenerapp.presentation.viewModel.FileViewModel
import com.mahmood.documentopenerapp.presentation.viewModel.ImageToPdfViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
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
    isBookmarkScreen: Boolean = false
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var showFileInfoDialog by remember { mutableStateOf(false) }
    // State to control bottom sheet visibility
    var showBottomSheet by remember { mutableStateOf(false) }

    // Check if file is bookmarked
    val isBookmarked by viewModel.isBookmarked(fileInfo).collectAsState(initial = false)

    val context = LocalContext.current

    val fileIcon = when (fileInfo.mimeType) {
        "application/pdf" -> R.drawable.pdf_files_doc // PDF icon
        "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> R.drawable.docx_files_doc // DOC icon
        "application/vnd.ms-powerpoint", "application/vnd.openxmlformats-officedocument.presentationml.presentation" -> R.drawable.ppt_files_doc // PPT icon
        "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" -> R.drawable.xls_files_docs // XLS icon
        "text/plain" -> R.drawable.txt_files_doc // TXT icon
        "image/jpeg", "image/png", "image/webp" -> R.drawable.image_files_doc // Image icon
        "image/gif" -> R.drawable.gif_files_doc // GIF icon
        "application/json" -> R.drawable.json_files_doc // JSON icon
        "video/mp4" -> R.drawable.video_files_doc // MP4 video icon
        else -> R.drawable.all_files_doc // Default unknown icon
    }
    val activity = context as? AppCompatActivity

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
                    Image(
                        painter = painterResource(fileIcon),
                        contentDescription = "Document Icon",
                        modifier = Modifier
                            .width(48.dp)
                            .height(59.dp)
                    )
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
                        // Add delete logic here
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
                fileRepository.updateLastViewedTime(fileInfo.uri.toString())
                // Open the document using an Intent
                val encodedUri = Uri.encode(fileInfo.uri.toString())
                when (fileInfo.mimeType) {
                    "application/pdf" -> navController.navigate(
                        Screens.PDFViewerScreen.createRoute(
                            encodedUri,
                            fileInfo.name
                        )
                    )

                    "video/mp4" -> navController.navigate(
                        Screens.MediaPlayerScreen.createRoute(
                            encodedUri,
                            fileInfo.name
                        )
                    )

                    "text/plain" -> navController.navigate(
                        Screens.TxtViewerScreen.createRoute(
                            encodedUri,
                            fileInfo.name
                        )
                    )

                    "application/json" -> navController.navigate(
                        Screens.JsonViewerScreen.createRoute(
                            encodedUri,
                            fileInfo.name
                        )
                    )

                    "image/gif" -> navController.navigate(
                        Screens.GifViewerScreen.createRoute(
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

                    "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> {
                        activity?.let {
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

                    "application/vnd.ms-powerpoint", "application/vnd.openxmlformats-officedocument.presentationml.presentation" -> {
                        activity?.let {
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

                    "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" ->
                        activity?.let {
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
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(fileIcon),
            contentDescription = "Document Icon",
            modifier = Modifier
                .width(48.dp)
                .height(65.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fileInfo.name,
                style = TextStyle(fontSize = 18.sp),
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
                    style = TextStyle(fontSize = 12.sp),
                    maxLines = 1,
                    color = Color(0xFF4B4B4B),
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = buildString {
                        val sizeInBytes = fileInfo.size
                        if (sizeInBytes > 1024 * 1024) {  // If size is greater than 1MB
                            append(String.format("%.2f", sizeInBytes / (1024.0 * 1024.0)))
                            append(" MB")
                        } else {  // Size is less than 1MB
                            append(String.format("%.2f", sizeInBytes / 1024.0))
                            append(" KB")
                        }
                    },
                    style = TextStyle(fontSize = 12.sp),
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

    HorizontalDivider(modifier = Modifier.height(1.dp).padding(horizontal = 16.dp),
        color = Color(0xFFE7F3FF)
        )
    Spacer(modifier = Modifier.height(6.dp))

    if (showRenameDialog == true) {
        RenameFileDialog(
            currentFileName = fileInfo.name,
            onRename = { newName ->
                val oldFile = File(fileInfo.uri.path ?: return@RenameFileDialog)
                val newFile = File(oldFile.parent, newName)

                val success = renameFile(context, fileInfo.uri, newName)
                if (success) {
                    viewModel.refreshFiles(fileInfo.mimeType) // Refresh files
                }

                showRenameDialog = false
            },
            onDismiss = {
                showRenameDialog = false
            }
        )
    }
    if (showFileInfoDialog == true) {
        FileInfoScreen(
            fileInfo,
            onDismiss = { showFileInfoDialog = false },
            updateLastViewed = {
                fileRepository.updateLastViewedTime(it)
            }
        )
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
        "application/pdf" -> R.drawable.ic_pdf // PDF icon
        "image/jpeg", "image/png", "image/webp" -> R.drawable.ic_img // Image icon
        else -> R.drawable.ic_doc // Default unknown icon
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
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fileInfo.name,
                style = TextStyle(fontSize = 16.sp),
                color = Color.Black,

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

