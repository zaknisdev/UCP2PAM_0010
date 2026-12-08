package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HewanListViewModel(
    private val hewanRepository: HewanRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    // 1. Data mentah dari server (semua hewan, belum difilter).
    private val _dataState = MutableStateFlow<HewanListUiState>(HewanListUiState.Loading)

    // 2. Teks pencarian. Backend tidak punya endpoint search, jadi difilter di aplikasi.
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // 3. Filter status dari FilterChip.
    private val _statusFilter = MutableStateFlow(StatusFilter.SEMUA)
    val statusFilter: StateFlow<StatusFilter> = _statusFilter.asStateFlow()

    // combine: setiap kali data, query, ATAU filter berubah, uiState dihitung ulang.
    val uiState: StateFlow<HewanListUiState> =
        combine(_dataState, _query, _statusFilter) { data, query, filter ->
            if (data is HewanListUiState.Success) {
                HewanListUiState.Success(
                    hewan = filterHewan(data.hewan, query, filter),
                    isDataEmpty = data.hewan.isEmpty(),
                )
            } else {
                data // Loading / Error diteruskan apa adanya
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000), // berhenti 5 detik setelah layar hilang
            initialValue = HewanListUiState.Loading,
        )

    // Terpisah dari uiState: saat pull to refresh, list lama tetap tampil.
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var loadJob: Job? = null

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun onStatusFilterChange(filter: StatusFilter) {
        _statusFilter.value = filter
    }

    // Kembalikan pencarian & filter ke awal (tombol di tampilan "tidak ditemukan").
    fun resetFilter() {
        _query.value = ""
        _statusFilter.value = StatusFilter.SEMUA
    }

    // Logout manual: cukup hapus sesi. Pindah ke login TIDAK dilakukan di sini,
    // AppNavHost yang mengamati status sesi akan pindah dan membersihkan back stack.
    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    // Dipanggil setiap layar tampil (ON_RESUME) dan dari tombol "Coba Lagi".
    // Data dimuat dari screen (bukan di init) supaya tidak dobel dengan ON_RESUME pertama.
    fun loadHewan() {
        // Kalau data sudah tampil, muat ulang diam-diam supaya layar tidak berkedip.
        if (_dataState.value !is HewanListUiState.Success) {
            _dataState.value = HewanListUiState.Loading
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
        val data = _dataState.value
        if (data is HewanListUiState.Success) {
            _dataState.value = data.copy(hewan = data.hewan.filter { it.id != id })
        }
    }

    private fun fetchHewan() {
        loadJob?.cancel() // batalkan request lama supaya hasilnya tidak saling timpa
        loadJob = viewModelScope.launch {
            hewanRepository.getAll()
                .onSuccess { list ->
                    _dataState.value = HewanListUiState.Success(list, isDataEmpty = list.isEmpty())
                }
                .onFailure { e ->
                    _dataState.value = HewanListUiState.Error(e.message ?: "Gagal memuat data")
                }
            _isRefreshing.value = false
        }
    }

    // Cocok jika nama ATAU jenis mengandung query (huruf besar/kecil diabaikan)
    // DAN status sesuai filter.
    private fun filterHewan(list: List<Hewan>, query: String, filter: StatusFilter): List<Hewan> {
        val keyword = query.trim()
        return list.filter { hewan ->
            val cocokQuery = keyword.isEmpty() ||
                hewan.nama.contains(keyword, ignoreCase = true) ||
                hewan.jenis.contains(keyword, ignoreCase = true)
            val cocokStatus = filter.status == null || hewan.status == filter.status
            cocokQuery && cocokStatus
        }
    }
}
