package com.example.ternakku.ui.hewan

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.PlaceholderScreen

@Composable
fun HewanListScreen(
    onHewanClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    viewModel: HewanListViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    PlaceholderScreen(
        title = "Daftar Hewan",
        description = "Daftar hewan ternak dari server akan tampil di sini.",
    ) {
        Button(onClick = onAddClick) { Text("Tambah Hewan") }
        OutlinedButton(onClick = { onHewanClick(1) }) { Text("Contoh detail (id 1)") }
    }
}
