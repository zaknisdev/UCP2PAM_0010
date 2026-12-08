package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Skema warna Material 3: hijau untuk aksi utama, krem untuk latar.
private val TernakColors = lightColorScheme(
    primary = Hijau,
    onPrimary = Color.White,
    primaryContainer = HijauMuda,
    onPrimaryContainer = HijauTua,
    secondary = Zaitun,
    onSecondary = Color.White,
    secondaryContainer = ZaitunMuda,
    onSecondaryContainer = Cokelat,
    background = Krem,
    onBackground = Cokelat,
    surface = Krem,
    onSurface = Cokelat,
    surfaceVariant = KremTua,
    onSurfaceVariant = CokelatAbu,
    error = Merah,
)

@Composable
fun TernakKUTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TernakColors,
        content = content,
    )
}
