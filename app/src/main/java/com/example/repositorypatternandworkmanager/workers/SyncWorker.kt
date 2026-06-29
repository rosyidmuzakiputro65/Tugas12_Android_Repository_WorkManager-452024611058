package com.example.repositorypatternandworkmanager.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.repositorypatternandworkmanager.utils.makeStatusNotification

private const val TAG = "SyncWorker"

class SyncWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        makeStatusNotification("Syncing data with server...", applicationContext)

        return try {
            // Di sini Anda akan memanggil Retrofit service dari Repository
            // Untuk demonstrasi, kita hanya mensimulasikan proses sinkronisasi
            Log.d(TAG, "Sinkronisasi data berhasil dijalankan di background")
            
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Gagal sinkronisasi data", e)
            Result.failure()
        }
    }
}
