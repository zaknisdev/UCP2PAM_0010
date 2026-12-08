package com.example.ternakku.ui.hewan

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.PlaceholderScreen

// Placeholder: nanti memakai HewanForm yang sama dengan layar tambah.
@Composable
fun HewanEditScreen(
    onBack: () -> Unit,
    viewModel: HewanEditViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    PlaceholderScreen(
        title = "Edit Hewan",
        description = "Form edit hewan dengan id ${viewModel.hewanId} akan dibuat di sini.",
        onBack = onBack,
    )
}
