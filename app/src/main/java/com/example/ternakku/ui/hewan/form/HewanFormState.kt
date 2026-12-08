package com.example.ternakku.ui.hewan.form

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.util.parseTanggal
import com.example.ternakku.util.toApiString
import java.time.LocalDate

// Pilihan status, sama dengan ENUM di backend.
val STATUS_HEWAN = listOf("tersedia", "terjual")

// Batas harga = batas kolom INT di database (sama dengan validasi backend).
const val HARGA_MAKS = 2_147_483_647L

// Isi form hewan + pesan error per field. Dipakai bersama oleh tambah dan edit.
data class HewanFormState(
    val nama: String = "",
    val jenis: String = "",
    val harga: String = "",                  // String: isi TextField apa adanya, dicek saat validasi
    val tanggalLahir: LocalDate? = null,     // null = tidak diisi (boleh)
    val status: String = STATUS_HEWAN.first(),

    val namaError: String? = null,
    val jenisError: String? = null,
    val hargaError: String? = null,
    val tanggalLahirError: String? = null,
) {
    val isValid: Boolean
        get() = listOf(namaError, jenisError, hargaError, tanggalLahirError).all { it == null }

    // Mengembalikan salinan form dengan pesan error terisi. Cek hasilnya lewat isValid.
    fun validate(hariIni: LocalDate = LocalDate.now()): HewanFormState {
        // toLongOrNull: teks bukan angka / terlalu panjang -> null, bukan crash.
        val hargaTeks = harga.trim()
        val angkaHarga = hargaTeks.toLongOrNull()
        val semuaDigit = hargaTeks.isNotEmpty() && hargaTeks.all { it.isDigit() }

        return copy(
            namaError = if (nama.isBlank()) "Nama hewan wajib diisi" else null,
            jenisError = if (jenis.isBlank()) "Jenis hewan wajib diisi" else null,
            hargaError = when {
                harga.isBlank() -> "Harga wajib diisi"
                angkaHarga == null && semuaDigit -> "Harga terlalu besar (maks 2.147.483.647)"
                angkaHarga == null -> "Harga harus berupa angka bulat tanpa titik/koma"
                angkaHarga > HARGA_MAKS -> "Harga terlalu besar (maks 2.147.483.647)"
                angkaHarga < 1 -> "Harga minimal 1"
                else -> null
            },
            tanggalLahirError = if (tanggalLahir != null && tanggalLahir.isAfter(hariIni)) {
                "Tanggal lahir tidak boleh di masa depan"
            } else {
                null
            },
        )
    }

    // Ubah ke body request. Panggil hanya setelah validate() dan isValid == true.
    fun toRequest(): HewanRequest = HewanRequest(
        nama = nama.trim(),
        jenis = jenis.trim(),
        harga = harga.trim().toInt(),
        tanggalLahir = tanggalLahir?.toApiString(), // "yyyy-MM-dd" atau null
        status = status,
    )

    companion object {
        // Isi awal form dari data hewan yang sudah ada (untuk edit).
        fun fromHewan(hewan: Hewan) = HewanFormState(
            nama = hewan.nama,
            jenis = hewan.jenis,
            harga = hewan.harga.toString(),
            tanggalLahir = parseTanggal(hewan.tanggalLahir),
            status = hewan.status,
        )
    }
}
