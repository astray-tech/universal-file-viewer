package com.mahmood.universalFileViewer.domain.repository

import android.net.Uri

interface TxtViewerRepository {
    fun readTextFile(uri: Uri): String
    fun getFileName(uri: Uri): String?
}
