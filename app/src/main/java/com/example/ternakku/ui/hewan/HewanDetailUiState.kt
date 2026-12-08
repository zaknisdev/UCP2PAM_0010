package com.example.ternakku.ui.hewan

import com.example.ternakku.data.model.Hewan

// Kemungkinan tampilan halaman detail hewan.
sealed interface HewanDetailUiState {
    data object Loading : HewanDetailUiState
    data class Success(val hewan: Hewan) : HewanDetailUiState
    data object NotFound : HewanDetailUiState                    // 404: id tidak ada / sudah dihapus
    data class Error(val message: String) : HewanDetailUiState   // error lain, bisa coba lagi
}
