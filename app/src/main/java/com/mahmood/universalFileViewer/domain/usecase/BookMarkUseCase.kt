package com.mahmood.universalFileViewer.domain.usecase

import android.net.Uri
import com.mahmood.universalFileViewer.domain.model.BookmarkEntity
import com.mahmood.universalFileViewer.domain.model.FileInfo

fun BookmarkEntity.toFileInfo(): FileInfo {
    return FileInfo(
        name = name,
        uri = Uri.parse(uri),
        mimeType = mimeType,
        size = size,
        lastModified = lastModified,
        path = path,
        lastViewed = lastViewed
    )
}

fun FileInfo.toBookmarkEntity(): BookmarkEntity {
    return BookmarkEntity(
        uri = uri.toString(),
        name = name,
        mimeType = mimeType,
        size = size,
        lastModified = lastModified,
        path = path,
        lastViewed = lastViewed
    )
}
