package com.example.ternakku.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data hewan dari backend (tabel Hewans).
@Serializable
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir") val tanggalLahir: String? = null, // format YYYY-MM-DD
    val harga: Int,
    val status: String = "tersedia", // "tersedia" atau "terjual"
)

// Body untuk POST hewan dan PUT hewan/{id}.
@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    val harga: Int,
    @SerialName("tanggal_lahir") val tanggalLahir: String? = null,
    val status: String = "tersedia",
)
