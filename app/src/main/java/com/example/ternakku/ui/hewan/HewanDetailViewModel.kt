package com.example.ternakku.ui.hewan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.ApiException
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HewanDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository,
) : ViewModel() {

    // Diambil dari argumen route hewan_detail/{id}
    val hewanId: Int = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow<HewanDetailUiState>(HewanDetailUiState.Loading)
    val uiState: StateFlow<HewanDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    // Dipanggil setiap layar tampil (ON_RESUME, misal kembali dari edit) dan tombol "Coba Lagi".
    fun loadHewan() {
        // Kalau data sudah tampil, muat ulang diam-diam supaya layar tidak berkedip.
        if (_uiState.value !is HewanDetailUiState.Success) {
            _uiState.value = HewanDetailUiState.Loading
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            hewanRepository.getById(hewanId)
                .onSuccess { hewan -> _uiState.value = HewanDetailUiState.Success(hewan) }
                .onFailure { e ->
                    _uiState.value = if (e is ApiException && e.code == 404) {
                        HewanDetailUiState.NotFound
                    } else {
                        HewanDetailUiState.Error(e.message ?: "Gagal memuat data")
                    }
                }
        }
    }

    // ---------- Hapus ----------

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    // Gagal hapus -> snackbar di layar detail.
    private val _deleteError = MutableStateFlow<String?>(null)
    val deleteError: StateFlow<String?> = _deleteError.asStateFlow()

    // Sukses hapus -> berisi pesan, screen lalu kembali ke daftar.
    private val _deletedMessage = MutableStateFlow<String?>(null)
    val deletedMessage: StateFlow<String?> = _deletedMessage.asStateFlow()

    fun hapus() {
        if (_isDeleting.value) return // cegah hapus dobel
        val nama = (_uiState.value as? HewanDetailUiState.Success)?.hewan?.nama ?: "Hewan"

        _isDeleting.value = true
        viewModelScope.launch {
            hewanRepository.delete(hewanId)
                .onSuccess { _deletedMessage.value = "$nama berhasil dihapus" }
                .onFailure { e -> _deleteError.value = e.message ?: "Gagal menghapus hewan" }
            _isDeleting.value = false
        }
    }

    fun deleteErrorShown() {
        _deleteError.value = null
    }
}
