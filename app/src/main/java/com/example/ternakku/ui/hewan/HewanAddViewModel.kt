package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.hewan.form.HewanFormState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class HewanAddViewModel(private val hewanRepository: HewanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanAddUiState())
    val uiState: StateFlow<HewanAddUiState> = _uiState.asStateFlow()

    // Ubah isi form. Error field yang diubah ikut dihapus.
    private fun updateForm(change: (HewanFormState) -> HewanFormState) {
        _uiState.update { it.copy(form = change(it.form)) }
    }

    fun onNamaChange(value: String) = updateForm { it.copy(nama = value, namaError = null) }
    fun onJenisChange(value: String) = updateForm { it.copy(jenis = value, jenisError = null) }
    fun onHargaChange(value: String) = updateForm { it.copy(harga = value, hargaError = null) }
    fun onStatusChange(value: String) = updateForm { it.copy(status = value) }
    fun onTanggalLahirChange(value: LocalDate?) =
        updateForm { it.copy(tanggalLahir = value, tanggalLahirError = null) }

    fun simpan() {
        if (_uiState.value.isLoading) return // cegah submit dobel

        val form = _uiState.value.form.validate()
        updateForm { form }
        if (!form.isValid) return

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            hewanRepository.create(form.toRequest())
                .onSuccess { hewan ->
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = "${hewan.nama} berhasil ditambahkan")
                    }
                }
                .onFailure { e ->
                    // Hanya loading & pesan yang berubah, isi form tidak disentuh.
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }

    fun errorMessageShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
