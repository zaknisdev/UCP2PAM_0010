package com.example.ternakku.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    // Setiap input berubah, error field itu dihapus supaya user tahu sudah diperbaiki.
    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, usernameError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null) }
    }

    fun register() {
        val state = _uiState.value
        if (state.isLoading) return // cegah submit dobel
        if (!validate()) return

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val result = authRepository.register(
                username = state.username.trim(),
                email = state.email.trim(),
                password = state.password,
            )
            result
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }

    // Dipanggil screen setelah snackbar ditampilkan, supaya tidak muncul lagi.
    fun errorMessageShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // Validasi mengikuti aturan backend. Mengembalikan true jika semua valid.
    private fun validate(): Boolean {
        val state = _uiState.value
        val username = state.username.trim()
        val email = state.email.trim()

        val usernameError = when {
            username.isEmpty() -> "Username wajib diisi"
            username.length < 3 -> "Username minimal 3 karakter"
            username.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            else -> null
        }
        val emailError = when {
            email.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email salah"
            else -> null
        }
        val passwordError = when {
            state.password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        val confirmPasswordError = when {
            state.confirmPassword.isEmpty() -> "Konfirmasi password wajib diisi"
            state.confirmPassword != state.password -> "Konfirmasi password tidak sama"
            else -> null
        }

        _uiState.update {
            it.copy(
                usernameError = usernameError,
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError,
            )
        }
        return listOf(usernameError, emailError, passwordError, confirmPasswordError)
            .all { it == null }
    }
}
