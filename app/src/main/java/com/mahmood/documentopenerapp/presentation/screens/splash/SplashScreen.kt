package com.mahmood.documentopenerapp.presentation.screens.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mahmood.documentopenerapp.objects.OnboardingDataStore
import com.mahmood.documentopenerapp.presentation.navigation.Screens
import kotlinx.coroutines.delay
import com.mahmood.documentopenerapp.R

@Composable
fun SplashScreen(modifier: Modifier = Modifier,navController: NavHostController) {
    val context = LocalContext.current
    val onboardingStatus = OnboardingDataStore.getOnboardingStatus(context).collectAsState(initial = false).value
    val startDestination = if (onboardingStatus) Screens.MainScreen.route else Screens.SplashScreen.route
    LaunchedEffect(key1 = onboardingStatus) {
        delay(2000) // Splash screen display duration

        // Navigate based on the onboarding status
        if (onboardingStatus) {
            navController.navigate(Screens.MainScreen.route) {
                // Clear the navigation stack to prevent navigating back to splash or onboarding
                popUpTo(Screens.SplashScreen.route) { inclusive = true }
            }
        } else {
            navController.navigate(Screens.OnboardingScreen.route) {
                // Clear the navigation stack to prevent navigating back to splash once onboarding is completed
                popUpTo(Screens.SplashScreen.route) { inclusive = true }
            }
        }
    }


    Column(
        modifier = Modifier.fillMaxSize().background(color = Color(0xFFFFFFFF)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(painter = painterResource(id = R.drawable.app_icon), contentDescription = null,
            modifier = Modifier.size(120.dp)
            )
    }
}