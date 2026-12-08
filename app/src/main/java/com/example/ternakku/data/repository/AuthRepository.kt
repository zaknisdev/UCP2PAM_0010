package com.example.ternakku.data.repository

import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.ApiService

class AuthRepository(
    private val api: ApiService,
    private val sessionManager: SessionManager,
) {
    // Login berhasil -> token disimpan, status sesi otomatis jadi LoggedIn.
    suspend fun login(email: String, password: String): Result<Unit> = apiCall {
        val response = api.login(LoginRequest(email, password))
        sessionManager.saveSession(response.token, response.user.username)
    }

    // Mengembalikan pesan sukses dari backend.
    suspend fun register(username: String, email: String, password: String): Result<String> =
        apiCall {
            val response = api.register(RegisterRequest(username, email, password))
            response.message ?: "Registrasi berhasil"
        }

    suspend fun logout() {
        sessionManager.clearSession()
    }
}
