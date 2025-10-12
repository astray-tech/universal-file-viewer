package com.mahmood.universalFileViewer.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mahmood.universalFileViewer.data.dao.BookmarkDao
import com.mahmood.universalFileViewer.data.dao.RecycleBinDao
import com.mahmood.universalFileViewer.domain.model.BookmarkEntity
import com.mahmood.universalFileViewer.domain.model.RecycleBinItem
import com.mahmood.universalFileViewer.domain.usecase.UriConverter

@Database(
    entities = [BookmarkEntity::class,RecycleBinItem::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(UriConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun recycleBinDao(): RecycleBinDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "file_viewer_database"
                ).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}