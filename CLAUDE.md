# TernakKU Android – Aturan Proyek

Aplikasi Android untuk mengelola data hewan ternak. Backend ada di `../ternak-be`
(Express + Sequelize), jadikan folder itu acuan kontrak API.

## Stack & aturan tampilan
- Package: `com.example.ternakku`.
- Semua UI pakai **Jetpack Compose + Material 3**, tema warna **hijau & krem**
  (`ui/theme`). Jangan pakai layout XML atau Fragment.
- Hanya **satu Activity**: `MainActivity` (turunan `ComponentActivity`).
- Kode dibuat **sesimpel mungkin** supaya mudah dijelaskan; beri komentar singkat
  berbahasa Indonesia di bagian penting.

## Arsitektur (MVVM)
```
Screen (Compose) -> ViewModel -> Repository -> ApiService (Retrofit)
```
- DI manual lewat `di/AppContainer`, dibuat sekali di `TernakApp` (Application).
  ViewModel dibuat lewat `ui/AppViewModelProvider`.
- Screen tidak boleh memanggil Repository/ApiService langsung.
- Repository selalu mengembalikan `Result<T>`. Pesan error diambil dari body
  backend: field `message`, atau `errors[].msg` (hasil express-validator).

## Jaringan
- Retrofit + kotlinx serialization. Base URL: `http://10.0.2.2:3000/api/v1/`.
- HTTP (cleartext) hanya diizinkan untuk `10.0.2.2`
  (`res/xml/network_security_config.xml`).
- `AuthInterceptor` menambahkan header `Authorization: Bearer <token>` ke semua
  request **kecuali** `auth/`.
- Jika endpoint `hewan` membalas **401/403**, sesi dihapus (token kadaluarsa).
  401 dari `auth/login` **jangan** menghapus sesi, itu artinya password salah.

## Sesi
- Token JWT disimpan di DataStore lewat `data/local/SessionManager`.
- Status sesi berupa `StateFlow<SessionState>`: `Loading`, `LoggedOut`, `LoggedIn`.
- `LoggedOut(sessionExpired)`: `true` hanya jika sesi dihapus `AuthInterceptor`
  (token ditolak 401/403) -> layar login menampilkan "Sesi berakhir" sekali.
  Logout manual memanggil `clearSession()` biasa, **tanpa** pesan tersebut.

## Navigasi (Navigation Compose)
Route: `login`, `register`, `hewan_list`, `hewan_detail/{id}`, `hewan_add`,
`hewan_edit/{id}` (lihat `ui/navigation/Routes.kt`).
- Perpindahan ke login / daftar hewan mengikuti status sesi, dan back stack
  dibersihkan (`popUpTo(graph) { inclusive = true }`).

## Kontrak API backend (ringkas)
| Method | Path | Body | Respons sukses |
|---|---|---|---|
| POST | `auth/register` | `username, email, password(min 8)` | `{message, data:{id, username, email}}` |
| POST | `auth/login` | `email, password` | `{message, token, user:{id, username}}` |
| GET | `hewan` | – | `{success, message, data:[Hewan]}` |
| GET | `hewan/{id}` | – | `{success, message, data:Hewan}` |
| POST | `hewan` | `nama, jenis, harga, tanggal_lahir?, status?` | `{success, message, data:Hewan}` |
| PUT | `hewan/{id}` | field yang sama (opsional) | `{success, message, data:Hewan}` |
| DELETE | `hewan/{id}` | – | `{success, message}` |

`Hewan`: `id:Int, nama, jenis, tanggal_lahir:"YYYY-MM-DD"?, harga:Int,
status:"tersedia"|"terjual"`. Error: `{message}` atau `{errors:[{msg}]}`.
Tanpa token -> 401, token tidak valid/kadaluarsa -> 403.

## Alur kerja wajib
1. Setiap fitur/perubahan **harus lolos `assembleDebug`** sebelum di-commit:
   ```bash
   export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
   ./gradlew assembleDebug
   ```
2. Commit dipisah per fitur (pesan commit jelas), lalu push ke `main`
   (`https://github.com/zaknisdev/UCP2PAM_0010.git`).
3. `compileSdk` = 37 (SDK terpasang android-37.0). Compose BOM jangan dinaikkan
   ke versi yang butuh compileSdk 37.1+ (mis. 2026.11.01 ke atas) sebelum SDK
   di-update.
