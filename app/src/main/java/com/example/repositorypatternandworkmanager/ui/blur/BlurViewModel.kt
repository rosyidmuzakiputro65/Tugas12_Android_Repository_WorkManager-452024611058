package com.example.repositorypatternandworkmanager.ui.blur

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.work.WorkInfo
import com.example.repositorypatternandworkmanager.data.local.BlurDatabase
import com.example.repositorypatternandworkmanager.data.repository.BlurRepository
import com.example.repositorypatternandworkmanager.data.network.BlurApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class BlurViewModel(application: Application) : AndroidViewModel(application) {

    internal var imageUri: Uri? = null
    internal var outputUri: Uri? = null
    
    // Manual DI for simplicity, as per instructions for a "Repository Pattern" implementation
    private val repository: BlurRepository by lazy {
        val database = BlurDatabase.getDatabase(application)
        val retrofit = Retrofit.Builder()
            .baseUrl("https://example.com/") // Placeholder URL
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val apiService = retrofit.create(BlurApiService::class.java)
        
        BlurRepository(database.blurDao(), apiService, application)
    }

    internal val outputWorkInfos: LiveData<List<WorkInfo>> = repository.outputWorkInfos

    init {
        // Memenuhi instruksi: Jadwalkan sinkronisasi data saat ViewModel dibuat
        repository.syncData()
    }

    internal fun applyBlur(blurLevel: Int) {
        repository.applyBlur(imageUri, blurLevel)
    }

    internal fun cancelWork() {
        repository.cancelWork()
    }

    fun setImageUri(uriString: String?) {
        imageUri = uriOrNull(uriString)
    }

    fun setOutputUri(outputImageUri: String?) {
        outputUri = uriOrNull(outputImageUri)
    }

    private fun uriOrNull(uriString: String?): Uri? {
        return if (!uriString.isNullOrEmpty()) {
            Uri.parse(uriString)
        } else {
            null
        }
    }
}
