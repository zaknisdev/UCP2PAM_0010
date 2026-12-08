package com.example.ternakku.ui.hewan

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.PlaceholderScreen

// Dipakai untuk route hewan_add dan hewan_edit/{id}.
@Composable
fun HewanFormScreen(
    onBack: () -> Unit,
    viewModel: HewanFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    PlaceholderScreen(
        title = if (viewModel.isEdit) "Edit Hewan" else "Tambah Hewan",
        description = if (viewModel.isEdit) {
            "Form edit hewan dengan id ${viewModel.hewanId} akan dibuat di sini."
        } else {
            "Form tambah hewan akan dibuat di sini."
        },
        onBack = onBack,
    )
}
