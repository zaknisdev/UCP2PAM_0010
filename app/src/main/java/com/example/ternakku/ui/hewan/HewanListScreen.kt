package com.example.ternakku.ui.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
import com.example.ternakku.ui.components.TopBarTextButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    onHewanClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    snackbarMessage: String?,        // pesan dari layar lain (misal "... berhasil ditambahkan")
    onSnackbarShown: () -> Unit,
    deletedHewanId: Int?,            // id hewan yang baru dihapus di layar detail
    onDeletedHandled: () -> Unit,
    viewModel: HewanListViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val query by viewModel.query.collectAsState()
    val statusFilter by viewModel.statusFilter.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    // Tampilkan pesan sekali, lalu hapus supaya tidak muncul lagi.
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            onSnackbarShown()
        }
    }

    // Hewan yang baru dihapus langsung dibuang dari list.
    LaunchedEffect(deletedHewanId) {
        deletedHewanId?.let { id ->
            viewModel.removeHewan(id)
            onDeletedHandled()
        }
    }

    // Muat data setiap layar ini tampil lagi (pertama kali, atau kembali dari
    // tambah/edit/detail), jadi list selalu sinkron dengan server.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.loadHewan()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Hewan") },
                actions = {
                    TopBarTextButton("Keluar", onClick = { showLogoutDialog = true })
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddClick) {
                Text("+ Tambah Hewan")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Cari & filter hanya tampil jika server sudah punya data.
            val state = uiState
            if (state is HewanListUiState.Success && !state.isDataEmpty) {
                SearchAndFilter(
                    query = query,
                    onQueryChange = viewModel::onQueryChange,
                    statusFilter = statusFilter,
                    onStatusFilterChange = viewModel::onStatusFilterChange,
                )
            }

            // Tarik layar ke bawah untuk memuat ulang.
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when (state) {
                    is HewanListUiState.Loading -> LoadingView()
                    is HewanListUiState.Error -> ErrorView(state.message, onRetry = viewModel::loadHewan)
                    is HewanListUiState.Success -> when {
                        state.isDataEmpty -> EmptyView()                      // server belum punya data
                        state.hewan.isEmpty() -> NotFoundView(                // ada data, tapi tidak cocok
                            onReset = viewModel::resetFilter,
                        )
                        else -> HewanList(state.hewan, onHewanClick)
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        LogoutConfirmDialog(
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout()
            },
            onDismiss = { showLogoutDialog = false },
        )
    }
}

@Composable
private fun LogoutConfirmDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Keluar dari akun?") },
        text = { Text("Kamu perlu masuk lagi untuk mengelola data hewan.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Keluar", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}

// Kolom pencarian (nama/jenis) + FilterChip status.
@Composable
private fun SearchAndFilter(
    query: String,
    onQueryChange: (String) -> Unit,
    statusFilter: StatusFilter,
    onStatusFilterChange: (StatusFilter) -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current

    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Cari nama atau jenis hewan") },
            singleLine = true,
            trailingIcon = if (query.isNotEmpty()) {
                { TextButton(onClick = { onQueryChange("") }) { Text("Hapus") } }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusFilter.entries.forEach { filter ->
                FilterChip(
                    selected = filter == statusFilter,
                    onClick = { onStatusFilterChange(filter) },
                    label = { Text(filter.label) },
                )
            }
        }
    }
}

@Composable
private fun HewanList(hewan: List<Hewan>, onHewanClick: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        // Padding bawah besar supaya kartu terakhir tidak tertutup FAB.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // key = id: Compose tahu item mana yang sama saat list berubah.
        items(hewan, key = { it.id }) { item ->
            HewanCard(item, onClick = { onHewanClick(item.id) })
        }
    }
}

@Composable
private fun HewanCard(hewan: Hewan, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = hewan.jenis.capitalizeFirst(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.width(8.dp))
            StatusChip(hewan.status)
        }
    }
}

// Tampilan kosong & error dibuat bisa di-scroll supaya pull to refresh tetap jalan.
@Composable
private fun EmptyView() {
    MessageView(
        title = "Belum ada data hewan",
        message = "Tekan tombol Tambah Hewan untuk menambahkan hewan pertama.",
    )
}

@Composable
private fun NotFoundView(onReset: () -> Unit) {
    MessageView(
        title = "Hewan tidak ditemukan",
        message = "Tidak ada hewan yang cocok dengan pencarian atau filter status.",
    ) {
        Button(onClick = onReset) { Text("Reset Pencarian") }
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    MessageView(title = "Gagal memuat data", message = message) {
        Button(onClick = onRetry) { Text("Coba Lagi") }
    }
}
