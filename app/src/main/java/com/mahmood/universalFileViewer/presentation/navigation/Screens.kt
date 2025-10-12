package com.mahmood.universalFileViewer.presentation.navigation

import android.net.Uri


sealed class Screens(val route: String) {
    object HomeScreen : Screens("home_screen")
    object SplashScreen : Screens("splash_screen")
    object BookMarkScreen : Screens("bookmark_screen")
    object FaqScreen : Screens("faq_screen")
    object SettingScreen : Screens("setting_screen")
    object OnboardingScreen : Screens("onboarding_screen")
    object ScanSettings : Screens("scan_settings")
    object MainScreen : Screens("main_screen")
    object ConvertedImages : Screens("converted_images")
    object SearchScreen : Screens("search_screen")
    object BookMarkSearchScreen : Screens("bookmark_search_screen")
    object ScanScreen: Screens("scan_screen")
    object PreviewScreen: Screens("preview_screen")
    object RecycleBinScreen: Screens("recycle_bin_screen")

    object DocumentScreen : Screens("document_screen/{fileType}") {
        fun createRoute(fileType: String) = "document_screen/${Uri.encode(fileType)}"
    }

    object ImagesScreen : Screens("images_screen/{fileType}") {
        fun createRoute(fileType: String) = "images_screen/${Uri.encode(fileType)}"
    }

    object ToolsScreen : Screens("tools_screen/{fileType}") {
        fun createRoute(fileType: String) = "tools_screen/${Uri.encode(fileType)}"
    }

    object PDFViewerScreen : Screens("viewer/{encodedUri}/{fileName}") {
        fun createRoute(encodedUri: String, fileName: String) = "viewer/$encodedUri/$fileName"
    }

    object PDFToImagesScreen : Screens("pdfToImages/{encodedUri}/{fileName}") {
        fun createRoute(encodedUri: String, fileName: String) = "pdfToImages/$encodedUri/$fileName"
    }

    object TxtViewerScreen : Screens("txt_viewer/{encodedUri}/{fileName}") {
        fun createRoute(encodedUri: String, fileName: String) = "txt_viewer/$encodedUri/$fileName"
    }

    object JsonViewerScreen : Screens("json_viewer/{encodedUri}/{fileName}") {
        fun createRoute(encodedUri: String, fileName: String) = "json_viewer/$encodedUri/$fileName"
    }

    object GifViewerScreen : Screens("gif_viewer/{encodedUri}/{fileName}") {
        fun createRoute(encodedUri: String, fileName: String) = "gif_viewer/$encodedUri/$fileName"
    }

    object XlsViewerScreen : Screens("xls_viewer/{encodedUri}/{fileName}") {
        fun createRoute(encodedUri: String, fileName: String) = "xls_viewer/$encodedUri/$fileName"
    }

    object DocViewerScreen : Screens("doc_viewer/{encodedUri}/{fileName}") {
        fun createRoute(encodedUri: String, fileName: String) = "doc_viewer/$encodedUri/$fileName"
    }

    object ImgViewerScreen : Screens("img_viewer/{encodedUri}/{fileName}") {
        fun createRoute(encodedUri: String, fileName: String) = "img_viewer/$encodedUri/$fileName"
    }

    object MediaPlayerScreen : Screens("media_player_screen/{encodedUri}/{fileName}") {
        fun createRoute(encodedUri: String, fileName: String) =
            "media_player_screen/$encodedUri/$fileName"
    }
}