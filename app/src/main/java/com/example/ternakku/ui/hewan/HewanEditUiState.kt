package com.example.ternakku.ui.hewan

import com.example.ternakku.ui.hewan.form.HewanFormState

data class HewanEditUiState(
    // Tahap 1: memuat data lama ke form
    val isLoadingData: Boolean = true,
    val isNotFound: Boolean = false,      // 404: hewan sudah tidak ada
    val loadError: String? = null,        // gagal memuat, tampil tombol coba lagi

    // Tahap 2: mengedit & menyimpan
    val form: HewanFormState = HewanFormState(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null,     // gagal simpan -> snackbar, isi form tetap
    val successMessage: String? = null,   // != null -> kembali ke detail membawa pesan ini
)
