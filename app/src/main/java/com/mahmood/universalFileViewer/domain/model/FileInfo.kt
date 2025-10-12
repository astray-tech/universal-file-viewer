package com.mahmood.universalFileViewer.domain.model

import android.net.Uri

data class FileInfo(
    val name: String,
    @Transient val uri: Uri,
    val mimeType: String,
    val size: Long,
    val lastModified: Long,
    val path: String? = null,
    val lastViewed: Long? = null
)