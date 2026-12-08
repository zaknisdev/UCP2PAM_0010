package com.example.ternakku.data.remote

import com.example.ternakku.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

// Dijalankan OkHttp untuk setiap request sebelum dikirim ke server.
class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val path = chain.request().url.encodedPath // contoh: /api/v1/hewan/3
        val isAuthEndpoint = path.contains("/auth/")
        val isHewanEndpoint = path.contains("/hewan")

        // 1. Tambahkan header Bearer, kecuali untuk auth/ (login & register).
        val token = sessionManager.currentToken()
        val request = if (!isAuthEndpoint && token != null) {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }

        val response = chain.proceed(request)

        // 2. Endpoint hewan membalas 401/403 -> token tidak berlaku, hapus sesi + tandai "berakhir".
        //    401 dari auth/login TIDAK dihapus karena artinya password salah.
        //    Cek token masih sama: kalau user sudah logout manual saat request ini berjalan,
        //    jangan sampai muncul pesan sesi berakhir.
        val tokenDitolak = response.code == 401 || response.code == 403
        if (isHewanEndpoint && tokenDitolak && token != null && sessionManager.currentToken() == token) {
            runBlocking { sessionManager.clearSession(expired = true) }
        }
        return response
    }
}
