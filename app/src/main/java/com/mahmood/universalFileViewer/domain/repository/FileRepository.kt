package com.mahmood.universalFileViewer.domain.repository

import com.mahmood.universalFileViewer.domain.model.FileInfo
import com.mahmood.universalFileViewer.domain.model.FileStats

interface FileRepository {
    suspend fun getFileStats(): FileStats
    suspend fun getFilesByType(type: String): List<FileInfo>
}