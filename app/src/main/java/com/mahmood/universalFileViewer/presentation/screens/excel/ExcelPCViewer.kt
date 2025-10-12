package com.mahmood.universalFileViewer.presentation.screens.excel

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


