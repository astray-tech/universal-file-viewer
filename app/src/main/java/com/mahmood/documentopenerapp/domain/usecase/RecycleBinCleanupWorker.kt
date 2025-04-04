package com.mahmood.documentopenerapp.domain.usecase

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mahmood.documentopenerapp.data.database.AppDatabase
import com.mahmood.documentopenerapp.domain.repository.RecycleBinRepository
import kotlinx.coroutines.coroutineScope

class RecycleBinCleanupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = coroutineScope {
        try {
            val database = AppDatabase.getDatabase(applicationContext)
            val repository = RecycleBinRepository(applicationContext, database.recycleBinDao())

            // Perform cleanup
            repository.cleanupExpiredItems()

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}