package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HewanListViewModel(private val hewanRepository: HewanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<HewanListUiState>(HewanListUiState.Loading)
    val uiState: StateFlow<HewanListUiState> = _uiState.asStateFlow()

    // Terpisah dari uiState: saat pull to refresh, list lama tetap tampil.
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var loadJob: Job? = null

    // Dipanggil setiap layar tampil (ON_RESUME) dan dari tombol "Coba Lagi".
    // Data dimuat dari screen (bukan di init) supaya tidak dobel dengan ON_RESUME pertama.
    fun loadHewan() {
        // Kalau data sudah tampil, muat ulang diam-diam supaya layar tidak berkedip.
        if (_uiState.value !is HewanListUiState.Success) {
            _uiState.value = HewanListUiState.Loading
        }
        fetchHewan()
    }

    // Dipanggil saat user menarik layar ke bawah.
    fun refresh() {
        _isRefreshing.value = true
        fetchHewan()
    }

    // Buang hewan yang baru dihapus dari list yang sedang tampil, supaya langsung hilang
    // tanpa menunggu respons server (data server tetap dimuat ulang lewat ON_RESUME).
    fun removeHewan(id: Int) {
        val state = _uiState.value
        if (state is HewanListUiState.Success) {
            _uiState.value = HewanListUiState.Success(state.hewan.filter { it.id != id })
        }
    }

    private fun fetchHewan() {
        loadJob?.cancel() // batalkan request lama supaya hasilnya tidak saling timpa
        loadJob = viewModelScope.launch {
            hewanRepository.getAll()
                .onSuccess { list -> _uiState.value = HewanListUiState.Success(list) }
                .onFailure { e ->
                    _uiState.value = HewanListUiState.Error(e.message ?: "Gagal memuat data")
                }
            _isRefreshing.value = false
        }
    }
}
