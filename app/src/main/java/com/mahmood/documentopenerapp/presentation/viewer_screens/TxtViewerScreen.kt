package com.mahmood.documentopenerapp.presentation.viewer_screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.domain.repository.TxtViewerRepository
import com.mahmood.documentopenerapp.domain.usecase.TxtFileViewerUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TxtViewerScreen(
    uri: Uri?,
    modifier: Modifier = Modifier,
    txtFileViewerUseCase: TxtFileViewerUseCase,
    fileName: String,
    navController: NavHostController
) {
    val context = LocalContext.current
    var fileContent by remember(uri) {
        mutableStateOf(uri?.let { txtFileViewerUseCase.getFileContent(it) } ?: "")
    }

    var isLoading by remember { mutableStateOf(uri != null) }

    // Load content in a coroutine to prevent UI freezing with large files
    LaunchedEffect(uri) {
        uri?.let {
            isLoading = true
            // Use a background dispatcher for file operations
            withContext(Dispatchers.IO) {
                try {
                    fileContent = txtFileViewerUseCase.getFileContent(it)
                } catch (e: Exception) {
                    fileContent = "Error loading file: ${e.localizedMessage}"
                }
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        fileName,
                        fontSize = 18.sp,
                        modifier = Modifier.width(200.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.Black,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                },

            )
        },
        containerColor = Color(0xFFFAFAFA)
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator()
                }
                fileContent.isNotEmpty() -> {
                    // Use LazyColumn for efficient rendering of large text files
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(),
                        color = Color.White,
                        shape = MaterialTheme.shapes.medium,
                        shadowElevation = 2.dp
                    ) {
                        val lines = remember(fileContent) {
                            fileContent.split("\n")
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            items(lines.size) { index ->
                                Text(
                                    text = lines[index],
                                    color = Color.Black,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
                else -> {
                    Text(
                        text = "No content to display",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

// Repository implementation for TxtViewerRepository
class TxtViewerRepositoryImpl(private val context: Context) : TxtViewerRepository {
    override fun readTextFile(uri: Uri): String {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.bufferedReader().use { it.readText() }
            } ?: "Unable to read file"
        } catch (e: Exception) {
            "Error reading file: ${e.localizedMessage}"
        }
    }

    override fun getFileName(uri: Uri): String? {
        return try {
            // Get file name from URI
            var fileName: String? = null
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex >= 0) {
                    fileName = cursor.getString(nameIndex)
                }
            }
            fileName
        } catch (e: Exception) {
            null
        }
    }
}
