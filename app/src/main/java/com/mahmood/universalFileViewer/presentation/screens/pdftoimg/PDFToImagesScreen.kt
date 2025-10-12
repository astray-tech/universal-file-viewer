package com.mahmood.universalFileViewer.presentation.screens.pdftoimg

import android.app.Activity
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.android.gms.ads.rewarded.RewardedAd
import com.mahmood.universalFileViewer.domain.model.PdfPage
import com.mahmood.universalFileViewer.presentation.navigation.Screens
import com.mahmood.universalFileViewer.presentation.screens.ImageToPdf.loadRewardedAd
import com.mahmood.universalFileViewer.presentation.screens.ImageToPdf.prepareAndShowRewardedAd
import com.mahmood.universalFileViewer.presentation.viewModel.PdfToImagesViewModel
import com.mahmood.universalFileViewer.R


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfToImagesScreen(
    navController: NavController,
    viewModel: PdfToImagesViewModel,
    pdfUri: Uri?
) {
    val context = LocalContext.current
    val selectedCount = viewModel.getSelectedPages().size
    var showFormatDialog by remember { mutableStateOf(false) }
    var rewardedAd by remember { mutableStateOf<RewardedAd?>(null) }
    var showAdLoadingScreen by remember { mutableStateOf(false) }
    var selectedFormat by remember { mutableStateOf<ImageFormat?>(null) }

    LaunchedEffect(pdfUri) {
        pdfUri?.let { viewModel.loadPdfPages(context, uri = pdfUri) }
    }
    LaunchedEffect(Unit) {
        loadRewardedAd(context) { ad ->
            rewardedAd = ad
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select PDF Pages") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back), contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            BottomAppBar {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$selectedCount pages selected",
                        fontSize = 16.sp
                    )

                    Button(
                        onClick = { showFormatDialog = true },
                        enabled = selectedCount > 0
                    ) {
                        Text("Convert to Image")
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (viewModel.pdfPages.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(viewModel.pdfPages) { page ->
                        PdfPageItem(
                            page = page,
                            onLongClick = {
                                viewModel.togglePageSelection(page.pageNumber)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showFormatDialog) {
        FormatSelectionDialog(
            onDismiss = { showFormatDialog = false },
            onFormatSelected = { format ->
                showFormatDialog = false
                showAdLoadingScreen = true
                selectedFormat = format

                // Prepare and show ad
                prepareAndShowRewardedAd(
                    context,
                    rewardedAd,
                    onAdReady = { ad ->
                        showAdLoadingScreen = false
                        ad.show(context as Activity) { rewardItem ->
                            // Proceed with conversion after ad
                            selectedFormat?.let { format ->
                                viewModel.convertToImages(context, format)
                                navController.navigate(Screens.ConvertedImages.route)
                            }
                        }
                    },
                    onAdFailed = {
                        showAdLoadingScreen = false
                        // Proceed with conversion directly if ad fails
                        selectedFormat?.let { format ->
                            viewModel.convertToImages(context, format)
                            navController.navigate(Screens.ConvertedImages.route)
                        }
                    }
                )
            }
        )
    }
    if (showAdLoadingScreen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Preparing Ad...",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PdfPageItem(page: PdfPage, onLongClick: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(0.7f)
            .clip(RoundedCornerShape(8.dp))
            .border(
                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(8.dp)
            )
            .combinedClickable(
                onClick = onLongClick,
                onLongClick = {}
            )
    ) {

        Image(
            bitmap = page.bitmap.asImageBitmap(),
            contentDescription = "PDF Page ${page.pageNumber}",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        if (page.isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(24.dp)
                    .background(Color.Blue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White
                )
            }
        }
        AnimatedVisibility(
            visible = page.isSelected,
            enter = fadeIn(animationSpec = tween(150)),
            exit = fadeOut(animationSpec = tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x400066FF))
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xFFFFFFFF))
                .padding(4.dp)
        ) {
            Text(
                text = "Page ${page.pageNumber}",
                color = Color.Black,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}