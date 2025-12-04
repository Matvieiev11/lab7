package com.example.lab7.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.lab7.data.cloud.CloudConnectionManager
import com.example.lab7.data.cloud.CloudRepository
import com.example.lab7.data.local.AppDatabase
import com.example.lab7.data.local.repository.LocalRepository

class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val db = AppDatabase.getInstance(applicationContext)
            val localRepo = LocalRepository(db)
            val connection = CloudConnectionManager()
            val cloudRepo = CloudRepository(localRepo, connection)
            cloudRepo.syncUnsyncedFromRoom()

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}