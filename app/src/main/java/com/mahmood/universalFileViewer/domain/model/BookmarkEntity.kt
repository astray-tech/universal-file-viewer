package com.mahmood.universalFileViewer.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val uri: String,
    val name: String,
    val mimeType: String,
    val size: Long,
    val lastModified: Long,
    val path: String?,
    val lastViewed: Long?,
    val bookmarkedTime: Long = System.currentTimeMillis()
)
