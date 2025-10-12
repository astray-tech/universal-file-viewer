package com.mahmood.universalFileViewer.domain.repository

import com.mahmood.universalFileViewer.data.dao.BookmarkDao
import com.mahmood.universalFileViewer.domain.model.BookmarkEntity
import com.mahmood.universalFileViewer.domain.model.FileInfo
import com.mahmood.universalFileViewer.domain.usecase.toBookmarkEntity
import kotlinx.coroutines.flow.Flow

class BookmarkRepository(private val bookmarkDao: BookmarkDao) {
    val allBookmarks = bookmarkDao.getAllBookmarks()

    fun getBookmarksByType(mimeType: String): Flow<List<BookmarkEntity>> {
        return bookmarkDao.getBookmarksByType(mimeType)
    }

    fun isBookmarked(uri: String): Flow<Boolean> {
        return bookmarkDao.isBookmarked(uri)
    }

    suspend fun addBookmark(fileInfo: FileInfo) {
        bookmarkDao.addBookmark(fileInfo.toBookmarkEntity())
    }

    suspend fun removeBookmark(fileInfo: FileInfo) {
        bookmarkDao.deleteBookmarkByUri(fileInfo.uri.toString())
    }
}