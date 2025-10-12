package com.mahmood.universalFileViewer.presentation.screens.recyclebin


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mahmood.universalFileViewer.domain.model.RecycleBinItem
import com.mahmood.universalFileViewer.presentation.viewModel.RecycleBinViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.mahmood.universalFileViewer.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecycleBinScreen(
    navController: NavHostController,
    viewModel: RecycleBinViewModel
) {
    val recycleBinItems by viewModel.recycleBinItems.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedItems by viewModel.selectedItems.collectAsState()
    val scope = rememberCoroutineScope()

    // Confirmation dialog
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    // Load all file types when the screen is first displayed
    LaunchedEffect(key1 = Unit) {
        viewModel.loadAllItems() // Make sure this method exists in your ViewModel
    }
    DisposableEffect(key1 = Unit) {
        onDispose {
            viewModel.clearSelection()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Recycle Bin",
                        style = TextStyle(
                            fontSize = 24.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                },
                actions = {
                    if (selectedItems.isNotEmpty()){
                        IconButton(
                            onClick = {
                                if (selectedItems.size == recycleBinItems.size) {
                                    viewModel.clearSelection()
                                } else {
                                    viewModel.selectAll()
                                }
                            }
                        ) {
                            Image(
                                painter = painterResource(
                                    if (selectedItems.size == recycleBinItems.size && recycleBinItems.isNotEmpty()) {
                                        R.drawable.ic_selected
                                    } else {
                                        R.drawable.ic_not_selected
                                    }
                                ),
                                contentDescription = "",
                            )
                        }
                    }

                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            if (selectedItems.isNotEmpty()) {
                BottomAppBar(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Track pressed state for Restore button
                        var restorePressed by remember { mutableStateOf(false) }

                        Button(
                            onClick = {
                                restorePressed = true
                                viewModel.restoreSelectedItems()
                                // Reset state after a delay (optional)
                                kotlinx.coroutines.MainScope().launch {
                                    delay(200)
                                    restorePressed = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (restorePressed) Color(0xFF0554B9) else Color(0xFFE1EFFE)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_restore_recycle),
                                contentDescription = "Restore",
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Restore",
                                color = Color(0xFF161E2E),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(vertical = 8.dp)

                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Track pressed state for Delete button
                        var deletePressed by remember { mutableStateOf(false) }

                        Button(
                            onClick = {
                                deletePressed = true
                                showDeleteConfirmation = true
                                // Reset state after a delay (optional)
                                kotlinx.coroutines.MainScope().launch {
                                    delay(200)
                                    deletePressed = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (deletePressed) Color.Red else Color(0xFFE1EFFE)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_delete_permanently),
                                contentDescription = "Delete",
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Delete",
                                color = Color(0xFF161E2E),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFF0554B9)
                )
            } else if (recycleBinItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_empty_recyclebin),
                        contentDescription = "Empty Recycle Bin",
                        modifier = Modifier
                            .width(239.dp)
                            .height(278.dp)
                            .padding(bottom = 16.dp),
                    )
                    Text(
                        text = "The Recycle bin is empty",
                        style = TextStyle(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFF374151)
                    )
                    Text(
                        text = "Files deleted within 30 days can be\n restored from the recycle bin",
                        style = TextStyle(
                            fontSize = 18.sp,
                        ),
                        color = Color(0xFF161E2E),
                        modifier = Modifier
                            .fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Items counter and selection

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE1EFFE))
                    ) {

                        Text(
                            "Files in the recycle bin will be permanently deleted after 30 days",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6B7280),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )

                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(recycleBinItems) { item ->
                            RecycleBinItemRow(
                                item = item,
                                isSelected = selectedItems.contains(item.id),
                                onItemClick = { viewModel.toggleItemSelection(item.id) },
                                onRestore = {
                                    scope.launch {
                                        viewModel.toggleItemSelection(item.id)
                                        viewModel.restoreSelectedItems()
                                    }
                                },
                                onDelete = {
                                    scope.launch {
                                        viewModel.toggleItemSelection(item.id)
                                        showDeleteConfirmation = true
                                    }
                                },
                                formatTimeAgo = { viewModel.formatTimeAgo(it) }
                            )
                        }

                        // Add extra space at the bottom when showing the selection toolbar
                        if (selectedItems.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(80.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation dialog for permanent deletion
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = {
                Text(
                    "Are you sure you want to delete ?",
                    style = TextStyle(
                        fontSize = 23.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF161E2E)
                    )
                )
            },
            text = {
                Text(
                    "Once deleted, the file cannot be restored.",
                    fontSize = 18.sp,
                    color = Color(0xFF6B7280)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.permanentlyDeleteSelectedItems()
                        showDeleteConfirmation = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0554B9),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "Delete", modifier = Modifier.padding(horizontal = 6.dp),
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            },
            dismissButton = {
                Button(
                    onClick = { showDeleteConfirmation = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0554B9)
                    ),
                    border = BorderStroke(1.dp, Color(0xFF0554B9)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "Cancel",
                        modifier = Modifier.padding(horizontal = 6.dp),
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            },
            containerColor = Color.White,
            modifier = Modifier.width(396.dp)
        )
    }

}

@Composable
fun RecycleBinItemRow(
    item: RecycleBinItem,
    isSelected: Boolean,
    onItemClick: () -> Unit,
    onRestore: () -> Unit,
    onDelete: () -> Unit,
    formatTimeAgo: (Long) -> String
) {
    val fileIcon = when (item.mimeType) {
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(fileIcon),
            contentDescription = "File Icon",
            modifier = Modifier
                .width(48.dp)
                .height(59.dp)

        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = item.name,
                style = TextStyle(
                    fontSize = 18.sp,
                ),
                modifier = Modifier.width(200.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = Color(0xFF161E2E)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row {
                Text(
                    text = formatTimeAgo(item.deletedAt),
                    style = TextStyle(fontSize = 12.sp),
                    color = Color(0xFF374151)
                )


            }
        }

        Row {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onItemClick() },
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFF0554B9),
                    uncheckedColor = Color(0xFF161E2E)
                )
            )

        }
    }
}