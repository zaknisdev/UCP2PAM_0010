package com.example.ternakku.ui.hewan

import com.example.ternakku.data.model.Hewan

// Tiga kemungkinan tampilan daftar hewan.
sealed interface HewanListUiState {
    data object Loading : HewanListUiState                          // pertama kali memuat
    data class Error(val message: String) : HewanListUiState        // tampil tombol coba lagi

    data class Success(
        val hewan: List<Hewan>,     // hasil SETELAH difilter (yang ditampilkan)
        val isDataEmpty: Boolean,   // true = server memang belum punya data sama sekali
    ) : HewanListUiState
    // hewan kosong + isDataEmpty false  -> "Hewan tidak ditemukan" (karena pencarian/filter)
    // hewan kosong + isDataEmpty true   -> "Belum ada data hewan"
}

// Pilihan FilterChip status. status = null artinya tidak difilter.
enum class StatusFilter(val label: String, val status: String?) {
    SEMUA("Semua", null),
    TERSEDIA("Tersedia", "tersedia"),
    TERJUAL("Terjual", "terjual"),
}
