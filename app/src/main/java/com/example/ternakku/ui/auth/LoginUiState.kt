package com.example.ternakku.ui.auth

// Semua data yang dibutuhkan LoginScreen untuk digambar.
// Tidak ada "isSuccess": setelah login berhasil, token tersimpan, status sesi
// berubah jadi LoggedIn, lalu AppNavHost yang memindahkan ke daftar hewan.
data class LoginUiState(
    // Isi input
    val email: String = "",
    val password: String = "",

    // Pesan error per field (null = tidak ada error)
    val emailError: String? = null,
    val passwordError: String? = null,

    val isLoading: Boolean = false,
    val errorMessage: String? = null, // error dari backend, tampil di snackbar
)
