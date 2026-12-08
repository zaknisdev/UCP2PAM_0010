package com.example.ternakku.data.model

import kotlinx.serialization.Serializable

// Bentuk umum respons endpoint hewan: { success, message, data }
@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
)

// Bentuk body saat error: { message } atau { errors: [ { msg } ] }
@Serializable
data class ErrorResponse(
    val message: String? = null,
    val errors: List<FieldError>? = null,
)

// Satu item error dari express-validator (field lain diabaikan).
@Serializable
data class FieldError(
    val msg: String,
)
