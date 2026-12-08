package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ternakku.ui.navigation.AppNavHost
import com.example.ternakku.ui.theme.TernakKUTheme

// Satu-satunya Activity di aplikasi. Semua tampilan dibuat dengan Jetpack Compose.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TernakApp).container

        setContent {
            TernakKUTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavHost(sessionManager = container.sessionManager)
                }
            }
        }
    }
}
