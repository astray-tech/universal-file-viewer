package com.mahmood.documentopenerapp.presentation.screens.excel

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.SemanticsProperties.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

//@Composable
//fun ExcelPCViewer(uri: Uri) {
//    val viewModel = remember { ExcelViewModel() }
//    val excelData by viewModel.excelData.collectAsState()
//    var selectedSheet by remember { mutableStateOf(0) }
//    var searchText by remember { mutableStateOf("") }
//    var isSearchActive by remember { mutableStateOf(false) } // Controls search visibility
//    val context = LocalContext.current
//
//    LaunchedEffect(uri) {
//        viewModel.processExcelFile(context, uri)
//    }
//
//    if (excelData.isEmpty()) {
//        // Show only the CircularProgressIndicator while loading
//        Box(
//            modifier = Modifier.fillMaxSize(),
//            contentAlignment = Alignment.Center
//        ) {
//            CircularProgressIndicator()
//        }
//    } else {
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(top = 24.dp)
//        ) {
//            if (isSearchActive) {
//                // Search Bar
//                OutlinedTextField(
//                    value = searchText,
//                    onValueChange = { searchText = it },
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .clip(RoundedCornerShape(30.dp))
//                        .padding(8.dp),
//                    placeholder = { Text("Search...") },
//                    trailingIcon = {
//                        IconButton(onClick = { isSearchActive = false }) {
//                            Icon(Icons.Default.Close, contentDescription = "Close Search")
//                        }
//                    }
//                )
//            } else {
//                // Row with text and search icon
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(horizontal = 16.dp, vertical = 18.dp)
//                        .clickable { isSearchActive = true },
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Text(
//                        text = "Search",
//                        modifier = Modifier.weight(1f),
//                        fontSize = 18.sp
//                    )
//                    Icon(
//                        imageVector = Icons.Default.Search,
//                        contentDescription = "Search",
//                        modifier = Modifier.size(24.dp)
//                    )
//                }
//            }
//            Spacer(modifier = Modifier.height(8.dp))
//            Box(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .background(ExcelColors.CellBackground)
//            ) {
//                ExcelGrid(
//                    sheetData = excelData[selectedSheet],
//                    searchQuery = searchText
//                )
//            }
//        }
//    }
//}


