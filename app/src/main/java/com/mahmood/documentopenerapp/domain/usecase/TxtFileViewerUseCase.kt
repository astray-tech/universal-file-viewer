package com.mahmood.documentopenerapp.domain.usecase

import android.net.Uri
import com.mahmood.documentopenerapp.domain.repository.TxtViewerRepository

class TxtFileViewerUseCase(private val fileRepository: TxtViewerRepository) {

    fun getFileContent(uri: Uri): String {
        return fileRepository.readTextFile(uri)
    }

    fun getFileName(uri: Uri): String {
        return fileRepository.getFileName(uri) ?: "No file selected"
    }
}
