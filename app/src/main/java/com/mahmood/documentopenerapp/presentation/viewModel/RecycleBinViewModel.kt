package com.mahmood.documentopenerapp.presentation.viewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope

import com.mahmood.documentopenerapp.domain.model.RecycleBinItem
import com.mahmood.documentopenerapp.domain.repository.RecycleBinRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlin.Result.Companion.success

class RecycleBinViewModel(private val repository: RecycleBinRepository) : ViewModel() {

    private val _recycleBinItems = MutableStateFlow<List<RecycleBinItem>>(emptyList())
    val recycleBinItems: StateFlow<List<RecycleBinItem>> = _recycleBinItems

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _selectedItems = MutableStateFlow<Set<String>>(emptySet())
    val selectedItems: StateFlow<Set<String>> = _selectedItems

    // For search functionality
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // Currently viewed file type
    private val _currentFileType = MutableStateFlow("*/*")
    val currentFileType: StateFlow<String> = _currentFileType

    init {
        loadAllItems()
    }

    fun loadAllItems() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.allItems.collect { items ->
                _recycleBinItems.value = items
                _isLoading.value = false
            }
        }
    }

    fun loadItemsByType(type: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _currentFileType.value = type
            repository.getItemsByType(type).collect { items ->
                _recycleBinItems.value = items
                _isLoading.value = false
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleItemSelection(itemId: String) {
        val currentSelection = _selectedItems.value.toMutableSet()
        if (currentSelection.contains(itemId)) {
            currentSelection.remove(itemId)
        } else {
            currentSelection.add(itemId)
        }
        _selectedItems.value = currentSelection
    }

    fun clearSelection() {
        _selectedItems.value = emptySet()
    }

    fun selectAll() {
        _selectedItems.value = _recycleBinItems.value.map { it.id }.toSet()
    }

    fun restoreSelectedItems() {
        viewModelScope.launch(Dispatchers.IO) {
            val itemsToRestore = _recycleBinItems.value.filter {
                _selectedItems.value.contains(it.id)
            }

            for (item in itemsToRestore) {
                repository.restoreFile(item)
            }

            // Clear selection after restoration
            clearSelection()

            // Force a refresh from the repository
            _isLoading.value = true
            delay(300) // Give a small delay for the repository operations to complete
            loadAllItems() // Reload all items fresh from the repository
        }
    }

    fun permanentlyDeleteSelectedItems() {
        viewModelScope.launch(Dispatchers.IO) {
            val itemsToDelete = _recycleBinItems.value.filter {
                _selectedItems.value.contains(it.id)
            }

            for (item in itemsToDelete) {
                repository.permanentlyDeleteFile(item)
            }

            // Clear selection after deletion
            clearSelection()

            // Force a refresh from the repository
            _isLoading.value = true
            delay(300) // Give a small delay for the repository operations to complete
            loadAllItems() // Reload all items fresh from the repository
        }
    }

    fun formatTimeAgo(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        return when {
            diff < 60 * 1000 -> "Just now"
            diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} minutes ago"
            diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} hours ago"
            else -> "${diff / (24 * 60 * 60 * 1000)} days ago"
        }
    }
}

class RecycleBinViewModelFactory(private val repository: RecycleBinRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RecycleBinViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RecycleBinViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}