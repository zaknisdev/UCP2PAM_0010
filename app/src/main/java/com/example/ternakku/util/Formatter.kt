package com.example.ternakku.util

import java.text.NumberFormat
import java.util.Locale

// Format angka ke Rupiah tanpa desimal, contoh: 25000000 -> "Rp25.000.000"
fun formatRupiah(amount: Int): String {
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    format.maximumFractionDigits = 0
    return format.format(amount)
}

// Huruf pertama jadi kapital, contoh: "sapi" -> "Sapi"
fun String.capitalizeFirst(): String = replaceFirstChar { it.uppercase() }
