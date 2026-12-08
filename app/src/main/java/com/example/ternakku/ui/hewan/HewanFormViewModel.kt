package com.example.ternakku.ui.hewan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.ternakku.data.repository.HewanRepository

// Satu ViewModel untuk tambah (hewan_add) dan edit (hewan_edit/{id}).
class HewanFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository,
) : ViewModel() {

    // null = mode tambah, berisi angka = mode edit
    val hewanId: Int? = savedStateHandle["id"]
    val isEdit: Boolean = hewanId != null

    // TODO: state form (nama, jenis, harga, tanggal lahir, status) dan fungsi simpan()
}
