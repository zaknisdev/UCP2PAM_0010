package com.example.ternakku.ui.hewan

import com.example.ternakku.data.model.Hewan

// Tiga kemungkinan tampilan daftar hewan.
sealed interface HewanListUiState {
    data object Loading : HewanListUiState                          // pertama kali memuat
    data class Success(val hewan: List<Hewan>) : HewanListUiState   // list bisa kosong
    data class Error(val message: String) : HewanListUiState        // tampil tombol coba lagi
}
