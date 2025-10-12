package com.mahmood.universalFileViewer.domain.repository

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import com.mahmood.universalFileViewer.data.dao.RecycleBinDao
import com.mahmood.universalFileViewer.domain.model.FileInfo
import com.mahmood.universalFileViewer.domain.model.RecycleBinItem
import com.mahmood.universalFileViewer.domain.model.toRecycleBinItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit

class RecycleBinRepository(
    private val context: Context,
    private val recycleBinDao: RecycleBinDao
) {
    val allItems: Flow<List<RecycleBinItem>> = recycleBinDao.getAllItems()

    suspend fun moveToRecycleBin(fileInfo: FileInfo, onSuccess: () -> Unit): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val recycleBinDir = File(context.getExternalFilesDir(null), "recycleBin")
                if (!recycleBinDir.exists()) {
                    recycleBinDir.mkdirs()
                }

                val uniqueId = UUID.randomUUID().toString()
                val backupFileName = "${uniqueId}_${fileInfo.name}"
                val backupFile = File(recycleBinDir, backupFileName)

                val documentFile = DocumentFile.fromSingleUri(context, fileInfo.uri)
                if (documentFile?.exists() == true) {
                    context.contentResolver.openInputStream(fileInfo.uri)?.use { input ->
                        FileOutputStream(backupFile).use { output ->
                            input.copyTo(output)
                        }
                    }

                    val recycleBinItem = fileInfo.toRecycleBinItem(backupPath = backupFile.absolutePath)
                    recycleBinDao.insert(recycleBinItem)

                    // Try deleting using MediaStore
                    val deleteSuccess = deleteFileFromMediaStore(context, fileInfo.uri)

                    if (deleteSuccess) {
                        withContext(Dispatchers.Main) {
                            onSuccess() // Call the callback on success
                        }
                        true
                    } else {
                        Log.e("RecycleBinRepo", "Failed to delete original file: ${fileInfo.name}")
                        false
                    }
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                Log.e("RecycleBinRepo", "Error moving file to recycle bin", e)
                false
            }
        }
    }

    private fun deleteFileFromMediaStore(context: Context, uri: Uri): Boolean {
        return try {
            context.contentResolver.delete(uri, null, null) > 0
        } catch (e: Exception) {
            Log.e("RecycleBinRepo", "Failed to delete file using MediaStore", e)
            false
        }
    }

    suspend fun restoreFile(recycleBinItem: RecycleBinItem): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val backupPath = recycleBinItem.backupPath
                if (backupPath == null || !File(backupPath).exists()) {
                    Log.e("RecycleBinRepo", "Backup file not found for restoration")
                    return@withContext false
                }

                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, recycleBinItem.name)
                    put(MediaStore.MediaColumns.MIME_TYPE, recycleBinItem.mimeType)
                }

                val collection = when {
                    recycleBinItem.mimeType.startsWith("image/") -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    recycleBinItem.mimeType.startsWith("video/") -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    recycleBinItem.mimeType.startsWith("audio/") -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                    else -> MediaStore.Files.getContentUri("external")
                }

                val newUri = context.contentResolver.insert(collection, contentValues)

                if (newUri != null) {
                    context.contentResolver.openOutputStream(newUri)?.use { output ->
                        FileInputStream(File(backupPath)).use { input ->
                            input.copyTo(output)
                        }
                    }

                    recycleBinDao.delete(recycleBinItem)
                    File(backupPath).delete()

                    true
                } else {
                    Log.e("RecycleBinRepo", "Failed to create new URI for restored file")
                    false
                }
            } catch (e: Exception) {
                Log.e("RecycleBinRepo", "Error restoring file", e)
                false
            }
        }
    }

    suspend fun permanentlyDeleteFile(recycleBinItem: RecycleBinItem): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val backupPath = recycleBinItem.backupPath
                if (backupPath != null) {
                    val backupFile = File(backupPath)
                    if (backupFile.exists()) {
                        backupFile.delete()
                    }
                }

                recycleBinDao.delete(recycleBinItem)
                true
            } catch (e: Exception) {
                Log.e("RecycleBinRepo", "Error permanently deleting file", e)
                false
            }
        }
    }

    fun getItemsByType(mimeType: String): Flow<List<RecycleBinItem>> {
        val additionalTypes = when (mimeType) {
            "application/msword" -> listOf("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
            "application/vnd.ms-powerpoint" -> listOf("application/vnd.openxmlformats-officedocument.presentationml.presentation")
            "application/vnd.ms-excel" -> listOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            "image/*" -> listOf("image/jpeg", "image/png", "image/webp")
            else -> emptyList()
        }

        return recycleBinDao.getItemsByType(mimeType, additionalTypes)
    }

    suspend fun cleanupExpiredItems() {
        withContext(Dispatchers.IO) {
            try {
                val expirationTime = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(30)
                val expiredItems = recycleBinDao.getExpiredItems(expirationTime)

                expiredItems.forEach { item ->
                    permanentlyDeleteFile(item)
                }

                Log.d("RecycleBinRepo", "Cleaned up ${expiredItems.size} expired items")
            } catch (e: Exception) {
                Log.e("RecycleBinRepo", "Error cleaning up expired items", e)
            }
        }
    }
}
