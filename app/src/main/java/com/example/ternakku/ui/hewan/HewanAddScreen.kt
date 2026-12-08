package com.example.ternakku.ui.hewan

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.LoadingButton
import com.example.ternakku.ui.hewan.form.HewanForm
import com.example.ternakku.ui.components.TopBarTextButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanAddScreen(
    onBack: () -> Unit,
    onSaved: (message: String) -> Unit,
    viewModel: HewanAddViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Gagal -> snackbar di layar ini, isi form tetap ada.
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.errorMessageShown()
        }
    }

    // Sukses -> kembali ke daftar, pesan ditampilkan di sana.
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let(onSaved)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Hewan") },
                navigationIcon = {
                    TopBarTextButton("Kembali", onClick = onBack)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            HewanForm(
                state = uiState.form,
                onNamaChange = viewModel::onNamaChange,
                onJenisChange = viewModel::onJenisChange,
                onHargaChange = viewModel::onHargaChange,
                onTanggalLahirChange = viewModel::onTanggalLahirChange,
                onStatusChange = viewModel::onStatusChange,
                enabled = !uiState.isLoading,
            )
            Spacer(Modifier.height(16.dp))
            LoadingButton(
                text = "Simpan",
                isLoading = uiState.isLoading,
                onClick = viewModel::simpan,
            )
        }
    }
}
