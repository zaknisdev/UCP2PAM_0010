package com.example.ternakku

import com.example.ternakku.data.remote.maskSecrets
import com.example.ternakku.util.formatRupiah
import com.example.ternakku.util.hitungUmur
import com.example.ternakku.util.toApiString
import com.example.ternakku.util.toUtcMillis
import com.example.ternakku.util.utcMillisToLocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.LocalDate
import java.util.TimeZone

class UtilTest {

    @Test
    fun maskSecrets_passwordDanTokenDisamarkan() {
        val login = maskSecrets("""{"email":"a@b.com","password":"rahasia123"}""")
        assertEquals("""{"email":"a@b.com","password":"***"}""", login)
        assertFalse(login.contains("rahasia123"))

        val respons = maskSecrets("""{"message":"Login Berhasil","token":"eyJ.abc.def","user":{"id":"1"}}""")
        assertFalse(respons.contains("eyJ.abc.def"))

        // Password yang berisi tanda kutip (di-escape di JSON) tetap tersamar seluruhnya.
        val kutip = maskSecrets("""{"password":"ab\"cd","x":1}""")
        assertEquals("""{"password":"***","x":1}""", kutip)
    }

    @Test
    fun tanggalDatePicker_tidakGeserSehari_diZonaWib() {
        val zonaAsli = TimeZone.getDefault()
        try {
            // Simulasikan HP di zona WIB (UTC+7) dan zona negatif (UTC-5).
            for (zona in listOf("Asia/Jakarta", "America/New_York")) {
                TimeZone.setDefault(TimeZone.getTimeZone(zona))
                val tanggal = LocalDate.of(2023, 3, 15)
                assertEquals(zona, tanggal, utcMillisToLocalDate(tanggal.toUtcMillis()))
                assertEquals("2023-03-15", utcMillisToLocalDate(tanggal.toUtcMillis()).toApiString())
            }
        } finally {
            TimeZone.setDefault(zonaAsli)
        }
    }

    @Test
    fun hitungUmur_periodBetween() {
        val hariIni = LocalDate.of(2026, 12, 8)
        assertEquals("3 tahun 8 bulan", hitungUmur(LocalDate.of(2023, 3, 15), hariIni))
        assertEquals("2 tahun", hitungUmur(LocalDate.of(2024, 12, 8), hariIni))
        assertEquals("5 bulan", hitungUmur(LocalDate.of(2026, 7, 1), hariIni))
        assertEquals("3 hari", hitungUmur(LocalDate.of(2026, 12, 5), hariIni))
        assertEquals("Tanggal lahir belum terjadi", hitungUmur(LocalDate.of(2027, 1, 1), hariIni))
    }

    @Test
    fun formatRupiah_tanpaDesimal() {
        // NBSP ( ) diganti spasi biasa supaya hasil sama di semua versi JDK.
        val hasil = formatRupiah(25_000_000).replace(' ', ' ')
        assertEquals(true, hasil == "Rp25.000.000" || hasil == "Rp 25.000.000")
    }
}
