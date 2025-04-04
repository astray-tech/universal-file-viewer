package com.mahmood.documentopenerapp.domain.usecase

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

// Create a singleton event bus
object FileOperationEvents {
    private val _fileChanges = MutableSharedFlow<String>(replay = 0)
    val fileChanges = _fileChanges.asSharedFlow()

    suspend fun notifyFileChanged(mimeType: String) {
        _fileChanges.emit(mimeType)
    }
}