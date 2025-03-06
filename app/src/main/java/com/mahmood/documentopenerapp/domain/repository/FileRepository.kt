package com.mahmood.documentopenerapp.domain.repository

import com.mahmood.documentopenerapp.domain.model.FileInfo
import com.mahmood.documentopenerapp.domain.model.FileStats

interface FileRepository {
    suspend fun getFileStats(): FileStats
    suspend fun getFilesByType(type: String): List<FileInfo>
}