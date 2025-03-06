package com.mahmood.documentopenerapp.presentation.viewModel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mahmood.documentopenerapp.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.documentopenerapp.domain.model.FileInfo
import com.mahmood.documentopenerapp.domain.model.FileStats
import com.mahmood.documentopenerapp.domain.repository.BookmarkRepository
import com.mahmood.documentopenerapp.domain.usecase.GetFileStatsUseCase
import com.mahmood.documentopenerapp.domain.usecase.GetFilesWithUriUseCase
import com.mahmood.documentopenerapp.domain.usecase.toFileInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FileViewModel(
    private val fileRepository: FileRepositoryImpl,
    private val bookmarkRepository: BookmarkRepository
) : ViewModel()
{
    private val _fileStats = MutableStateFlow(FileStats())
    val fileStats: StateFlow<FileStats> = _fileStats

    private val _files = MutableStateFlow<List<FileInfo>>(emptyList())
    val files: StateFlow<List<FileInfo>> = _files

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _bookmarkedFiles = MutableStateFlow<List<FileInfo>>(emptyList())
    val bookmarkedFiles: StateFlow<List<FileInfo>> = _bookmarkedFiles

    private val _currentBookmarkType = MutableStateFlow("*/*")
    val currentBookmarkType: StateFlow<String> = _currentBookmarkType

    // For search functionality
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // For showing latest files
    private val _sortByLatest = MutableStateFlow(false)
    val sortByLatest: StateFlow<Boolean> = _sortByLatest

    init {
        viewModelScope.launch {
            bookmarkRepository.allBookmarks.collect { bookmarks ->
                _bookmarkedFiles.value = bookmarks.map { it.toFileInfo() }
            }
        }
    }

    fun loadFileStats() {
        viewModelScope.launch {
            val stats = fileRepository.getFileStats()
            _fileStats.value = stats
            Log.d("FileViewModel", "File stats loaded - Images: ${stats.imageCount}, GIFs: ${stats.gifCount}")
        }
    }

    fun loadFilesByType(type: String) {
        // Don't reload if we already have files
        if (_files.value.isNotEmpty() && type == "*/*") {
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoading.value = true
                Log.d("FileViewModel", "Loading files of type $type")

                val result = fileRepository.getFilesByType(type)

                withContext(Dispatchers.Main) {
                    _files.value = result
                    _isLoading.value = false

                    // Debug logs to help identify the issue
                    Log.d("FileViewModel", "Loaded ${result.size} files of type $type")

                    if (type == "image/*" && result.isEmpty()) {
                        Log.w("FileViewModel", "No image files found despite image count being ${_fileStats.value.imageCount}")
                    }

                    if (type == "image/*" || type == "*/*") {
                        // Log the types of images we found
                        val imageTypes = result
                            .filter { it.mimeType.startsWith("image/") }
                            .groupBy { it.mimeType }
                            .mapValues { it.value.size }

                        Log.d("FileViewModel", "Image breakdown: $imageTypes")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Log.e("FileViewModel", "Error loading files: ${e.message}", e)
                    _files.value = emptyList()
                    _isLoading.value = false
                }
            }
        }
    }

    fun refreshFiles(fileType: String) {
        _files.value = emptyList() // Clear existing files
        loadFilesByType(fileType)
    }

    // Bookmark specific functions
    fun loadBookmarksByType(type: String) {
        _currentBookmarkType.value = type
        viewModelScope.launch {
            if (type == "*/*") {
                bookmarkRepository.allBookmarks.collect { bookmarks ->
                    _bookmarkedFiles.value = bookmarks.map { it.toFileInfo() }
                }
            } else {
                val mimeTypes = type.split(",") // Split multiple MIME types
                bookmarkRepository.allBookmarks.collect { bookmarks ->
                    _bookmarkedFiles.value = bookmarks
                        .filter { bookmark ->
                            mimeTypes.any { mimeType ->
                                bookmark.mimeType.matches(mimeType.toRegex())
                            }
                        }
                        .map { it.toFileInfo() }
                }
            }
        }
    }

    // Search functionality
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Toggle sort by latest
    fun toggleSortByLatest() {
        _sortByLatest.value = !_sortByLatest.value
    }

    // Get filtered bookmarks based on search query
    fun getFilteredBookmarks(): Flow<List<FileInfo>> {
        return _searchQuery.combine(_bookmarkedFiles) { query, bookmarks ->
            if (query.isEmpty()) {
                bookmarks
            } else {
                bookmarks.filter { it.name.contains(query, ignoreCase = true) }
            }
        }
    }

    // Get sorted bookmarks based on latest toggle
    fun getSortedBookmarks(): Flow<List<FileInfo>> {
        return getFilteredBookmarks().combine(_sortByLatest) { bookmarks, sortByLatest ->
            if (sortByLatest) {
                bookmarks.sortedByDescending { it.lastModified }
            } else {
                bookmarks
            }
        }
    }

    fun isBookmarked(fileInfo: FileInfo): Flow<Boolean> {
        return bookmarkRepository.isBookmarked(fileInfo.uri.toString())
    }

    fun toggleBookmark(fileInfo: FileInfo, isCurrentlyBookmarked: Boolean) {
        viewModelScope.launch {
            if (isCurrentlyBookmarked) {
                bookmarkRepository.removeBookmark(fileInfo)
            } else {
                bookmarkRepository.addBookmark(fileInfo)
            }
        }
    }

    // Share selected files
    fun shareFiles(uris: List<Uri>, context: Context) {
        if (uris.isNotEmpty()) {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND_MULTIPLE
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
                type = "*/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share files"))
        }
    }
}

// ViewModelFactory to provide dependencies
