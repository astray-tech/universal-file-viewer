package com.mahmood.documentopenerapp.data.repositoryImpl

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import com.mahmood.documentopenerapp.domain.model.FileInfo
import com.mahmood.documentopenerapp.domain.model.FileStats
import com.mahmood.documentopenerapp.domain.repository.FileRepository


class FileRepositoryImpl(private val context: Context) : FileRepository {

    override suspend fun getFileStats(): FileStats {
        return FileStats(
            pdfCount = getFileCount("application/pdf"),
            pptCount = getFileCount("application/vnd.ms-powerpoint") +
                    getFileCount("application/vnd.openxmlformats-officedocument.presentationml.presentation"),
            docCount = getFileCount("application/msword") +
                    getFileCount("application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            txtCount = getFileCount("text/plain"),
            imageCount = getFileCount("image/jpeg") +
                    getFileCount("image/png") +
                    getFileCount("image/webp"),
            gifCount = getFileCount("image/gif"),
            jsonCount = getFileCount("application/json"),
            mp4Count = getFileCount("video/mp4"),
            xlsCount = getFileCount("application/vnd.ms-excel") +
                    getFileCount("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
            totalSize = 0, // Implement total file size calculation if needed
            allFilesCount = getAllFileCount()
        )
    }


    override suspend fun getFilesByType(type: String): List<FileInfo> {
        Log.d("FileRepositoryImpl", "Getting files for type: $type")
        val files = getFilesWithUri(type)
        Log.d("FileRepositoryImpl", "Found ${files.size} files for type: $type")
        return files
    }

    private fun getFileCount(mimeType: String): Int {
        val uri = MediaStore.Files.getContentUri("external")
        val projection = arrayOf(MediaStore.Files.FileColumns._ID)
        val selection = "${MediaStore.Files.FileColumns.MIME_TYPE} = ?"
        val selectionArgs = arrayOf(mimeType)

        context.contentResolver.query(
            uri,
            projection,
            selection,
            selectionArgs,
            null
        )?.use { cursor ->
            return cursor.count
        }
        return 0
    }

    private fun getAllFileCount(): Int {
        val uri = MediaStore.Files.getContentUri("external")
        val projection = arrayOf(MediaStore.Files.FileColumns._ID)

        // List of MIME types to include
        val mimeTypes = arrayOf(
            "application/pdf",
            "application/vnd.ms-powerpoint", "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/plain",
            "application/json",
            "video/mp4",
            "image/jpeg", "image/png", "image/webp",
            "image/gif"
        )

        // Create the selection string
        val selectionBuilder = StringBuilder()
        selectionBuilder.append("${MediaStore.Files.FileColumns.MIME_TYPE} IN (")
        for (i in mimeTypes.indices) {
            selectionBuilder.append("?")
            if (i < mimeTypes.size - 1) selectionBuilder.append(",")
        }
        selectionBuilder.append(")")

        context.contentResolver.query(
            uri,
            projection,
            selectionBuilder.toString(),
            mimeTypes,
            null
        )?.use { cursor ->
            return cursor.count
        }
        return 0
    }


    private fun getFilesWithUri(mimeType: String): List<FileInfo> {
        val uri = MediaStore.Files.getContentUri("external")
        val projection = arrayOf(
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATE_MODIFIED,
            MediaStore.Files.FileColumns.MIME_TYPE
        )

        val selection: String?
        val selectionArgs: Array<String>?

        when (mimeType) {
            "image/*" -> {
                // Include all image types except GIF (since GIF has its own category in UI)
                selection = "${MediaStore.Files.FileColumns.MIME_TYPE} LIKE ? AND ${MediaStore.Files.FileColumns.MIME_TYPE} != ?"
                selectionArgs = arrayOf("image/%", "image/gif")

                // Or alternatively, if you want to explicitly list image types:
                // selection = "${MediaStore.Files.FileColumns.MIME_TYPE} IN (?,?,?)"
                // selectionArgs = arrayOf("image/jpeg", "image/png", "image/webp")

                Log.d("FileRepositoryImpl", "Using image query: $selection with args: ${selectionArgs.joinToString()}")
            }
            "application/vnd.ms-powerpoint" -> {
                selection = "${MediaStore.Files.FileColumns.MIME_TYPE} IN (?,?)"
                selectionArgs = arrayOf(
                    "application/vnd.ms-powerpoint",
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation"
                )
            }
            "application/vnd.ms-excel" -> {
                selection = "${MediaStore.Files.FileColumns.MIME_TYPE} IN (?,?)"
                selectionArgs = arrayOf(
                    "application/vnd.ms-excel",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                )
            }
            "application/msword" -> {
                selection = "${MediaStore.Files.FileColumns.MIME_TYPE} IN (?,?)"
                selectionArgs = arrayOf(
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                )
            }
            "*/*" -> {
                // List of MIME types to include
                val mimeTypes = arrayOf(
                    "application/pdf",
                    "application/vnd.ms-powerpoint", "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                    "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "text/plain",
                    "application/json",
                    "video/mp4",
                    "image/jpeg", "image/png", "image/webp",
                    "image/gif"
                )

                // Create the selection string
                val selectionBuilder = StringBuilder()
                selectionBuilder.append("${MediaStore.Files.FileColumns.MIME_TYPE} IN (")
                for (i in mimeTypes.indices) {
                    selectionBuilder.append("?")
                    if (i < mimeTypes.size - 1) selectionBuilder.append(",")
                }
                selectionBuilder.append(")")

                selection = selectionBuilder.toString()
                selectionArgs = mimeTypes
            }
            else -> {
                selection = "${MediaStore.Files.FileColumns.MIME_TYPE} = ?"
                selectionArgs = arrayOf(mimeType)
            }
        }

        val files = mutableListOf<FileInfo>()

        try {
            context.contentResolver.query(
                uri,
                projection,
                selection,
                selectionArgs,
                "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
                val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_MODIFIED)
                val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE)

                Log.d("FileRepositoryImpl", "Cursor returned ${cursor.count} items")

                while (cursor.moveToNext()) {
                    val name = cursor.getString(nameColumn)
                    val id = cursor.getLong(idColumn)
                    val size = cursor.getLong(sizeColumn)
                    val lastModified = cursor.getLong(dateColumn)
                    val fileMimeType = cursor.getString(mimeColumn) ?: "unknown"

                    // Generate content URI
                    val contentUri = ContentUris.withAppendedId(uri, id)

                    // Try to construct file path
                    val pathColumn = cursor.getColumnIndex(MediaStore.Files.FileColumns.RELATIVE_PATH)
                    val absolutePath = if (pathColumn != -1 && !cursor.isNull(pathColumn)) {
                        val relativePath = cursor.getString(pathColumn)
                        "/storage/emulated/0/$relativePath$name"
                    } else {
                        getRealPathFromUri(context, contentUri) ?: "Unknown Location"
                    }

                    val lastViewed = getLastViewedTime(contentUri.toString())

                    files.add(FileInfo(name, contentUri, fileMimeType, size, lastModified, absolutePath, lastViewed))
                }
            }
        } catch (e: Exception) {
            Log.e("FileRepositoryImpl", "Error querying files: ${e.message}", e)
        }

        return files
    }

    fun getRealPathFromUri(context: Context, uri: Uri): String? {
        val projection = arrayOf(MediaStore.Files.FileColumns.DATA)
        context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)
                return cursor.getString(columnIndex)
            }
        }
        return null
    }

    private fun getLastViewedTime(uriString: String): Long? {
        val prefs = context.getSharedPreferences("file_view_history", Context.MODE_PRIVATE)
        val time = prefs.getLong(uriString, -1) // Change default to -1 instead of 0
        return if (time > 0) time else null  // If time is -1, return null
    }

    // Method to update last viewed time when a file is opened
    fun updateLastViewedTime(uriString: String) {
        val prefs = context.getSharedPreferences("file_view_history", Context.MODE_PRIVATE)
        prefs.edit().putLong(uriString, System.currentTimeMillis()).apply()
    }
}
