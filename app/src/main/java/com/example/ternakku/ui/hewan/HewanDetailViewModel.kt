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

    // TODO: fungsi hapus hewan
}
