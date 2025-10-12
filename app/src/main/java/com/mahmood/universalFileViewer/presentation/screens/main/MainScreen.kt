package com.mahmood.universalFileViewer.presentation.screens.main

import android.app.Activity
import android.content.Context
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.mahmood.universalFileViewer.presentation.bottomBar.BottomBar
import com.mahmood.universalFileViewer.presentation.screens.bookmark.BookmarkScreen
import com.mahmood.universalFileViewer.presentation.screens.dialog.ExitDialog
import com.mahmood.universalFileViewer.presentation.screens.home.HomeScreen
import com.mahmood.universalFileViewer.presentation.screens.settings.SettingsScreen
import com.mahmood.universalFileViewer.presentation.viewModel.FileViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: FileViewModel,
    context: Context
) {
    var selectedItemIndex by rememberSaveable {
        mutableStateOf(0)
    }
    var isAdLoading by rememberSaveable { mutableStateOf(true) }
    var isAdVisible by rememberSaveable { mutableStateOf(false) }
    var adRetryCount by rememberSaveable { mutableStateOf(0) }
    // Create a state for the exit dialog
    val showExitDialog = remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        delay(2000)
        if (!isAdVisible) {
            isAdLoading = false
        }
    }

    // Retry mechanism
    LaunchedEffect(adRetryCount) {
        if (adRetryCount > 0) {
            coroutineScope.launch {
                delay(10000) // 10 seconds before retrying
                isAdLoading = true
                adRetryCount = 0
            }
        }
    }

    // Handle system back button press
    val backCallback = remember {
        object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (selectedItemIndex) {
                    0 -> {
                        // On Home screen, show exit dialog
                        showExitDialog.value = true
                    }

                    else -> {
                        // On other screens, navigate back to Home
                        selectedItemIndex = 0
                    }
                }
            }
        }
    }
    // Get the OnBackPressedDispatcher from LocalOnBackPressedDispatcherOwner
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    // Register the callback with the back dispatcher
    DisposableEffect(backDispatcher) {
        backDispatcher?.addCallback(backCallback)
        onDispose {
            backCallback.remove()
        }
    }

    // Show the exit dialog if requested
    ExitDialog(
        showDialog = showExitDialog,
        onConfirmExit = {
            // This will close the app
            (context as? Activity)?.finish()
        }
    )

    Scaffold(
        bottomBar = {

            Column(
                modifier = Modifier.navigationBarsPadding()
            ) {
                BottomBar(
                    selectedItemIndex = selectedItemIndex,
                    onItemSelected = { selectedItemIndex = it },
                )
                if (isAdLoading) {
                    AdPlaceholderShimmer()
                } else {
                    // Show actual ad when loading is complete
                    LoadBannerAds(
                        onAdLoaded = {
                            isAdLoading = false
                            isAdVisible = true
                        },
                        onAdFailedToLoad = {
                            isAdLoading = false
                            isAdVisible = false
                        }
                    )
                }
            }


        }
    ) { paddingValues ->
        when (selectedItemIndex) {
            0 -> HomeScreen(
                Modifier
                    .padding(paddingValues),
                viewModel = viewModel,
                navController = navController,
                isAdVisible = isAdVisible
            )

            1 -> BookmarkScreen(
                Modifier.padding(paddingValues),
                navController = navController,
                viewModel = viewModel,
                isAdVisible = isAdVisible
            )

            2 -> SettingsScreen(
                Modifier.padding(paddingValues),
                navController = navController,
                isAdVisible = isAdVisible
            )
        }
    }
}


@Composable
fun LoadBannerAds(
    modifier: Modifier = Modifier,
    onAdLoaded: () -> Unit = {},
    onAdFailedToLoad: () -> Unit = {}
) {

    Row(modifier = Modifier
        .fillMaxWidth()
        .background(Color.White)) {


        AndroidView(
            factory = {
                AdView(it).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = "ca-app-pub-9584229054406507/5601284189"
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            super.onAdLoaded()
                            onAdLoaded()
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            super.onAdFailedToLoad(error)
                            onAdFailedToLoad()
                        }
                    }
                    loadAd(AdRequest.Builder().build())

                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }

}

@Composable
fun AdPlaceholderShimmer() {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.2f),
        Color.LightGray.copy(alpha = 0.6f)
    )

    val transition = rememberInfiniteTransition(label = "Ad Shimmer")
    val translateAnimation = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Translate Animation"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()

            .height(50.dp)
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = shimmerColors,
                        start = Offset(-100f, 0f),
                        end = Offset(translateAnimation.value, 0f)
                    )
                )
        )

        // Optional: Add a text or icon to indicate ad placeholder
        Text(
            text = "Advertisement",
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(0.5f),
            color = Color.Gray
        )
    }
}

