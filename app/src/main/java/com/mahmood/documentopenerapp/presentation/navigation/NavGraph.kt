package com.mahmood.documentopenerapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.mahmood.documentopenerapp.presentation.screens.main.MainScreen
import com.mahmood.documentopenerapp.presentation.screens.scan_settings.ScanSetting

@Composable
fun NavGraph(modifier: Modifier = Modifier, navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = Screens.MainScreen.route,
    ) {
        composable(route = Screens.ScanSettings.route) {
            ScanSetting()
        }
        composable(route = Screens.MainScreen.route) {
            MainScreen(
                navController = navController
            )
        }

    }

}