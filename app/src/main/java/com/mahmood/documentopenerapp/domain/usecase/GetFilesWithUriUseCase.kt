package com.mahmood.documentopenerapp.domain.usecase

import com.mahmood.documentopenerapp.domain.model.FileInfo
import com.mahmood.documentopenerapp.domain.repository.FileRepository

class GetFilesWithUriUseCase(private val repository: FileRepository) {
    suspend operator fun invoke(type: String): List<FileInfo> {
        return repository.getFilesByType(type)
    }
}