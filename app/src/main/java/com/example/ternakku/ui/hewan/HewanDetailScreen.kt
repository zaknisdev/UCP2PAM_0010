package com.example.ternakku.ui.hewan

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.PlaceholderScreen

@Composable
fun HewanDetailScreen(
    onBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    viewModel: HewanDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    PlaceholderScreen(
        title = "Detail Hewan",
        description = "Detail hewan dengan id ${viewModel.hewanId} akan tampil di sini.",
        onBack = onBack,
    ) {
        Button(onClick = { onEditClick(viewModel.hewanId) }) { Text("Edit") }
    }
}
