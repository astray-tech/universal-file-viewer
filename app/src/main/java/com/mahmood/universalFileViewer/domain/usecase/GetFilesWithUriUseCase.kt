package com.mahmood.universalFileViewer.domain.usecase

import com.mahmood.universalFileViewer.domain.model.FileInfo
import com.mahmood.universalFileViewer.domain.repository.FileRepository

class GetFilesWithUriUseCase(private val repository: FileRepository) {
    suspend operator fun invoke(type: String): List<FileInfo> {
        return repository.getFilesByType(type)
    }
}