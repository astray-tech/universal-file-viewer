package com.mahmood.universalFileViewer.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mahmood.universalFileViewer.domain.model.BookmarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookmarkEntity)

    @Delete
    suspend fun removeBookmark(bookmark: BookmarkEntity)

    @Query("SELECT * FROM bookmarks ORDER BY bookmarkedTime DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE mimeType LIKE :mimeType ORDER BY bookmarkedTime DESC")
    fun getBookmarksByType(mimeType: String): Flow<List<BookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE uri = :uri)")
    fun isBookmarked(uri: String): Flow<Boolean>

    @Query("DELETE FROM bookmarks WHERE uri = :uri")
    suspend fun deleteBookmarkByUri(uri: String)
}
