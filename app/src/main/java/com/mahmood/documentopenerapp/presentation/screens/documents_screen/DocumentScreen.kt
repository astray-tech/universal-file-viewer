package com.mahmood.documentopenerapp.presentation.screens.documents_screen

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.mahmood.documentopenerapp.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.documentopenerapp.presentation.topbar.CenterAlignedTopBar
import com.mahmood.documentopenerapp.presentation.viewModel.FileViewModel
import com.mahmood.documentopenerapp.presentation.viewModel.ImageToPdfViewModel
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.ads.AdManager

@Composable
fun DocumentScreen(
    modifier: Modifier = Modifier,
    viewModel: FileViewModel,
    fileType: String, // Pass the file type (e.g., "application/pdf")
    navController: NavHostController
) {
    val context = LocalContext.current
    val repoImpl = FileRepositoryImpl(context = context)

    // Collect state
    val files by viewModel.files.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val adManager = remember { AdManager(context) }

    // Preload ads when screen is first loaded
    LaunchedEffect(Unit) {
        adManager.preloadAds()
    }

    // Load files when the screen is first displayed or fileType changes
    LaunchedEffect(fileType) {
        viewModel.loadFilesByType(fileType)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopBar(
                title = stringResource(R.string.documents),
                navController = navController
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
        ) {
            if (isLoading) {
                // Show loading indicator
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = colorResource(R.color.dark_blue)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Loading files...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.dark_blue)
                        )
                    }
                }
            } else if (files.isEmpty()) {
                // Show empty state
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "No files",
                            modifier = Modifier.size(48.dp),
                            tint = colorResource(R.color.dark_blue)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No files found",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorResource(R.color.dark_blue)
                        )
                    }
                }
            } else {
                // Show file list
                LazyColumn {
                    items(files) { file ->
                        DocumentRow(
                            fileInfo = file,
                            navController = navController,
                            viewModel = viewModel,
                            fileRepository = repoImpl,
                            adManager = adManager  ,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BottomSheetActionRow(
    icon: Int,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(2.dp, Color(0xFFE7F3FF), RoundedCornerShape(10.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)

            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = title,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = TextStyle(fontSize = 16.sp),
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
    }
}

@Composable
fun ToolsScreen(
    modifier: Modifier = Modifier,
    viewModel: FileViewModel,
    fileType: String, // Pass the file type (e.g., "application/pdf")
    navController: NavHostController
) {
    LaunchedEffect(fileType) {
        viewModel.loadFilesByType(fileType)
    }

    val files by viewModel.files.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopBar(
                title = "Documents",
                navController = navController
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
        ) {
            if (files.isEmpty()) {
                Text("No files found", modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                LazyColumn {
                    items(files) { file ->
                        PDFRow(
                            fileInfo = file,
                            navController = navController
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImagesScreen(
    modifier: Modifier = Modifier,
    viewModel: FileViewModel,
    imageToPdfViewModel: ImageToPdfViewModel = viewModel(),
    fileType: String, // Pass the file type (e.g., "image/*")
    navController: NavHostController
) {
    LaunchedEffect(fileType) {
        viewModel.loadFilesByType(fileType)
    }
    LaunchedEffect(Unit) {
        imageToPdfViewModel.clearSelections()
    }
    val state = imageToPdfViewModel.state.collectAsState()
    val files by viewModel.files.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState() // Collect loading state
    val context = LocalContext.current
    var showSelectionConfirmDialog by remember { mutableStateOf(false) }

    // Add logging to debug
    LaunchedEffect(files) {
        Log.d("ImagesScreen", "Files loaded: ${files.size}")
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }

                },
                title = {
                    Text("All Images",
                        color = Color.Black
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )

            )
        },
        bottomBar = {
            Row (
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ){

                Box(modifier = Modifier.size(66.dp)){
                    Image(painter = painterResource(R.drawable.ic_import_bg), contentDescription = "",)
                    Text("${state.value.selectedImages.size}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF0554B9)
                    )
                }

                Button(
                    onClick = {
                        showSelectionConfirmDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0554B9)
                    ),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        "Import",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
        containerColor = Color.White,
        modifier = Modifier.navigationBarsPadding()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
        ) {
            // Display loading indicator when isLoading is true
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF0554B9)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Loading Images...",
                            color = Color(0xFF0554B9),
                            fontSize = 16.sp
                        )
                    }
                }
            } else {
                // Show the grid when loading is complete
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3), // 3 columns in the grid
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(files) { file ->
                        Box {
                            ImageItem(
                                fileInfo = file,
                                onClick = {
                                    imageToPdfViewModel.toggleImageSelection(file)
                                },
                                isSelected = state.value.selectedImages.contains(file)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSelectionConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showSelectionConfirmDialog = false },
            title = { Text("Confirm Selection") },
            text = { Text("Convert ${state.value.selectedImages.size} images to PDF?") },
            confirmButton = {
                Button(
                    onClick = {
                        showSelectionConfirmDialog = false
                        // Convert the FileInfo objects to Uri list
                        val uriList = state.value.selectedImages.map { it.uri }
                        // Log the selection
                        Log.d("ImagesScreen", "Selected URIs: ${uriList.size}")
                        // Pass the selected images to ImageToPdfViewModel and wait for completion
                        imageToPdfViewModel.onImagesSelected(uriList, context)
                        navController.navigate("pdf_screen")
                    }
                ) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSelectionConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}



