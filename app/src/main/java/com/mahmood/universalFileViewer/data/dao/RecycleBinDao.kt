package com.mahmood.universalFileViewer.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mahmood.universalFileViewer.domain.model.RecycleBinItem
import kotlinx.coroutines.flow.Flow

@Dao
interface RecycleBinDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: RecycleBinItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RecycleBinItem>)

    @Delete
    suspend fun delete(item: RecycleBinItem)

    @Query("DELETE FROM recycle_bin_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM recycle_bin_items")
    suspend fun deleteAll()

    @Query("SELECT * FROM recycle_bin_items ORDER BY deletedAt DESC")
    fun getAllItems(): Flow<List<RecycleBinItem>>

    @Query("SELECT * FROM recycle_bin_items WHERE id = :id")
    suspend fun getItemById(id: String): RecycleBinItem?

    @Query("SELECT * FROM recycle_bin_items WHERE mimeType LIKE :mimeType OR mimeType IN (:additionalTypes) ORDER BY deletedAt DESC")
    fun getItemsByType(mimeType: String, additionalTypes: List<String> = emptyList()): Flow<List<RecycleBinItem>>

    @Query("SELECT * FROM recycle_bin_items WHERE deletedAt < :timestamp")
    suspend fun getExpiredItems(timestamp: Long): List<RecycleBinItem>
}