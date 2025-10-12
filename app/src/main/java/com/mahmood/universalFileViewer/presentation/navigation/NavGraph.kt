package com.mahmood.universalFileViewer.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mahmood.universalFileViewer.data.database.AppDatabase
import com.mahmood.universalFileViewer.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.universalFileViewer.data.repositoryImpl.TxtRepositoryImpl
import com.mahmood.universalFileViewer.domain.repository.BookmarkRepository
import com.mahmood.universalFileViewer.domain.repository.RecycleBinRepository
import com.mahmood.universalFileViewer.domain.usecase.GetFileStatsUseCase
import com.mahmood.universalFileViewer.domain.usecase.GetFilesWithUriUseCase
import com.mahmood.universalFileViewer.domain.usecase.TxtFileViewerUseCase
import com.mahmood.universalFileViewer.presentation.navigation.Screens.PDFViewerScreen
import com.mahmood.universalFileViewer.presentation.screens.ImageToPdf.PdfScreen
import com.mahmood.universalFileViewer.presentation.screens.ImageToPdf.ResultScreen
import com.mahmood.universalFileViewer.presentation.screens.documents_screen.DocumentScreen
import com.mahmood.universalFileViewer.presentation.screens.documents_screen.ImagesScreen
import com.mahmood.universalFileViewer.presentation.screens.documents_screen.ToolsScreen
import com.mahmood.universalFileViewer.presentation.screens.faq.FAQScreen
import com.mahmood.universalFileViewer.presentation.screens.main.MainScreen
import com.mahmood.universalFileViewer.presentation.screens.onboarding.WelcomeScreen
import com.mahmood.universalFileViewer.presentation.screens.pdftoimg.ConvertedImagesScreen
import com.mahmood.universalFileViewer.presentation.screens.pdftoimg.PdfToImagesScreen
import com.mahmood.universalFileViewer.presentation.screens.recyclebin.RecycleBinScreen
import com.mahmood.universalFileViewer.presentation.screens.scan_settings.ScanSetting
import com.mahmood.universalFileViewer.presentation.screens.scan_to_pdf.PreviewScreen
import com.mahmood.universalFileViewer.presentation.screens.scan_to_pdf.ScanScreen
import com.mahmood.universalFileViewer.presentation.screens.search.BookMarkSearchScreen
import com.mahmood.universalFileViewer.presentation.screens.search.SearchScreen
import com.mahmood.universalFileViewer.presentation.screens.splash.SplashScreen
import com.mahmood.universalFileViewer.presentation.viewModel.FileViewModel
import com.mahmood.universalFileViewer.presentation.viewModel.ImageToPdfViewModel
import com.mahmood.universalFileViewer.presentation.viewModel.PdfToImagesViewModel
import com.mahmood.universalFileViewer.presentation.viewModel.PdfViewerViewModel
import com.mahmood.universalFileViewer.presentation.viewModel.RecycleBinViewModel
import com.mahmood.universalFileViewer.presentation.viewModel.RecycleBinViewModelFactory
import com.mahmood.universalFileViewer.presentation.viewModel.fileViewModelFactory.FileViewModelFactory
import com.mahmood.universalFileViewer.presentation.viewer_screens.ImageViewerScreen
import com.mahmood.universalFileViewer.presentation.viewer_screens.JsonViewerScreen.PageWidget
import com.mahmood.universalFileViewer.presentation.viewer_screens.PdfViewerScreen
import com.mahmood.universalFileViewer.presentation.viewer_screens.TxtViewerScreen
import com.mahmood.universalFileViewer.presentation.viewer_screens.gif_viewer.GifImage
import com.mahmood.universalFileViewer.presentation.viewer_screens.video_viewer.MediaPlayer

@Composable
fun NavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    getFileStatsUseCase: GetFileStatsUseCase,
    getFilesWithUriUseCase: GetFilesWithUriUseCase,
) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val repository = FileRepositoryImpl(context = context)
    val recycleBinRepository = RecycleBinRepository(
        context = context,
        recycleBinDao = database.recycleBinDao()
    )
    val fileRepository = TxtRepositoryImpl(context = LocalContext.current)
    val txtFileViewerUseCase = remember { TxtFileViewerUseCase(fileRepository) }
    val bookmarkRepo = BookmarkRepository(
        database.bookmarkDao()
    )
    val recycleBinViewModel: RecycleBinViewModel = viewModel(
        factory = RecycleBinViewModelFactory(
            repository = recycleBinRepository
        )
    )
    val pdfViewerViewModel: PdfViewerViewModel = viewModel()
    val pdfToImagesViewModel: PdfToImagesViewModel = viewModel()
    val imageToPdfViewModel: ImageToPdfViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screens.SplashScreen.route,
    ) {
        composable(route = Screens.SearchScreen.route) {
            val viewModel: FileViewModel =
                viewModel(
                    factory = FileViewModelFactory(
                        repository,
                        bookmarkRepository = bookmarkRepo,
                    )
                )
            SearchScreen(
                navController = navController,
                viewModel = viewModel,
                fileRepository = repository
            )
        }
        composable(route = Screens.BookMarkSearchScreen.route) {
            val viewModel: FileViewModel =
                viewModel(
                    factory = FileViewModelFactory(
                        repository,
                        bookmarkRepository = bookmarkRepo,
                    )
                )
            BookMarkSearchScreen(
                navController = navController,
                viewModel = viewModel,
            )
        }

        composable(route = Screens.ScanSettings.route) {
            ScanSetting(
                navController = navController
            )
        }
        composable(route = Screens.RecycleBinScreen.route) {
            RecycleBinScreen(
                navController = navController,
                viewModel = recycleBinViewModel
            )
        }

        composable(route = Screens.SplashScreen.route) {
            SplashScreen(
                navController = navController
            )
        }
        composable(route = Screens.OnboardingScreen.route) {
            WelcomeScreen(
                navController = navController
            )
        }
        composable(route = Screens.MainScreen.route) {
            val viewModel: FileViewModel =
                viewModel(
                    factory = FileViewModelFactory(
                        repository,
                        bookmarkRepository = bookmarkRepo,
                    )
                )
            MainScreen(
                navController = navController,
                viewModel = viewModel,
                context = context
            )
        }
        composable(
            route = Screens.DocumentScreen.route,
            arguments = listOf(navArgument("fileType") { type = NavType.StringType })
        ) { backStackEntry ->
            val fileType = backStackEntry.arguments?.getString("fileType") ?: ""
            val viewModel: FileViewModel =
                viewModel(
                    factory = FileViewModelFactory(
                        repository,
                        bookmarkRepository = bookmarkRepo,
                    )
                )
            DocumentScreen(
                modifier = Modifier,
                viewModel = viewModel,
                fileType = fileType,
                navController = navController
            )
        }
        composable(
            route = Screens.ImagesScreen.route,
            arguments = listOf(navArgument("fileType") { type = NavType.StringType })
        ) { backStackEntry ->
            val fileType = backStackEntry.arguments?.getString("fileType") ?: ""
            val viewModel: FileViewModel =
                viewModel(
                    factory = FileViewModelFactory(
                        repository,
                        bookmarkRepository = bookmarkRepo,
                    )
                )
            ImagesScreen(
                modifier = Modifier,
                viewModel = viewModel,
                fileType = fileType,
                navController = navController,
                imageToPdfViewModel = imageToPdfViewModel
            )
        }
        composable("pdf_screen?imageUri={imageUri}",
            arguments = listOf(
                navArgument("imageUri") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
            ) {backStackEntry ->
            val imageUriString = backStackEntry.arguments?.getString("imageUri")
            PdfScreen(
                navController = navController,
                viewModel = imageToPdfViewModel,
                initialImageUri = imageUriString
            )
        }
        composable(Screens.FaqScreen.route) {
            FAQScreen(
                navController
            )
        }

        composable(
            "result_screen/{fileName}",
            arguments = listOf(navArgument("fileName") { type = NavType.StringType })
        ) { backStackEntry ->
            val fileName = backStackEntry.arguments?.getString("fileName") ?: ""
            ResultScreen(
                navController = navController,
                fileName = fileName,
                viewModel = imageToPdfViewModel
            )
        }
        composable(
            route = Screens.ToolsScreen.route,
            arguments = listOf(navArgument("fileType") { type = NavType.StringType })
        ) { backStackEntry ->
            val fileType = backStackEntry.arguments?.getString("fileType") ?: ""
            val viewModel: FileViewModel =
                viewModel(
                    factory = FileViewModelFactory(
                        repository,
                        bookmarkRepository = bookmarkRepo,
                    )
                )
            ToolsScreen(
                modifier = Modifier,
                viewModel = viewModel,
                fileType = fileType,
                navController = navController
            )
        }

        composable(Screens.ConvertedImages.route) {
            ConvertedImagesScreen(navController, pdfToImagesViewModel)
        }
        composable(
            route = PDFViewerScreen.route,
            arguments = listOf(
                navArgument("encodedUri") { type = NavType.StringType },
                navArgument("fileName") { type = NavType.StringType }
            )) { backStackEntry ->
            val encodedUri = backStackEntry.arguments?.getString("encodedUri") ?: ""
            val fileName = backStackEntry.arguments?.getString("fileName") ?: "PDF Viewer"
            val decodedUri = Uri.decode(encodedUri)
            PdfViewerScreen(
                navController = navController,
                uri = Uri.parse(decodedUri),
                fileName = fileName,
                viewModel = pdfViewerViewModel,
            )
        }
        composable(
            route = Screens.TxtViewerScreen.route,
            arguments = listOf(
                navArgument("encodedUri") { type = NavType.StringType },
                navArgument("fileName") { type = NavType.StringType }

            )) { backStackEntry ->
            val encodedUri = backStackEntry.arguments?.getString("encodedUri") ?: ""
            val fileName = backStackEntry.arguments?.getString("fileName") ?: "TXT Viewer"

            val decodedUri = Uri.decode(encodedUri)
            TxtViewerScreen(
                uri = Uri.parse(decodedUri),
                txtFileViewerUseCase = txtFileViewerUseCase,
                fileName = fileName,
                navController = navController,
            )
        }
        composable(
            route = Screens.MediaPlayerScreen.route,
            arguments = listOf(
                navArgument("encodedUri") { type = NavType.StringType },
                navArgument("fileName") { type = NavType.StringType }

            )) { backStackEntry ->
            val encodedUri = backStackEntry.arguments?.getString("encodedUri") ?: ""
            val fileName = backStackEntry.arguments?.getString("fileName") ?: "TXT Viewer"

            val decodedUri = Uri.decode(encodedUri)
            MediaPlayer(
                uri = Uri.parse(decodedUri),
                fileName = fileName,
                onClose = {
                    navController.navigateUp()
                },
                navController = navController,
            )
        }
        composable(
            route = Screens.JsonViewerScreen.route,
            arguments = listOf(
                navArgument("encodedUri") { type = NavType.StringType },
                navArgument("fileName") { type = NavType.StringType }

            )) { backStackEntry ->
            val encodedUri = backStackEntry.arguments?.getString("encodedUri") ?: ""
            val fileName = backStackEntry.arguments?.getString("fileName") ?: "TXT Viewer"

            val decodedUri = Uri.decode(encodedUri)
            PageWidget(
                context = context,
                jsonUri = Uri.parse(decodedUri),
                navController = navController,
                fileName = fileName,
            )
        }
        composable(
            route = Screens.GifViewerScreen.route,
            arguments = listOf(
                navArgument("encodedUri") { type = NavType.StringType },
                navArgument("fileName") { type = NavType.StringType }

            )) { backStackEntry ->
            val encodedUri = backStackEntry.arguments?.getString("encodedUri") ?: ""
            val fileName = backStackEntry.arguments?.getString("fileName") ?: "TXT Viewer"

            val decodedUri = Uri.decode(encodedUri)
            GifImage(
                gifUri = Uri.parse(decodedUri),
                navController = navController,
                fileName = fileName,
            )
        }
//        composable(
//            route = Screens.XlsViewerScreen.route,
//            arguments = listOf(
//                navArgument("encodedUri") { type = NavType.StringType },
//                navArgument("fileName") { type = NavType.StringType }
//
//            )) { backStackEntry ->
//            val encodedUri = backStackEntry.arguments?.getString("encodedUri") ?: ""
//            val fileName = backStackEntry.arguments?.getString("fileName") ?: "TXT Viewer"
//
//            val decodedUri = Uri.decode(encodedUri)
//            ExcelPCViewer(
//                uri = Uri.parse(decodedUri),
//            )
//        }

        composable(
            route = Screens.ImgViewerScreen.route,
            arguments = listOf(
                navArgument("encodedUri") { type = NavType.StringType },
                navArgument("fileName") { type = NavType.StringType }

            )) { backStackEntry ->
            val encodedUri = backStackEntry.arguments?.getString("encodedUri") ?: ""
            val fileName = backStackEntry.arguments?.getString("fileName") ?: "TXT Viewer"

            val decodedUri = Uri.decode(encodedUri)
            ImageViewerScreen(
                imageUri = Uri.parse(decodedUri),
                navController = navController,
                fileName = fileName,
            )
        }
        composable(
            route = Screens.PDFToImagesScreen.route,
            arguments = listOf(
                navArgument("encodedUri") { type = NavType.StringType },
                navArgument("fileName") { type = NavType.StringType }

            )) { backStackEntry ->
            val encodedUri = backStackEntry.arguments?.getString("encodedUri") ?: ""
            val fileName = backStackEntry.arguments?.getString("fileName") ?: "TXT Viewer"

            val decodedUri = Uri.decode(encodedUri)
            PdfToImagesScreen(
                navController = navController,
                viewModel = pdfToImagesViewModel,
                pdfUri = Uri.parse(decodedUri),
            )
        }

        composable(Screens.ScanScreen.route) { ScanScreen(navController) }
        composable(
            route = "${Screens.PreviewScreen.route}/{imageUri}",
            arguments = listOf(
                navArgument("imageUri") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val imageUriString = backStackEntry.arguments?.getString("imageUri")
            PreviewScreen(navController, imageUriString)
        }

    }

}