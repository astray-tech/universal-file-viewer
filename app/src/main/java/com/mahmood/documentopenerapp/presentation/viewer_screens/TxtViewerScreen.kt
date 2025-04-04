package com.mahmood.documentopenerapp.presentation.viewer_screens

import android.net.Uri
import androidx.compose.foundation.layout.*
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
import com.mahmood.documentopenerapp.domain.usecase.TxtFileViewerUseCase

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
//    val fileName = uri?.let { txtFileViewerUseCase.getFileName(it) } ?: "No file selected"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        fileName, fontSize = 24.sp,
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
                            contentDescription = "Back", tint = Color.Black
                        )
                    }
                },
            )
        },
        containerColor = Color(0xFFFAFAFA)
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(30.dp))
            if (fileContent.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(500.dp),
                    color = Color.White,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = fileContent,
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxSize(),
                        color = Color.Black,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Text(
                    text = "No content to display",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }


}
