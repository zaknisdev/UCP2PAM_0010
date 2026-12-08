package com.example.ternakku.data.repository

import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.local.SessionState
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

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

    // Status sesi untuk navigasi (diamati lewat SessionViewModel).
    val sessionState: StateFlow<SessionState> = sessionManager.sessionState

    // Logout manual: sesi dihapus TANPA tanda "sesi berakhir".
    suspend fun logout() {
        sessionManager.clearSession(expired = false)
    }

    // true jika baru saja keluar karena token ditolak server.
    val isSessionExpired: Flow<Boolean> = sessionManager.sessionState.map { state ->
        (state as? SessionState.LoggedOut)?.sessionExpired == true
    }

    suspend fun clearSessionExpired() {
        sessionManager.clearSessionExpired()
    }
}
