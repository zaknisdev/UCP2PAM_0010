package com.example.ternakku.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // true -> tampilkan "Sesi berakhir" (hanya jika keluar karena token ditolak, bukan logout manual).
    val sessionExpired: StateFlow<Boolean> = authRepository.isSessionExpired
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun sessionExpiredMessageShown() {
        viewModelScope.launch { authRepository.clearSessionExpired() }
    }

    // Setiap input berubah, error field itu dihapus.
    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun login() {
        val state = _uiState.value
        if (state.isLoading) return // cegah submit dobel
        if (!validate()) return

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            // Sukses: repository menyimpan token & username ke SessionManager,
            // NavHost lalu otomatis pindah ke hewan_list.
            authRepository.login(state.email.trim(), state.password)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                }
                .onFailure { e ->
                    // 401 dari backend: "User tidak ditemukan" atau "Password salah".
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }

    // Dipanggil screen setelah snackbar ditampilkan, supaya tidak muncul lagi.
    fun errorMessageShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // Validasi sederhana sebelum dikirim. Mengembalikan true jika semua valid.
    private fun validate(): Boolean {
        val state = _uiState.value
        val email = state.email.trim()

        val emailError = when {
            email.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email salah"
            else -> null
        }
        val passwordError = if (state.password.isEmpty()) "Password wajib diisi" else null

        _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
        return emailError == null && passwordError == null
    }
}
