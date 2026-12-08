package com.example.ternakku.ui.auth

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.PlaceholderScreen

@Composable
fun RegisterScreen(
    onLoginClick: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    PlaceholderScreen(
        title = "Daftar",
        description = "Form registrasi (username, email, password) akan dibuat di sini.",
        onBack = onLoginClick,
    ) {
        TextButton(onClick = onLoginClick) { Text("Sudah punya akun? Masuk") }
    }
}
