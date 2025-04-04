package com.mahmood.documentopenerapp.presentation.screens.bookmark

import android.content.Intent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.ads.AdManager
import com.mahmood.documentopenerapp.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.documentopenerapp.domain.model.FileInfo
import com.mahmood.documentopenerapp.presentation.screens.documents_screen.DocumentRow
import com.mahmood.documentopenerapp.presentation.viewModel.FileViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarkScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: FileViewModel,
    isAdVisible: Boolean
) {
    val context = LocalContext.current
    val fileRepository = FileRepositoryImpl(context)

    // Get bookmarked files
    val bookmarkedFiles by viewModel.bookmarkedFiles.collectAsState()
    val currentTab by viewModel.currentBookmarkType.collectAsState()

    // Define tab options
    val tabs = listOf(
        TabItem("All", "*/*"),
        TabItem("PDF", "application/pdf"),
        TabItem(
            "Word",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document,application/msword"
        ),
        TabItem(
            "Excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,application/vnd.ms-excel"
        ),
        TabItem(
            "PPT",
            "application/vnd.ms-powerpoint,application/vnd.openxmlformats-officedocument.presentationml.presentation"
        ),
        TabItem("TXT", "text/plain"),
        TabItem("Image", "image/png,image/jpeg,image/webp"),
        TabItem("Video", "video/mp4"),
        TabItem("GIF", "image/gif"),
        TabItem("JSON", "application/json")
    )

    // State for selected tab
    var selectedTabIndex by remember { mutableStateOf(0) }

    // State for selection mode
    var isSelectionMode by remember { mutableStateOf(false) }

    // State for selected files
    var selectedFiles by remember { mutableStateOf(setOf<String>()) }

    // State for search mode
    var isSearchMode by remember { mutableStateOf(false) }

    // State for search query
    var searchQuery by remember { mutableStateOf("") }

    // State for sort by latest
    var sortByLatest by remember { mutableStateOf(false) }
    val adManager = remember { AdManager(context) }

    // Filtered files based on search query
    val filteredFiles = remember(bookmarkedFiles, searchQuery) {
        if (searchQuery.isEmpty()) {
            bookmarkedFiles
        } else {
            bookmarkedFiles.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

    // Sorted files based on latest toggle
    val displayedFiles = remember(filteredFiles, sortByLatest) {
        if (sortByLatest) {
            filteredFiles.sortedByDescending { it.lastModified }
        } else {
            filteredFiles
        }
    }

    // Load bookmarks on initial load
    LaunchedEffect(Unit) {
        viewModel.loadBookmarksByType("*/*")
    }

    // Load bookmarks when tab changes
    LaunchedEffect(selectedTabIndex) {
        viewModel.loadBookmarksByType(tabs[selectedTabIndex].mimeType)
    }

    // Share functionality
    val shareFiles = {
        if (selectedFiles.isNotEmpty()) {
            val fileUris = selectedFiles.mapNotNull { uri ->
                bookmarkedFiles.find { it.uri.toString() == uri }?.uri
            }

            if (fileUris.isNotEmpty()) {
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND_MULTIPLE
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(fileUris))
                    type = "*/*"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share files"))
            }
        }
    }

    // Position for selection box
    var selectionBoxVisible by remember { mutableStateOf(false) }
    LaunchedEffect(selectedFiles) {
        selectionBoxVisible = selectedFiles.isNotEmpty()
    }

    Scaffold(
        topBar = {
            if (isSearchMode) {
                // Search bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 36.dp, start = 4.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { isSearchMode = false }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = "Close search"
                        )}
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(stringResource(R.string.search_bookmarks)) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = "Search"
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = {
                                isSearchMode = false
                                searchQuery = ""
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close search"
                                )
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = TextFieldDefaults.textFieldColors(
                            containerColor = Color.White,
                            focusedIndicatorColor = Color(0xFF0554B9),
                            unfocusedIndicatorColor = Color.Gray,
                            focusedTextColor = Color.Black
                        ),
                        singleLine = true
                    )
                }

            } else {
                // Regular top bar
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFFFFFFFF)
                    ),
                    title = {
                        Text(
                            stringResource(R.string.bookmark),
                            fontSize = 24.sp,
                            color = Color.Black,
                        )
                    },
                    actions = {
                        // Select icon
                        IconButton(onClick = {
                            isSelectionMode = !isSelectionMode
                            selectedFiles = emptySet()
                        }) {
                            Image(
                                painter = painterResource(
                                    if (isSelectionMode) R.drawable.ic_selected
                                    else R.drawable.ic_not_selected

                                ),
                                contentDescription = "Select",
                                modifier = Modifier.size(28.dp)

                                )
                        }

                        // Latest icon
                        IconButton(onClick = { sortByLatest = !sortByLatest }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_latest),
                                contentDescription = "Latest",
                                tint = if (sortByLatest) Color(0xFF0554B9) else Color.Black,
                                modifier = Modifier.size(28.dp)

                            )
                        }
                        IconButton(onClick = { isSearchMode = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = "Search",
                                tint = Color.Black,
                                modifier = Modifier.size(28.dp)

                            )
                        }
                    }
                )
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Tab row
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    edgePadding = 16.dp,
                    containerColor = Color(0xFFE7F3FF),
                    contentColor = Color(0xFF0554B9),
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = Color(0xFF0554B9),
                            height = 2.dp
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, tab ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            selectedContentColor = Color.White,
                            unselectedContentColor = Color.Gray
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                                    .background(
                                        color = if (selectedTabIndex == index) Color(0xFFFFFFFF) else Color.Transparent,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.title,
                                    color = if (selectedTabIndex == index) Color(0xFF0554B9) else Color(0xFF0554B9),
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }

                    }
                }

                // Bookmark content
                if (displayedFiles.isEmpty()) {
                    // Empty state
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.no_file_img),
                            contentDescription = "",
                            modifier = Modifier
                                .width(230.dp)
                                .height(190.dp)
                        )

                        Text(
                            text = stringResource(R.string.oh),
                            modifier = Modifier.padding(top = 16.dp),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )

                        Text(
                            text = if (searchQuery.isNotEmpty())
                                "No files matching \"$searchQuery\""
                            else
                                stringResource(R.string.no_bookmark_text),
                            modifier = Modifier.padding(top = 8.dp),
                            fontSize = 18.sp,
                            color = Color.Black
                        )

                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.no_bookmark_text_2),
                                modifier = Modifier.padding(top = 8.dp),
                                fontSize = 18.sp,
                                color = Color.Black

                            )
                        }

                        Spacer(modifier = Modifier.height(46.dp))
                    }
                } else {
                    // Display list of bookmarked files
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = if (selectionBoxVisible || isAdVisible) 110.dp else 0.dp)
                    ) {
                        items(displayedFiles) { fileInfo ->
                            val isSelected = selectedFiles.contains(fileInfo.uri.toString())

                            if (isSelectionMode) {
                                // Selection mode row
                                SelectableDocumentRow(
                                    fileInfo = fileInfo,
                                    isSelected = isSelected,
                                    onSelectToggle = {
                                        selectedFiles = if (isSelected) {
                                            selectedFiles - fileInfo.uri.toString()
                                        } else {
                                            selectedFiles + fileInfo.uri.toString()
                                        }
                                    }
                                )
                            } else {
                                // Normal document row
                                DocumentRow(
                                    fileInfo = fileInfo,
                                    navController = navController,
                                    viewModel = viewModel,
                                    fileRepository = fileRepository,
                                    isBookmarkScreen = true,
                                    adManager = adManager
                                )
                            }
                        }

                    }

                }
            }



            // Selection actions box
            if (selectionBoxVisible) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 100.dp)
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .background(
                                color = Color.Black,
                                shape = RoundedCornerShape(16.dp)
                            )

                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Selected count
                        Text(
                            text = "${selectedFiles.size} selected",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Share icon
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { shareFiles() }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = Color(0xFF0554B9),
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "Share",
                                    fontSize = 12.sp,
                                    color = Color(0xFF0554B9)
                                )
                            }

                            // Delete icon (visual only, not functional)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_delete),
                                    contentDescription = "Delete",
                                    tint = Color(0xFF777777),
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "Delete",
                                    fontSize = 12.sp,
                                    color = Color(0xFF777777)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SelectableDocumentRow(
    fileInfo: FileInfo,
    isSelected: Boolean,
    onSelectToggle: () -> Unit
) {
    // Get file icon based on mime type
    val iconRes = getFileIconResourceByMimeType(fileInfo.mimeType)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onSelectToggle() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // File icon
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.width(48.dp).height(65.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))

        // File info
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


        // Selection checkbox
        Checkbox(
            checked = isSelected,
            onCheckedChange = { onSelectToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFF0554B9),
                uncheckedColor = Color.Gray
            )
        )
    }

    Spacer(modifier = Modifier.height(6.dp))

    HorizontalDivider(modifier = Modifier.height(1.dp).padding(horizontal = 16.dp),
        color = Color(0xFFE7F3FF)
    )
    Spacer(modifier = Modifier.height(6.dp))
}

// Helper function to get file icon resource based on mime type
fun getFileIconResourceByMimeType(mimeType: String): Int {
    return when {
        mimeType.startsWith("image/") -> R.drawable.image_files_doc
        mimeType.startsWith("video/") -> R.drawable.video_files_doc
        mimeType == "application/pdf" -> R.drawable.pdf_files_doc
        mimeType.contains("word") -> R.drawable.docx_files_doc
        mimeType.contains("excel") || mimeType.contains("spreadsheet") -> R.drawable.xls_files_docs
        mimeType.contains("powerpoint") || mimeType.contains("presentation") -> R.drawable.ppt_files_doc
        mimeType == "text/plain" -> R.drawable.txt_files_doc
        mimeType == "application/json" -> R.drawable.json_files_doc
        else -> R.drawable.all_files_doc
    }
}

// Helper function to format file size
fun getFormattedFileSize(sizeInBytes: Long): String {
    val kb = sizeInBytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0

    return when {
        gb >= 1 -> String.format("%.2f GB", gb)
        mb >= 1 -> String.format("%.2f MB", mb)
        kb >= 1 -> String.format("%.2f KB", kb)
        else -> "$sizeInBytes bytes"
    }
}

// Tab item data class
data class TabItem(
    val title: String,
    val mimeType: String
)