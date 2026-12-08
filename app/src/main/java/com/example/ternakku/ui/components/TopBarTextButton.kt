package com.example.ternakku.ui.components

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

// Tombol teks untuk TopAppBar (mis. "Kembali", "Keluar").
// TextButton bawaan memakai warna primary (hijau) sehingga tidak terlihat di atas bar hijau,
// dan navigationIconContentColor tidak berpengaruh ke TextButton. Jadi warnanya dipaksa onPrimary.
@Composable
fun TopBarTextButton(text: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary),
    ) {
        Text(text)
    }
}
