package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// Status sesi login yang dipantau seluruh aplikasi.
sealed interface SessionState {
    data object Loading : SessionState                     // DataStore belum selesai dibaca
    // sessionExpired = true jika keluar karena token ditolak server (bukan logout manual).
    data class LoggedOut(val sessionExpired: Boolean = false) : SessionState
    data class LoggedIn(val token: String, val username: String) : SessionState
}

// File DataStore tempat token disimpan.
private val Context.dataStore by preferencesDataStore(name = "session")

// Menyimpan dan membaca token JWT dari DataStore.
class SessionManager(context: Context, scope: CoroutineScope) {

    private val dataStore = context.dataStore

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("token")
        val KEY_USERNAME = stringPreferencesKey("username")
        val KEY_SESSION_EXPIRED = booleanPreferencesKey("session_expired")
    }

    // Setiap isi DataStore berubah, status sesi ikut berubah.
    val sessionState: StateFlow<SessionState> = dataStore.data
        .map { prefs ->
            val token = prefs[KEY_TOKEN]
            if (token.isNullOrBlank()) {
                SessionState.LoggedOut(sessionExpired = prefs[KEY_SESSION_EXPIRED] == true)
            } else {
                SessionState.LoggedIn(token, prefs[KEY_USERNAME].orEmpty())
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, SessionState.Loading)

    // Token saat ini (dipakai AuthInterceptor), null jika belum login.
    fun currentToken(): String? = (sessionState.value as? SessionState.LoggedIn)?.token

    suspend fun saveSession(token: String, username: String) {
        dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USERNAME] = username
            prefs.remove(KEY_SESSION_EXPIRED)
        }
    }

    // expired = true  -> dipanggil AuthInterceptor (token ditolak), login menampilkan pesan.
    // expired = false -> logout manual, tanpa pesan.
    suspend fun clearSession(expired: Boolean = false) {
        dataStore.edit { prefs ->
            prefs.clear()
            if (expired) prefs[KEY_SESSION_EXPIRED] = true
        }
    }

    // Dipanggil setelah pesan "sesi berakhir" ditampilkan, supaya tidak muncul lagi.
    suspend fun clearSessionExpired() {
        dataStore.edit { prefs -> prefs.remove(KEY_SESSION_EXPIRED) }
    }
}
