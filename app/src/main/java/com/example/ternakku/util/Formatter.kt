package com.example.ternakku.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.Instant
import java.time.Period
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private val LOCALE_ID = Locale.forLanguageTag("id-ID")

// Format angka ke Rupiah tanpa desimal, contoh: 25000000 -> "Rp25.000.000"
fun formatRupiah(amount: Int): String {
    val format = NumberFormat.getCurrencyInstance(LOCALE_ID)
    format.maximumFractionDigits = 0
    return format.format(amount)
}

// Huruf pertama jadi kapital, contoh: "sapi" -> "Sapi"
fun String.capitalizeFirst(): String = replaceFirstChar { it.uppercase() }

// Ubah "YYYY-MM-DD" dari backend jadi LocalDate. null jika kosong / formatnya salah.
fun parseTanggal(tanggal: String?): LocalDate? {
    if (tanggal.isNullOrBlank()) return null
    return try {
        LocalDate.parse(tanggal) // format bawaan LocalDate memang YYYY-MM-DD
    } catch (_: DateTimeParseException) {
        null
    }
}

// Contoh: 2023-03-15 -> "15 Maret 2023"
fun formatTanggal(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", LOCALE_ID))

// Hitung umur dari tanggal lahir sampai hari ini, contoh: "2 tahun 8 bulan".
fun hitungUmur(tanggalLahir: LocalDate, hariIni: LocalDate = LocalDate.now()): String {
    val umur = Period.between(tanggalLahir, hariIni)
    return when {
        umur.isNegative -> "Tanggal lahir belum terjadi"
        umur.years > 0 && umur.months > 0 -> "${umur.years} tahun ${umur.months} bulan"
        umur.years > 0 -> "${umur.years} tahun"
        umur.months > 0 -> "${umur.months} bulan"
        else -> "${umur.days} hari"
    }
}

// Format yang dikirim ke backend, contoh: 2023-03-15
fun LocalDate.toApiString(): String = format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))

// DatePicker Material 3 bekerja dengan milidetik UTC (tengah malam UTC).
// Konversi juga harus pakai UTC; kalau pakai zona HP (WIB = UTC+7) tanggal bisa geser sehari.
fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun utcMillisToLocalDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
