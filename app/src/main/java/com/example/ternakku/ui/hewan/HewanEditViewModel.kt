package com.example.ternakku.ui.hewan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.ternakku.data.repository.HewanRepository

class HewanEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository,
) : ViewModel() {

    // Diambil dari argumen route hewan_edit/{id}
    val hewanId: Int = checkNotNull(savedStateHandle["id"])

    // TODO: muat data hewan ke HewanFormState.fromHewan(), lalu simpan lewat update()
}
