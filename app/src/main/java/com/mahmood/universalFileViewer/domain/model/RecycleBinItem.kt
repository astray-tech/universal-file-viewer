package com.mahmood.universalFileViewer.domain.model

import android.net.Uri
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.mahmood.universalFileViewer.domain.usecase.UriConverter
import java.util.UUID
@Entity(tableName = "recycle_bin_items")
@TypeConverters(UriConverter::class)
data class RecycleBinItem(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val uri: Uri,
    val mimeType: String,
    val size: Long,
    val lastModified: Long,
    val path: String?,
    val backupPath: String?, // Add this field to store where the backup is saved
    val deletedAt: Long, // Timestamp when item was moved to recycle bin
    val expiryDays: Int = 30 // Number of days before permanent deletion
)
fun FileInfo.toRecycleBinItem(backupPath: String? = null): RecycleBinItem {
    return RecycleBinItem(
        name = this.name,
        uri = this.uri,
        mimeType = this.mimeType,
        size = this.size,
        lastModified = this.lastModified,
        path = this.path,
        backupPath = backupPath,
        deletedAt = System.currentTimeMillis()
    )
}

// Extension function to convert RecycleBinItem back to FileInfo
fun RecycleBinItem.toFileInfo(): FileInfo {
    return FileInfo(
        name = this.name,
        uri = this.uri,
        mimeType = this.mimeType,
        size = this.size,
        lastModified = this.lastModified,
        path = this.path
    )
}