package com.mahmood.documentopenerapp.presentation.viewModel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahmood.documentopenerapp.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.documentopenerapp.domain.model.FileInfo
import com.mahmood.documentopenerapp.domain.model.FileStats
import com.mahmood.documentopenerapp.domain.repository.BookmarkRepository
import com.mahmood.documentopenerapp.domain.usecase.toFileInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FileViewModel(
    private val fileRepository: FileRepositoryImpl,
    private val bookmarkRepository: BookmarkRepository,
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

    // Cache to avoid redundant loads
    private val fileCache = mutableMapOf<String, List<FileInfo>>()

    init {
        viewModelScope.launch {


            bookmarkRepository.allBookmarks.collect { bookmarks ->
                _bookmarkedFiles.value = bookmarks.map { it.toFileInfo() }
            }
        }
    }

    fun loadFileStats() {
        viewModelScope.launch(Dispatchers.IO) {
            val stats = fileRepository.getFileStats()
            withContext(Dispatchers.Main) {
                _fileStats.value = stats
                Log.d("FileViewModel", "File stats loaded - Images: ${stats.imageCount}, GIFs: ${stats.gifCount}")
            }
        }
    }
    fun removeFileFromCurrentList(fileInfo: FileInfo) {
        _files.value = _files.value.filter { it.uri != fileInfo.uri }
    }
    // Add this to FileViewModel
    fun forceRefresh(fileType: String) {
        // Clear the cache for this type
        fileCache.remove(fileType)

        // Reload files of this type
        viewModelScope.launch {
            loadFilesByType(fileType)
        }

        // Also refresh file stats
        loadFileStats()
    }
    fun loadFilesByType(type: String) {
        // Check if we already have this type in cache
        fileCache[type]?.let { cachedFiles ->
            if (cachedFiles.isNotEmpty()) {
                _files.value = cachedFiles
                return
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    _isLoading.value = true
                }

                Log.d("FileViewModel", "Loading files of type $type")
                val result = fileRepository.getFilesByType(type)

                // Cache the results
                fileCache[type] = result

                withContext(Dispatchers.Main) {
                    _files.value = result
                    _isLoading.value = false

                    Log.d("FileViewModel", "Loaded ${result.size} files of type $type")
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

    // Clear cache when ViewModel is cleared
    override fun onCleared() {
        super.onCleared()
        fileCache.clear()
    }



}
// ViewModelFactory to provide dependencies
