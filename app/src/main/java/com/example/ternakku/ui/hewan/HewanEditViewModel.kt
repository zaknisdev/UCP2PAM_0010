package com.example.ternakku.ui.hewan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.ApiException
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.hewan.form.HewanFormState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class HewanEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository,
) : ViewModel() {

    // Diambil dari argumen route hewan_edit/{id}
    val hewanId: Int = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow(HewanEditUiState())
    val uiState: StateFlow<HewanEditUiState> = _uiState.asStateFlow()

    init {
        // Dimuat SEKALI di sini, bukan di screen / ON_RESUME. ViewModel tetap hidup saat
        // layar dirotasi, jadi isian yang sedang diketik user tidak ditimpa data lama.
        loadHewan()
    }

    // Juga dipanggil tombol "Coba Lagi" (hanya muncul jika memuat gagal).
    fun loadHewan() {
        _uiState.update { it.copy(isLoadingData = true, loadError = null, isNotFound = false) }
        viewModelScope.launch {
            hewanRepository.getById(hewanId)
                .onSuccess { hewan ->
                    _uiState.update {
                        it.copy(isLoadingData = false, form = HewanFormState.fromHewan(hewan))
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        if (e is ApiException && e.code == 404) {
                            it.copy(isLoadingData = false, isNotFound = true)
                        } else {
                            it.copy(isLoadingData = false, loadError = e.message ?: "Gagal memuat data")
                        }
                    }
                }
        }
    }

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
        if (_uiState.value.isSaving) return // cegah submit dobel

        val form = _uiState.value.form.validate()
        updateForm { form }
        if (!form.isValid) return

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            // Tanggal lahir dikosongkan -> toRequest() berisi null -> terkirim "tanggal_lahir": null
            hewanRepository.update(hewanId, form.toRequest())
                .onSuccess { hewan ->
                    _uiState.update {
                        it.copy(isSaving = false, successMessage = "Perubahan ${hewan.nama} disimpan")
                    }
                }
                .onFailure { e ->
                    // Hanya status simpan & pesan yang berubah, isi form tidak disentuh.
                    _uiState.update { it.copy(isSaving = false, errorMessage = e.message) }
                }
        }
    }

    fun errorMessageShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
