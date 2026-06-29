package com.example.repositorypatternandworkmanager.data.repository

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.repositorypatternandworkmanager.IMAGE_MANIPULATION_WORK_NAME
import com.example.repositorypatternandworkmanager.KEY_IMAGE_URI
import com.example.repositorypatternandworkmanager.TAG_OUTPUT
import com.example.repositorypatternandworkmanager.data.local.BlurDao
import com.example.repositorypatternandworkmanager.data.network.BlurApiService
import com.example.repositorypatternandworkmanager.workers.BlurWorker
import com.example.repositorypatternandworkmanager.workers.CleanupWorker
import com.example.repositorypatternandworkmanager.workers.SaveImageToFileWorker
import com.example.repositorypatternandworkmanager.workers.SyncWorker

class BlurRepository(
    private val blurDao: BlurDao,
    private val blurApiService: BlurApiService,
    context: Context
) {
    private val workManager = WorkManager.getInstance(context)

    val outputWorkInfos: LiveData<List<WorkInfo>> =
        workManager.getWorkInfosByTagLiveData(TAG_OUTPUT)

    fun applyBlur(imageUri: Uri?, blurLevel: Int) {
        // Simpan log ke database lokal (Implementasi Repository Pattern untuk modifikasi data)
        // Dalam aplikasi nyata, ini bisa dilakukan di Background Thread
        // blurDao.insertLog(BlurLog(timestamp = System.currentTimeMillis(), action = "Apply Blur Level $blurLevel"))

        // Add WorkRequest to Cleanup temporary images
        var continuation = workManager
            .beginUniqueWork(
                IMAGE_MANIPULATION_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequest.from(CleanupWorker::class.java)
            )

        // Add WorkRequests to blur the image
        for (i in 0 until blurLevel) {
            val blurBuilder = OneTimeWorkRequestBuilder<BlurWorker>()

            if (i == 0 && imageUri != null) {
                blurBuilder.setInputData(Data.Builder().putString(KEY_IMAGE_URI, imageUri.toString()).build())
            }

            continuation = continuation.then(blurBuilder.build())
        }

        // Constraints: Charging DAN Wi-Fi (UNMETERED) sesuai instruksi
        val constraints = Constraints.Builder()
            .setRequiresCharging(true)
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .build()

        // Add WorkRequest to save the image to the filesystem
        val save = OneTimeWorkRequestBuilder<SaveImageToFileWorker>()
            .setConstraints(constraints)
            .addTag(TAG_OUTPUT)
            .build()

        continuation = continuation.then(save)
        continuation.enqueue()
    }
    
    // Fungsi untuk Sinkronisasi Data (Sesuai instruksi)
    fun syncData() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .build()
            
        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()
            
        workManager.enqueue(syncRequest)
    }

    fun cancelWork() {
        workManager.cancelUniqueWork(IMAGE_MANIPULATION_WORK_NAME)
    }
}
