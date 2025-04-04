package com.mahmood.documentopenerapp.presentation.viewModel.fileViewModelFactory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mahmood.documentopenerapp.data.repositoryImpl.FileRepositoryImpl
import com.mahmood.documentopenerapp.domain.repository.BookmarkRepository
import com.mahmood.documentopenerapp.domain.usecase.GetFileStatsUseCase
import com.mahmood.documentopenerapp.domain.usecase.GetFilesWithUriUseCase
import com.mahmood.documentopenerapp.presentation.viewModel.FileViewModel

class FileViewModelFactory(
    private val fileRepository: FileRepositoryImpl,
    private val bookmarkRepository: BookmarkRepository,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FileViewModel(
                fileRepository, bookmarkRepository,
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}