package com.mahmood.universalFileViewer.presentation.screens.search

import android.content.Context
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavHostController
import com.mahmood.universalFileViewer.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.universalFileViewer.domain.model.FileInfo
import com.mahmood.universalFileViewer.presentation.navigation.Screens
import com.mahmood.universalFileViewer.presentation.screens.doc.lib.CustomDocViewerActivity
import com.mahmood.universalFileViewer.presentation.screens.doc.lib.copyFileToCache
import java.io.File

private const val RECENT_SEARCHES_PREF = "recent_searches_preferences"
private const val RECENT_SEARCHES_KEY = "recent_searches"
private const val MAX_RECENT_SEARCHES = 10

fun saveRecentSearch(context: Context, query: String) {
    if (query.isBlank()) return

    val prefs = context.getSharedPreferences(RECENT_SEARCHES_PREF, Context.MODE_PRIVATE)
    val currentSearches = getRecentSearches(context).toMutableList()

    // Remove if it exists (to avoid duplicates) and add to the beginning
    currentSearches.remove(query)
    currentSearches.add(0, query)

    // Limit to MAX_RECENT_SEARCHES
    while (currentSearches.size > MAX_RECENT_SEARCHES) {
        // ✅ Replaced removeLast() with safe alternative
        currentSearches.removeAt(currentSearches.lastIndex)
    }

    // Save back to preferences
    prefs.edit().putString(
        RECENT_SEARCHES_KEY,
        currentSearches.joinToString(",")
    ).apply()
}


fun getRecentSearches(context: Context): List<String> {
    val prefs = context.getSharedPreferences(RECENT_SEARCHES_PREF, Context.MODE_PRIVATE)
    val searchesString = prefs.getString(RECENT_SEARCHES_KEY, "") ?: ""

    return if (searchesString.isBlank()) {
        emptyList()
    } else {
        searchesString.split(",")
    }
}

fun removeRecentSearch(context: Context, query: String) {
    val prefs = context.getSharedPreferences(RECENT_SEARCHES_PREF, Context.MODE_PRIVATE)
    val currentSearches = getRecentSearches(context).toMutableList()

    currentSearches.remove(query)

    prefs.edit().putString(
        RECENT_SEARCHES_KEY,
        currentSearches.joinToString(",")
    ).apply()
}

// 6. Helper function to open files (extracted from DocumentRow.kt for reuse)
fun openFile(fileInfo: FileInfo, encodedUri: String, navController: NavHostController, context: Context) {
    val activity = context as? AppCompatActivity
    val fileRepository = FileRepositoryImpl(context)
    fileRepository.updateLastViewedTime(fileInfo.uri.toString())

    when (fileInfo.mimeType) {
        "application/pdf" -> navController.navigate(
            Screens.PDFViewerScreen.createRoute(
                encodedUri,
                fileInfo.name
            )
        )
        "video/mp4" -> navController.navigate(
            Screens.MediaPlayerScreen.createRoute(
                encodedUri,
                fileInfo.name
            )
        )
        "text/plain" -> navController.navigate(
            Screens.TxtViewerScreen.createRoute(
                encodedUri,
                fileInfo.name
            )
        )
        "application/json" -> navController.navigate(
            Screens.JsonViewerScreen.createRoute(
                encodedUri,
                fileInfo.name
            )
        )
        "image/gif" -> navController.navigate(
            Screens.GifViewerScreen.createRoute(
                encodedUri,
                fileInfo.name
            )
        )
        "image/jpeg", "image/png", "image/webp" -> navController.navigate(
            Screens.ImgViewerScreen.createRoute(
                encodedUri,
                fileInfo.name
            )
        )
        "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> {
            activity?.let {
                val docFilePath = copyFileToCache(context, fileInfo.uri)
                if (docFilePath != null) {
                    val fileUri = Uri.fromFile(File(docFilePath))
                    CustomDocViewerActivity.launchCustomDocViewer(
                        activity = it,
                        docSourceType = 1,
                        path = fileUri.toString()
                    )
                }
            }
        }
        "application/vnd.ms-powerpoint", "application/vnd.openxmlformats-officedocument.presentationml.presentation" -> {
            activity?.let {
                val docFilePath = copyFileToCache(context, fileInfo.uri)
                if (docFilePath != null) {
                    val fileUri = Uri.fromFile(File(docFilePath))
                    CustomDocViewerActivity.launchCustomDocViewer(
                        activity = it,
                        docSourceType = 1,
                        path = fileUri.toString()
                    )
                }
            }
        }
        "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" -> {
            activity?.let {
                val docFilePath = copyFileToCache(context, fileInfo.uri)
                if (docFilePath != null) {
                    val fileUri = Uri.fromFile(File(docFilePath))
                    CustomDocViewerActivity.launchCustomDocViewer(
                        activity = it,
                        docSourceType = 1,
                        path = fileUri.toString()
                    )
                }
            }
        }
    }
}
