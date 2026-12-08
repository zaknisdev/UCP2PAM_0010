package com.example.ternakku.ui.navigation

import androidx.lifecycle.ViewModel
import com.example.ternakku.data.local.SessionState
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow

// Dipakai AppNavHost untuk mengamati status sesi (login / logout / token kadaluarsa),
// supaya navigasi juga lewat ViewModel -> Repository, tidak langsung ke SessionManager.
class SessionViewModel(authRepository: AuthRepository) : ViewModel() {
    val sessionState: StateFlow<SessionState> = authRepository.sessionState
}
