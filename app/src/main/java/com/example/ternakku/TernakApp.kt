package com.example.ternakku

import android.app.Application
import com.example.ternakku.di.AppContainer

// Application dibuat pertama kali saat aplikasi dibuka, tempat AppContainer disimpan.
class TernakApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
