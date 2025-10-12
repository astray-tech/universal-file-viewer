package com.mahmood.universalFileViewer

import android.app.Activity
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import coil.Coil
import coil.ImageLoader
import coil.decode.VideoFrameDecoder
import com.google.android.gms.ads.MobileAds
import com.mahmood.universalFileViewer.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.universalFileViewer.domain.usecase.GetFileStatsUseCase
import com.mahmood.universalFileViewer.domain.usecase.GetFilesWithUriUseCase
import com.mahmood.universalFileViewer.domain.usecase.LocaleHelper
import com.mahmood.universalFileViewer.presentation.navigation.NavGraph
import com.mahmood.universalFileViewer.ui.theme.DocumentOpenerAppTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)


        val backgroundScope = CoroutineScope(Dispatchers.IO)
        backgroundScope.launch {
            // Initialize the Google Mobile Ads SDK on a background thread.
            MobileAds.initialize(this@MainActivity) {
                Log.d("AdMob", "Initialization Complete")
            }
        }
        val languageCode = LocaleHelper.getLanguageCode(this)
        LocaleHelper.setLocale(this, languageCode)
        val repository = FileRepositoryImpl(this)
        val getFileStatsUseCase = GetFileStatsUseCase(repository)
        val getFilesWithUriUseCase = GetFilesWithUriUseCase(repository)

        enableEdgeToEdge()
        setContent {

            DocumentOpenerAppTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavGraph(
                        modifier = Modifier.padding(innerPadding),
                        navController = navController,
                        getFileStatsUseCase = getFileStatsUseCase,
                        getFilesWithUriUseCase = getFilesWithUriUseCase
                    )
//                    FAQScreen()
//                    HomeScreen(
//                        modifier = Modifier.padding(innerPadding),
//                    )
                }
                SetSystemBarsColor()
            }
        }
    }

}

@Composable
fun SetSystemBarsColor() {
    val view = LocalView.current
    val activity = view.context as Activity

    DisposableEffect(view) {
        val window = activity.window
        window.navigationBarColor = Color.White.toArgb()
        WindowCompat.getInsetsController(window, view)?.isAppearanceLightNavigationBars = true
        onDispose { }
    }
}



@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    DocumentOpenerAppTheme {
        Greeting("Android")
    }
}