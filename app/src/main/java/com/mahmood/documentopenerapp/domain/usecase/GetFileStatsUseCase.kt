package com.mahmood.documentopenerapp.domain.usecase

import com.mahmood.documentopenerapp.domain.model.FileStats
import com.mahmood.documentopenerapp.domain.repository.FileRepository

class GetFileStatsUseCase(private val repository: FileRepository) {
    suspend operator fun invoke(): FileStats {
        return repository.getFileStats()
    }
}