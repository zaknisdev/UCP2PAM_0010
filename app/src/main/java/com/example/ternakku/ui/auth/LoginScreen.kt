package com.example.ternakku.ui.auth

import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.PlaceholderScreen

@Composable
fun LoginScreen(
    onRegisterClick: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    // Setelah login berhasil, navigasi ke daftar hewan diurus AppNavHost lewat status sesi.
    PlaceholderScreen(
        title = "Masuk",
        description = "Form login (email & password) akan dibuat di sini.",
    ) {
        TextButton(onClick = onRegisterClick) { Text("Belum punya akun? Daftar") }
    }
}
