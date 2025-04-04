package com.mahmood.documentopenerapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mahmood.documentopenerapp.data.dao.BookmarkDao
import com.mahmood.documentopenerapp.data.dao.RecycleBinDao
import com.mahmood.documentopenerapp.domain.model.BookmarkEntity
import com.mahmood.documentopenerapp.domain.model.RecycleBinItem
import com.mahmood.documentopenerapp.domain.usecase.UriConverter

@Database(
    entities = [BookmarkEntity::class,RecycleBinItem::class],
    version = 2,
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