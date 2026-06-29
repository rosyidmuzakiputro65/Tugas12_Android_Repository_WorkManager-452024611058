package com.example.repositorypatternandworkmanager.data.network

import retrofit2.http.GET

interface BlurApiService {
    // Placeholder for demonstrating Retrofit Service
    @GET("blur/status")
    suspend fun getBlurStatus(): BlurStatusResponse
}

data class BlurStatusResponse(
    val status: String,
    val message: String
)
