package com.example.ternakku.di

import android.content.Context
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.AuthInterceptor
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

// DI manual: semua objek dibuat sekali di sini lalu dipakai bersama.
class AppContainer(context: Context) {

    // Scope yang hidup selama aplikasi berjalan (untuk StateFlow sesi).
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val sessionManager = SessionManager(context, appScope)

    private val json = Json {
        ignoreUnknownKeys = true // field yang tidak dipakai (createdAt, dll.) diabaikan
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(sessionManager))
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY // tampilkan request/respons di Logcat
            redactHeader("Authorization")             // token tidak ikut tercetak
        })
        .build()

    private val apiService: ApiService = Retrofit.Builder()
        .baseUrl(ApiService.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ApiService::class.java)

    val authRepository = AuthRepository(apiService, sessionManager)
    val hewanRepository = HewanRepository(apiService)
}
