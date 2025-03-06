package com.mahmood.documentopenerapp.presentation.viewer_screens.gif_viewer

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import coil.decode.GifDecoder
import coil.request.ImageRequest
import coil.size.Size

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GifImage(
    gifUri: Uri,
    navController : NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val painter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(context)
            .data(gifUri)
            .size(Size.ORIGINAL)
            .decoderFactory(GifDecoder.Factory())
            .build()
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GIF Viewer") },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigateUp()
                    }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) {paddingValues->
        Box(modifier = modifier.fillMaxSize().padding(paddingValues),
            contentAlignment = Alignment.Center
            ) {
            Image(
                painter = painter,
                contentDescription = "Animated GIF",
                modifier = modifier
                    .fillMaxWidth()
                    .height(300.dp)
            )
        }

    }


}