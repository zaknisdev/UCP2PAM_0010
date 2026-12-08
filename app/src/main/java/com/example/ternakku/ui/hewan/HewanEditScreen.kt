package com.example.ternakku.ui.hewan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import com.example.ternakku.ui.components.LoadingView
import com.example.ternakku.ui.components.MessageView
import com.example.ternakku.ui.hewan.form.HewanForm
import com.example.ternakku.ui.components.TopBarTextButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanEditScreen(
    onBack: () -> Unit,
    onSaved: (message: String) -> Unit,
    viewModel: HewanEditViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Gagal simpan -> snackbar di layar ini, isi form tetap ada.
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.errorMessageShown()
        }
    }

    // Sukses -> kembali ke detail, pesan ditampilkan di sana.
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let(onSaved)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Hewan") },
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
        Column(modifier = Modifier.padding(innerPadding)) {
            when {
                uiState.isLoadingData -> LoadingView()

                uiState.isNotFound -> MessageView(
                    title = "Hewan tidak ditemukan",
                    message = "Data hewan dengan id ${viewModel.hewanId} tidak ada atau sudah dihapus.",
                ) {
                    Button(onClick = onBack) { Text("Kembali") }
                }

                uiState.loadError != null -> MessageView(
                    title = "Gagal memuat data",
                    message = uiState.loadError.orEmpty(),
                ) {
                    Button(onClick = viewModel::loadHewan) { Text("Coba Lagi") }
                }

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    // Form yang sama dengan layar tambah.
                    HewanForm(
                        state = uiState.form,
                        onNamaChange = viewModel::onNamaChange,
                        onJenisChange = viewModel::onJenisChange,
                        onHargaChange = viewModel::onHargaChange,
                        onTanggalLahirChange = viewModel::onTanggalLahirChange,
                        onStatusChange = viewModel::onStatusChange,
                        enabled = !uiState.isSaving,
                    )
                    Spacer(Modifier.height(16.dp))
                    LoadingButton(
                        text = "Simpan Perubahan",
                        isLoading = uiState.isSaving,
                        onClick = viewModel::simpan,
                    )
                }
            }
        }
    }
}
