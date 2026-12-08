package com.example.ternakku.ui.hewan

import com.example.ternakku.ui.hewan.form.HewanFormState

data class HewanAddUiState(
    val form: HewanFormState = HewanFormState(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,   // error backend -> snackbar, isi form tetap
    val successMessage: String? = null, // != null -> kembali ke daftar membawa pesan ini
)
