package com.mahmood.documentopenerapp.domain.repository

import android.net.Uri

interface TxtViewerRepository {
    fun readTextFile(uri: Uri): String
    fun getFileName(uri: Uri): String?
}
