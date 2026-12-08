package com.example.ternakku.ui.auth

// Semua data yang dibutuhkan RegisterScreen untuk digambar.
data class RegisterUiState(
    // Isi input
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",

    // Pesan error per field (null = tidak ada error)
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,

    val isLoading: Boolean = false,
    val errorMessage: String? = null, // error dari backend, tampil di snackbar
    val isSuccess: Boolean = false,   // true -> kembali ke layar login
)
