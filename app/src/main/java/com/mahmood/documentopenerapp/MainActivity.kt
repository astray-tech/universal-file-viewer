package com.mahmood.documentopenerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.mahmood.documentopenerapp.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.documentopenerapp.domain.usecase.GetFileStatsUseCase
import com.mahmood.documentopenerapp.domain.usecase.GetFilesWithUriUseCase
import com.mahmood.documentopenerapp.domain.usecase.LocaleHelper
import com.mahmood.documentopenerapp.presentation.bottomsheets.FeatureRequestModalBottomSheet
import com.mahmood.documentopenerapp.presentation.navigation.NavGraph
import com.mahmood.documentopenerapp.presentation.screens.HomeScreen
import com.mahmood.documentopenerapp.presentation.screens.documents_screen.DocumentScreen
import com.mahmood.documentopenerapp.presentation.screens.faq.FAQScreen
import com.mahmood.documentopenerapp.presentation.screens.main.MainScreen
import com.mahmood.documentopenerapp.presentation.screens.onboarding.WelcomeScreen
import com.mahmood.documentopenerapp.ui.theme.DocumentOpenerAppTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
            }
        }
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