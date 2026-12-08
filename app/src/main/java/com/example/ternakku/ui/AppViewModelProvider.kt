package com.example.ternakku.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.TernakApp
import com.example.ternakku.ui.auth.LoginViewModel
import com.example.ternakku.ui.auth.RegisterViewModel
import com.example.ternakku.ui.hewan.HewanAddViewModel
import com.example.ternakku.ui.hewan.HewanDetailViewModel
import com.example.ternakku.ui.hewan.HewanEditViewModel
import com.example.ternakku.ui.hewan.HewanListViewModel
import com.example.ternakku.ui.navigation.SessionViewModel

// Factory untuk semua ViewModel: repository diambil dari AppContainer.
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { SessionViewModel(container().authRepository) }
        initializer { LoginViewModel(container().authRepository) }
        initializer { RegisterViewModel(container().authRepository) }
        initializer { HewanListViewModel(container().hewanRepository, container().authRepository) }
        initializer { HewanDetailViewModel(createSavedStateHandle(), container().hewanRepository) }
        initializer { HewanAddViewModel(container().hewanRepository) }
        initializer { HewanEditViewModel(createSavedStateHandle(), container().hewanRepository) }
    }
}

// Mengambil AppContainer dari objek Application (TernakApp).
private fun CreationExtras.container() = (this[APPLICATION_KEY] as TernakApp).container
