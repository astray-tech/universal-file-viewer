package com.mahmood.universalFileViewer.presentation.screens.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mahmood.universalFileViewer.R
import com.mahmood.universalFileViewer.ads.AdManager
import com.mahmood.universalFileViewer.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.universalFileViewer.presentation.screens.bookmark.TabItem
import com.mahmood.universalFileViewer.presentation.screens.documents_screen.DocumentRow
import com.mahmood.universalFileViewer.presentation.viewModel.FileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookMarkSearchScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: FileViewModel
) {
    val context = LocalContext.current
    val fileRepository = FileRepositoryImpl(context)
    val adManager = remember { AdManager(context) }

    // State for search query
    var searchQuery by remember { mutableStateOf("") }

    // State for selected tab
    var selectedTabIndex by remember { mutableStateOf(0) }

    // Get bookmarked files
    val bookmarkedFiles by viewModel.bookmarkedFiles.collectAsState()

    // Define tab options (same as BookmarkScreen)
    val tabs = listOf(
        TabItem("All", "*/*"),
        TabItem("PDF", "application/pdf"),
        TabItem("Word", "application/vnd.openxmlformats-officedocument.wordprocessingml.document,application/msword"),
        TabItem("Excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,application/vnd.ms-excel"),
        TabItem("PPT", "application/vnd.ms-powerpoint,application/vnd.openxmlformats-officedocument.presentationml.presentation"),
        TabItem("TXT", "text/plain"),
        TabItem("Image", "image/png,image/jpeg,image/webp"),
        TabItem("Video", "video/mp4"),
        TabItem("GIF", "image/gif"),
        TabItem("JSON", "application/json")
    )

    // Filtered files based on search query and tab selection
    val filteredFiles = remember(bookmarkedFiles, searchQuery, selectedTabIndex) {
        val mimeTypes = tabs[selectedTabIndex].mimeType.split(",")

        // First filter by tab selection
        val tabFilteredFiles = if (selectedTabIndex == 0) {
            // "All" tab selected
            bookmarkedFiles
        } else {
            // Specific tab selected
            bookmarkedFiles.filter { fileInfo ->
                mimeTypes.any { mimeType ->
                    fileInfo.mimeType.matches(mimeType.toRegex())
                }
            }
        }

        // Then filter by search query
        if (searchQuery.isEmpty()) {
            tabFilteredFiles
        } else {
            tabFilteredFiles.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

    // Load bookmark data when tab changes
    LaunchedEffect(selectedTabIndex) {
        viewModel.loadBookmarksByType(tabs[selectedTabIndex].mimeType)
    }

    Scaffold(
        topBar = {
            // Search bar
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                placeholder = { Text("Search files") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                trailingIcon = {
                    Row {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Color(0xFF0554B9),
                    unfocusedIndicatorColor = Color.Gray
                ),
                singleLine = true
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Tab row (same as BookmarkScreen)
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                edgePadding = 16.dp,
                containerColor = Color.White,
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
                        text = { Text(tab.title) },
                        selectedContentColor = Color(0xFF0554B9),
                        unselectedContentColor = Color.Gray
                    )
                }
            }

            // Search results
            if (filteredFiles.isEmpty()) {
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
                        text = "No results found",
                        modifier = Modifier.padding(top = 16.dp),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (searchQuery.isNotEmpty()) {
                        Text(
                            text = "No files matching \"$searchQuery\"",
                            modifier = Modifier.padding(top = 8.dp),
                            fontSize = 18.sp
                        )
                    } else {
                        Text(
                            text = "No files found in this category",
                            modifier = Modifier.padding(top = 8.dp),
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(46.dp))
                }
            } else {
                // Display search results
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    items(filteredFiles) { fileInfo ->
                        DocumentRow(
                            fileInfo = fileInfo,
                            navController = navController,
                            viewModel = viewModel,
                            fileRepository = fileRepository,
                            isBookmarkScreen = false,
                            adManager = adManager
                        )
                    }
                }
            }
        }
    }
}