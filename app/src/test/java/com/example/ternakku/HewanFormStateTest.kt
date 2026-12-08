package com.example.ternakku

import com.example.ternakku.ui.hewan.form.HewanFormState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

// Validasi form tambah/edit hewan (harga kegedean, field wajib, tanggal lahir).
class HewanFormStateTest {

    private val hariIni = LocalDate.of(2026, 12, 8)
    private val formValid = HewanFormState(nama = "Sapi Limosin", jenis = "sapi", harga = "25000000")

    private fun hargaError(harga: String) = formValid.copy(harga = harga).validate(hariIni).hargaError

    @Test
    fun formLengkap_valid() {
        assertTrue(formValid.validate(hariIni).isValid)
    }

    @Test
    fun namaJenisHarga_wajibDiisi() {
        val hasil = HewanFormState(nama = "  ", jenis = "", harga = "").validate(hariIni)
        assertEquals("Nama hewan wajib diisi", hasil.namaError)
        assertEquals("Jenis hewan wajib diisi", hasil.jenisError)
        assertEquals("Harga wajib diisi", hasil.hargaError)
        assertFalse(hasil.isValid)
    }

    @Test
    fun harga_batasAtasDanBawah() {
        assertNull(hargaError("1"))
        assertNull(hargaError("2147483647"))                  // batas INT
        assertEquals("Harga terlalu besar (maks 2.147.483.647)", hargaError("2147483648"))
        assertEquals("Harga minimal 1", hargaError("0"))
        assertEquals("Harga minimal 1", hargaError("-5"))
    }

    @Test
    fun harga_kegedeanMelebihiLong_tidakCrash() {
        // Lebih besar dari Long: toLongOrNull() -> null, bukan NumberFormatException.
        assertEquals("Harga terlalu besar (maks 2.147.483.647)", hargaError("99999999999999999999999"))
    }

    @Test
    fun harga_bukanAngka() {
        assertEquals("Harga harus berupa angka bulat tanpa titik/koma", hargaError("1.000.000"))
        assertEquals("Harga harus berupa angka bulat tanpa titik/koma", hargaError("abc"))
    }

    @Test
    fun tanggalLahir_bolehKosong_tidakBolehMasaDepan() {
        assertNull(formValid.copy(tanggalLahir = null).validate(hariIni).tanggalLahirError)
        assertNull(formValid.copy(tanggalLahir = hariIni).validate(hariIni).tanggalLahirError)
        assertEquals(
            "Tanggal lahir tidak boleh di masa depan",
            formValid.copy(tanggalLahir = hariIni.plusDays(1)).validate(hariIni).tanggalLahirError,
        )
    }

    @Test
    fun toRequest_trimDanFormatTanggal() {
        val request = formValid.copy(
            nama = "  Sapi  ",
            harga = " 1500 ",
            tanggalLahir = LocalDate.of(2023, 3, 5),
            status = "terjual",
        ).toRequest()
        assertEquals("Sapi", request.nama)
        assertEquals(1500, request.harga)
        assertEquals("2023-03-05", request.tanggalLahir)
        assertEquals("terjual", request.status)
    }
}
