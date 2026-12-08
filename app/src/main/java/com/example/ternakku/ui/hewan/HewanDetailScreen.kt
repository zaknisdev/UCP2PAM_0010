package com.example.ternakku.ui.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.LoadingView
import com.example.ternakku.ui.components.MessageView
import com.example.ternakku.ui.components.StatusChip
import com.example.ternakku.util.capitalizeFirst
import com.example.ternakku.util.formatRupiah
import com.example.ternakku.util.formatTanggal
import com.example.ternakku.util.hitungUmur
import com.example.ternakku.util.parseTanggal
import com.example.ternakku.ui.components.TopBarTextButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    onBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    snackbarMessage: String?,        // pesan dari layar lain (misal "Perubahan ... disimpan")
    onSnackbarShown: () -> Unit,
    onDeleted: (id: Int, message: String) -> Unit,
    viewModel: HewanDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsState()
    val isDeleting by viewModel.isDeleting.collectAsState()
    val deleteError by viewModel.deleteError.collectAsState()
    val deletedMessage by viewModel.deletedMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    // Gagal hapus -> tutup dialog, tetap di detail, tampilkan error.
    LaunchedEffect(deleteError) {
        deleteError?.let { message ->
            showDeleteDialog = false
            snackbarHostState.showSnackbar(message)
            viewModel.deleteErrorShown()
        }
    }

    // Sukses hapus -> kembali ke daftar (pesan & id dititip lewat NavHost).
    LaunchedEffect(deletedMessage) {
        deletedMessage?.let { message -> onDeleted(viewModel.hewanId, message) }
    }

    // Tampilkan pesan sekali, lalu hapus supaya tidak muncul lagi.
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            onSnackbarShown()
        }
    }

    // Muat data setiap layar tampil, jadi setelah edit datanya langsung terbaru.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.loadHewan()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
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
            when (val state = uiState) {
                is HewanDetailUiState.Loading -> LoadingView()

                is HewanDetailUiState.NotFound -> MessageView(
                    title = "Hewan tidak ditemukan",
                    message = "Data hewan dengan id ${viewModel.hewanId} tidak ada atau sudah dihapus.",
                ) {
                    Button(onClick = onBack) { Text("Kembali ke Daftar") }
                }

                is HewanDetailUiState.Error -> MessageView(
                    title = "Gagal memuat data",
                    message = state.message,
                ) {
                    Button(onClick = viewModel::loadHewan) { Text("Coba Lagi") }
                }

                is HewanDetailUiState.Success -> {
                    HewanDetailContent(
                        hewan = state.hewan,
                        isDeleting = isDeleting,
                        onEditClick = { onEditClick(state.hewan.id) },
                        onDeleteClick = { showDeleteDialog = true },
                    )

                    if (showDeleteDialog) {
                        DeleteConfirmDialog(
                            namaHewan = state.hewan.nama,
                            isDeleting = isDeleting,
                            onConfirm = viewModel::hapus,
                            onDismiss = { showDeleteDialog = false },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HewanDetailContent(
    hewan: Hewan,
    isDeleting: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    // tanggal_lahir boleh null di backend -> tampilkan "Belum diisi".
    val tanggalLahir = parseTanggal(hewan.tanggalLahir)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Judul: nama + status
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    StatusChip(hewan.status)
                }
                Text(
                    text = formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )

                Spacer(Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(Modifier.height(4.dp))

                DetailRow("ID", hewan.id.toString())
                DetailRow("Jenis", hewan.jenis.capitalizeFirst())
                DetailRow("Status", hewan.status.capitalizeFirst())
                DetailRow("Tanggal Lahir", tanggalLahir?.let { formatTanggal(it) } ?: "Belum diisi")
                DetailRow("Umur", tanggalLahir?.let { hitungUmur(it) } ?: "Belum diisi")
            }
        }

        Button(onClick = onEditClick, enabled = !isDeleting, modifier = Modifier.fillMaxWidth()) {
            Text("Edit")
        }
        OutlinedButton(
            onClick = onDeleteClick,
            enabled = !isDeleting,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error,
            ),
        ) {
            Text("Hapus")
        }
    }
}

// Dialog konfirmasi hapus. Selama isDeleting, semua tombol nonaktif
// dan dialog tidak bisa ditutup supaya tidak terhapus dobel.
@Composable
private fun DeleteConfirmDialog(
    namaHewan: String,
    isDeleting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        title = { Text("Hapus Hewan?") },
        text = { Text("Data \"$namaHewan\" akan dihapus permanen dan tidak bisa dikembalikan.") },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isDeleting) {
                Text(
                    text = if (isDeleting) "Menghapus..." else "Hapus",
                    color = if (isDeleting) Color.Unspecified else MaterialTheme.colorScheme.error,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) { Text("Batal") }
        },
    )
}

// Satu baris "Label ........ Nilai"
@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
        )
    }
}
