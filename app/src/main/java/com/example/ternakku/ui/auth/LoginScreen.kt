package com.example.ternakku.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.LoadingButton
import com.example.ternakku.ui.components.TernakTextField

// Screen ini TIDAK berpindah ke daftar hewan sendiri. Setelah login berhasil,
// status sesi jadi LoggedIn dan AppNavHost yang memindahkan layar.
@Composable
fun LoginScreen(
    onRegisterClick: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsState()
    val sessionExpired by viewModel.sessionExpired.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Keluar karena token kadaluarsa -> beri tahu user sekali.
    // Tanda dihapus SETELAH snackbar selesai; kalau dihapus duluan, effect ini
    // langsung dibatalkan (key berubah) dan snackbar ikut hilang.
    LaunchedEffect(sessionExpired) {
        if (sessionExpired) {
            snackbarHostState.showSnackbar("Sesi berakhir, silakan masuk kembali")
            viewModel.sessionExpiredMessageShown()
        }
    }

    // Error dari backend -> tampilkan snackbar sekali, lalu hapus dari state.
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.errorMessageShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()                       // geser ke atas saat keyboard muncul
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "TernakKU",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Masuk untuk mengelola data hewan ternak",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))

            TernakTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                label = "Email",
                errorMessage = uiState.emailError,
                enabled = !uiState.isLoading,
                keyboardType = KeyboardType.Email,
            )
            TernakTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                label = "Password",
                errorMessage = uiState.passwordError,
                enabled = !uiState.isLoading,
                isPassword = true,
                imeAction = ImeAction.Done,
                onImeAction = viewModel::login, // tekan Done di keyboard = masuk
            )

            Spacer(Modifier.height(16.dp))
            LoadingButton(
                text = "Masuk",
                isLoading = uiState.isLoading,
                onClick = viewModel::login,
            )
            TextButton(onClick = onRegisterClick, enabled = !uiState.isLoading) {
                Text("Belum punya akun? Daftar")
            }
        }
    }
}
