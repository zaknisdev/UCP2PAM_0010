# TernakKU – Aplikasi Android Pengelolaan Hewan Ternak

| | |
|---|---|
| **Nama** | Zaki Anis Fauzan |
| **NIM** | 20240140010 |
| **Mata kuliah** | Pemrograman Aplikasi Mobile (PAM) |

TernakKU adalah aplikasi Android untuk mencatat data hewan ternak (nama, jenis,
harga, tanggal lahir, status tersedia/terjual). Aplikasi terhubung ke backend
REST API (Express + Sequelize + MySQL) dan memakai login JWT.

**Fitur:** registrasi, login, logout, daftar hewan (cari, filter status, pull to refresh),
detail hewan (umur otomatis), tambah, edit, dan hapus hewan.

**Teknologi:** Kotlin, Jetpack Compose + Material 3 (tema hijau-krem), satu `MainActivity`
(tanpa XML layout / Fragment), Navigation Compose, Retrofit + kotlinx serialization,
OkHttp, DataStore, coroutines + StateFlow.

---

## Arsitektur MVVM

```
┌──────────────┐  event (klik, ketik)   ┌──────────────┐  suspend fun   ┌──────────────┐  HTTP   ┌────────────┐
│ Screen       │ ─────────────────────▶ │ ViewModel    │ ─────────────▶ │ Repository   │ ──────▶ │ ApiService │ ──▶ Backend
│ (Compose)    │ ◀───────────────────── │ (StateFlow)  │ ◀───────────── │ (Result<T>)  │ ◀────── │ (Retrofit) │
└──────────────┘   uiState (StateFlow)  └──────────────┘    Result<T>   └──────────────┘         └────────────┘
```

- **Screen** hanya menggambar `uiState` dan meneruskan aksi user ke ViewModel.
  Screen tidak pernah memanggil Repository / ApiService langsung.
- **ViewModel** menyimpan state layar di `StateFlow`, melakukan validasi input, dan
  bertahan saat layar dirotasi (isian form tidak hilang).
- **Repository** memanggil API dan selalu mengembalikan `Result<T>`. Pesan error
  diambil dari body backend: `message`, atau `errors[].msg` (express-validator).
- **ApiService** adalah interface Retrofit berisi daftar endpoint.
- **DI manual**: semua objek dibuat sekali di `di/AppContainer` (disimpan di
  `TernakApp`), lalu ViewModel dibuat lewat `ui/AppViewModelProvider`.

### Struktur folder

```
com.example.ternakku
├── MainActivity.kt            satu-satunya Activity (setContent + AppNavHost)
├── TernakApp.kt               Application, menyimpan AppContainer
├── di/AppContainer.kt         DI manual: OkHttp, Retrofit, SessionManager, Repository
├── data/
│   ├── model/                 data class request/response (kotlinx serialization)
│   ├── remote/                ApiService, AuthInterceptor, LogMasker
│   ├── local/SessionManager   token JWT di DataStore + SessionState
│   └── repository/            AuthRepository, HewanRepository, apiCall (Result + pesan error)
├── ui/
│   ├── auth/                  Login & Register (Screen, ViewModel, UiState)
│   ├── hewan/                 List, Detail, Add, Edit (Screen, ViewModel, UiState)
│   │   └── form/              HewanForm (stateless) + HewanFormState (dipakai tambah & edit)
│   ├── components/            komponen reusable (TernakTextField, LoadingButton, StatusChip, ...)
│   ├── navigation/            Routes, AppNavHost, SessionViewModel
│   └── theme/                 warna & tema Material 3
└── util/Formatter.kt          format rupiah, tanggal, umur, konversi tanggal UTC
```

---

## Alur JWT (login sampai logout)

1. **Login**: `LoginViewModel` memanggil `AuthRepository.login()` lalu `POST auth/login`.
   Jika berhasil, token dan username disimpan ke **DataStore** lewat `SessionManager`.
2. **Status sesi**: `SessionManager.sessionState` adalah `StateFlow<SessionState>`
   dengan tiga nilai: `Loading`, `LoggedOut`, `LoggedIn`.
3. **Navigasi otomatis**: `AppNavHost` mengamati status sesi (lewat `SessionViewModel`).
   Saat berubah jadi `LoggedIn`, layar pindah ke `hewan_list`. Saat jadi `LoggedOut`,
   layar pindah ke `login`. Back stack selalu dibersihkan
   (`popUpTo(graph) { inclusive = true }`), jadi tombol back tidak kembali ke layar lama.
   Screen tidak memindahkan layar sendiri setelah login atau logout.
4. **Header token**: `AuthInterceptor` (OkHttp) menambahkan
   `Authorization: Bearer <token>` ke semua request **kecuali** `auth/`.
5. **Token kadaluarsa / tidak valid**: jika endpoint `hewan` membalas **401/403**, sesi
   dihapus dan ditandai `sessionExpired`. Layar login lalu menampilkan "Sesi berakhir"
   satu kali. **401 dari `auth/login` tidak menghapus sesi**, karena artinya password salah
   (pesannya tampil di snackbar).
6. **Logout manual**: tombol *Keluar* di daftar hewan → dialog konfirmasi →
   `AuthRepository.logout()` → `clearSession()`. Pesan "sesi berakhir" tidak muncul.
7. **Keamanan log**: log HTTP (Logcat) menyamarkan `password` dan `token` menjadi `***`,
   dan header `Authorization` disembunyikan.

---

## Endpoint API

Base URL: `http://10.0.2.2:3000/api/v1/` (10.0.2.2 = `localhost` komputer jika diakses
dari emulator). HTTP biasa hanya diizinkan untuk 10.0.2.2 (`network_security_config.xml`).

| Method | Endpoint | Token | Body | Respons sukses | Error |
|---|---|---|---|---|---|
| POST | `auth/register` | – | `username` (min 3, tanpa spasi), `email`, `password` (min 8) | 201 `{message, data:{id, username, email}}` | 400 |
| POST | `auth/login` | – | `email`, `password` | 200 `{message, token, user:{id, username}}` | 401 (user tidak ditemukan / password salah) |
| GET | `hewan` | Bearer | – | 200 `{success, message, data:[Hewan]}` | 401 / 403 |
| GET | `hewan/{id}` | Bearer | – | 200 `{success, message, data:Hewan}` | 404 |
| POST | `hewan` | Bearer | `nama`, `jenis`, `harga` (1–2147483647), `tanggal_lahir` (`yyyy-MM-dd` / null), `status` | 201 `{success, message, data:Hewan}` | 400 |
| PUT | `hewan/{id}` | Bearer | sama dengan POST | 200 `{success, message, data:Hewan}` | 400 / 404 |
| DELETE | `hewan/{id}` | Bearer | – | 200 `{success, message}` | 404 |

`Hewan`: `id`, `nama`, `jenis`, `tanggal_lahir` (`yyyy-MM-dd` atau `null`), `harga`,
`status` (`tersedia` / `terjual`). Tanpa token → 401, token tidak valid/kadaluarsa → 403.
Body error: `{message}` atau `{errors:[{msg}]}`.

---

## Cara Menjalankan

### 1. Backend (`ternak-be`)
1. Jalankan MySQL (misalnya lewat XAMPP), lalu import `ternak.sql` untuk membuat database `ternak`.
2. Salin `.env.example` menjadi `.env`, lalu isi `DB_NAME`, `DB_USER`, `DB_PASSWORD`,
   `DB_HOST`, `DB_PORT`, `PORT=3000`, dan `JWT_SECRET`.
3. Install lalu jalankan:
   ```bash
   cd ternak-be
   npm install
   npm run dev        # atau: npm start
   ```
4. Cek di browser: `http://localhost:3000/health` harus berisi `"status":"UP"`.

### 2. Aplikasi Android (`ternak-Android`)
1. Buka folder `ternak-Android` di Android Studio, tunggu Gradle sync selesai.
   (Butuh Android SDK platform 37. `local.properties` dibuat otomatis oleh Android Studio.)
2. Jalankan di **emulator** (bukan HP fisik, karena base URL memakai `10.0.2.2`).
3. Daftar akun baru di layar *Daftar*, lalu masuk.

Lewat terminal (Git Bash):
```bash
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
./gradlew assembleDebug        # build APK debug
./gradlew testDebugUnitTest    # jalankan unit test
```
APK hasil build: `app/build/outputs/apk/debug/app-debug.apk`.

---

## Pengujian

Unit test JVM (`app/src/test`, 20 test) menguji:
- **Validasi form**: field wajib, harga 1–2.147.483.647, dan harga yang melebihi `Long`
  tidak membuat aplikasi crash. Tanggal lahir boleh kosong tetapi tidak boleh di masa depan.
- **JSON**: `tanggal_lahir: null` dan `status` tetap terkirim, dan respons backend
  bisa dibaca dengan benar.
- **Pesan error**: 401/403 diambil dari `message`, 400 dari `errors[].msg`, dan server
  mati menghasilkan "Tidak dapat terhubung ke server".
- **Util**: penyamaran password/token di log, konversi tanggal DatePicker di zona WIB
  (tidak geser sehari), hitung umur, dan format rupiah.
