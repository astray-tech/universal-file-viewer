package com.mahmood.universalFileViewer.domain.usecase

import com.mahmood.universalFileViewer.domain.model.FileStats
import com.mahmood.universalFileViewer.domain.repository.FileRepository

class GetFileStatsUseCase(private val repository: FileRepository) {
    suspend operator fun invoke(): FileStats {
        return repository.getFileStats()
    }
}