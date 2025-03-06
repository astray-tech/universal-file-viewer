package com.mahmood.documentopenerapp.presentation.screens.search

import android.net.Uri
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.documentopenerapp.domain.model.FileInfo
import com.mahmood.documentopenerapp.presentation.screens.documents_screen.DocumentRow
import com.mahmood.documentopenerapp.presentation.viewModel.FileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    navController: NavHostController,
    viewModel: FileViewModel,
    fileRepository: FileRepositoryImpl
) {
    val context = LocalContext.current
    val searchQuery = remember { mutableStateOf("") }
    val isFocused = remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    // State for loading indication
    val isLoading = remember { mutableStateOf(true) }

    // State for search results
    val searchResults = remember { mutableStateListOf<FileInfo>() }

    // State for recent searches
    val recentSearches = remember {
        mutableStateListOf<String>()
    }

    // Collect files from ViewModel
    val allFiles by viewModel.files.collectAsState()

    // Load all files when the screen is first loaded - but don't block the UI
    LaunchedEffect(Unit) {
        // First, just load the recent searches to show UI quickly
        recentSearches.clear()
        recentSearches.addAll(getRecentSearches(context))

        // Then trigger file loading in the ViewModel on a background thread
        viewModel.loadFilesByType("*/*")

        // Lastly, request focus on the search field
        focusRequester.requestFocus()
    }

    // Track loading state changes
    LaunchedEffect(allFiles) {
        // When we have files, we're no longer loading
        if (allFiles.isNotEmpty()) {
            isLoading.value = false
            Log.d("SearchScreen", "Loaded ${allFiles.size} files successfully")
        }
    }

    // Update search results when query changes or files are loaded
    LaunchedEffect(searchQuery.value, allFiles) {
        if (searchQuery.value.isNotEmpty() && allFiles.isNotEmpty()) {
            // Search in a coroutine to avoid blocking UI
            withContext(Dispatchers.Default) {
                val results = allFiles.filter { fileInfo ->
                    fileInfo.name.contains(searchQuery.value, ignoreCase = true)
                }

                withContext(Dispatchers.Main) {
                    searchResults.clear()
                    searchResults.addAll(results)
                    Log.d("SearchScreen", "Found ${results.size} results for '${searchQuery.value}'")
                }
            }
        } else {
            searchResults.clear()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Top app bar with back button and title
        TopAppBar(
            title = { Text("Search Files") },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF0554B9),
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White
            )
        )

        // Search bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column {
                // Search input field
                OutlinedTextField(
                    value = searchQuery.value,
                    onValueChange = { searchQuery.value = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { isFocused.value = it.isFocused },
                    placeholder = { Text("Search files...") },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_search),
                            contentDescription = "Search",
                            tint = Color.Gray
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.value.isNotEmpty()) {
                            IconButton(onClick = { searchQuery.value = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear search"
                                )
                            }
                        } else if (isLoading.value) {
                            // Show loading indicator while files are being loaded
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF0554B9)
                            )
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFF0554B9),
                        unfocusedBorderColor = Color.LightGray
                    ),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (searchQuery.value.isNotEmpty()) {
                                saveRecentSearch(context, searchQuery.value)
                                // Refresh recent searches
                                recentSearches.clear()
                                recentSearches.addAll(getRecentSearches(context))
                                // Clear focus to show full results
                                focusRequester.freeFocus()
                            }
                        }
                    )
                )

                // Search dropdown (suggestions or recent searches)
                AnimatedVisibility(
                    visible = isFocused.value,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp),
                        color = Color.White,
                        shadowElevation = 4.dp
                    ) {
                        if (searchQuery.value.isEmpty()) {
                            // Show recent searches
                            if (recentSearches.isNotEmpty()) {
                                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(
                                        text = "Recent Searches",
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )

                                    LazyColumn(
                                        modifier = Modifier.heightIn(max = 300.dp)
                                    ) {
                                        items(recentSearches) { search ->
                                            RecentSearchItem(
                                                query = search,
                                                onSearchClick = {
                                                    searchQuery.value = search
                                                    saveRecentSearch(context, search)
                                                    // Refresh recent searches
                                                    recentSearches.clear()
                                                    recentSearches.addAll(getRecentSearches(context))
                                                },
                                                onDeleteClick = {
                                                    removeRecentSearch(context, search)
                                                    recentSearches.remove(search)
                                                }
                                            )
                                        }
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No recent searches")
                                }
                            }
                        } else {
                            // Show search suggestions or loading
                            if (isLoading.value) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CircularProgressIndicator(color = Color(0xFF0554B9))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Loading files...", color = Color.Gray)
                                    }
                                }
                            } else if (searchResults.isNotEmpty()) {
                                LazyColumn(
                                    modifier = Modifier.heightIn(max = 300.dp)
                                ) {
                                    items(searchResults) { fileInfo ->
                                        SearchResultItem(
                                            fileInfo = fileInfo,
                                            onClick = {
                                                saveRecentSearch(context, searchQuery.value)
                                                // Refresh recent searches
                                                recentSearches.clear()
                                                recentSearches.addAll(getRecentSearches(context))

                                                // Open the file
                                                val encodedUri = Uri.encode(fileInfo.uri.toString())
                                                openFile(fileInfo, encodedUri, navController, context)
                                            }
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No results found")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Full search results when a search is performed and focus is lost
        if (searchQuery.value.isNotEmpty() && !isFocused.value) {
            if (isLoading.value) {
                // Show loading indicator
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF0554B9))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Loading files...", color = Color.Gray)
                    }
                }
            } else {
                Text(
                    text = "Search Results for \"${searchQuery.value}\"",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                if (searchResults.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        items(searchResults) { fileInfo ->
                            DocumentRow(
                                fileInfo = fileInfo,
                                navController = navController,
                                viewModel = viewModel,
                                fileRepository = fileRepository
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color.LightGray
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No results found for \"${searchQuery.value}\"",
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}
