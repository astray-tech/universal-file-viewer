package com.mahmood.documentopenerapp.presentation.navigation


sealed class Screens(val route: String) {
    object HomeScreen : Screens("home_screen")
    object BookMarkScreen : Screens("bookmark_screen")
    object SettingScreen : Screens("setting_screen")
    object ScanSettings : Screens("scan_settings")
    object MainScreen : Screens("main_screen")

}