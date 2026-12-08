package com.example.ternakku

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ternakku.ui.navigation.AppNavHost
import com.example.ternakku.ui.theme.TernakKUTheme

// Satu-satunya Activity di aplikasi. Semua tampilan dibuat dengan Jetpack Compose.
class MainActivity : ComponentActivity() {

    // Dialog izin "akses jaringan lokal". Hasilnya tidak perlu diolah: jika ditolak,
    // request ke backend gagal dan apiCall menampilkan "Tidak dapat terhubung ke server".
    private val requestLocalNetwork =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        mintaIzinJaringanLokal()

        setContent {
            TernakKUTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavHost()
                }
            }
        }
    }

    // Android 17+ wajib izin ACCESS_LOCAL_NETWORK untuk menghubungi 10.0.2.2 (backend lokal).
    private fun mintaIzinJaringanLokal() {
        if (Build.VERSION.SDK_INT < 37) return
        if (checkSelfPermission(ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED) {
            requestLocalNetwork.launch(ACCESS_LOCAL_NETWORK)
        }
    }

    private companion object {
        const val ACCESS_LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK"
    }
}
