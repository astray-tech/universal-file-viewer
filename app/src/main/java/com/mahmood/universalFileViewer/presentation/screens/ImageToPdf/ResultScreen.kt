package com.mahmood.universalFileViewer.presentation.screens.ImageToPdf

import android.os.Environment
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.mahmood.universalFileViewer.presentation.viewModel.ImageToPdfViewModel
import java.io.File
import com.mahmood.universalFileViewer.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    navController: NavController,
    fileName: String,
    viewModel: ImageToPdfViewModel = viewModel()
) {
    val context = LocalContext.current

    // Check if the PDF file exists
    val pdfFile =
        File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "$fileName.pdf")
    val pdfExists = remember { pdfFile.exists() }

    // Launch effect to log file info
    LaunchedEffect(fileName) {
        Log.d("ResultScreen", "PDF file exists: $pdfExists at ${pdfFile.absolutePath}")
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("PDF Created") },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigate("main_screen") {
                            popUpTo("main_screen") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFFFFFFFF),
                )
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFE7F3FF))
        ) {

            Image(
                painter = painterResource(
                    R.drawable.ic_success,
                ),
                contentDescription = null,

                )
            Text(
                text = "Converted Successfully",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {


            if (pdfExists) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color.Green,
                    modifier = Modifier.size(100.dp)
                )

                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "$fileName.pdf",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
//                    Button(
//                        onClick = {
//                            val pdfFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "$fileName.pdf")
//                            val uri = FileProvider.getUriForFile(
//                                context,
//                                "${context.packageName}.fileprovider",
//                                pdfFile
//                            )
//
//                            // Navigate to PDFViewerScreen and pass the URI as a string
//                            navController.navigate(Screens.PDFViewerScreen.createRoute(
//                                uri.toString(),
//                                fileName
//                            ))
//                        }
//                    ) {
//                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
//                        Spacer(modifier = Modifier.width(8.dp))
//                        Text("Open PDF")
//                    }


                    Button(
                        onClick = {
                            viewModel.sharePdf(context, fileName)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0554B9)
                        ),
                        shape = RoundedCornerShape(16.dp),

                        modifier = Modifier
                            .width(248.dp)
                            .height(46.dp)
                    ) {
                        Text(
                            "Share",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFFFFF),
                        )
                    }

                }
            } else {
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(100.dp)
                )

                Text(
                    text = "PDF Creation Failed",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(vertical = 24.dp)
                )

                Text(
                    text = "Could not find the PDF file.",
                    modifier = Modifier.padding(bottom = 32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    navController.navigate("main_screen") {
                        popUpTo("main_screen") { inclusive = true }
                    }
                },
                border = BorderStroke(2.dp, Color(0xFF0554B9)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFFFFF)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .width(248.dp)
                    .height(46.dp)
            ) {
                Text(
                    "Back to Home",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0554B9),
                )
            }
        }
    }
}
