package com.example.ternakku.data.model

import kotlinx.serialization.Serializable

// Body untuk POST auth/login
@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

// Respons login: { message, token, user: { id, username } }
@Serializable
data class LoginResponse(
    val message: String? = null,
    val token: String,
    val user: User,
)

@Serializable
data class User(
    val id: String,
    val username: String,
    val email: String? = null,
)

// Body untuk POST auth/register
@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
)

// Respons register: { message, data: { id, username, email, ... } }
@Serializable
data class RegisterResponse(
    val message: String? = null,
    val data: User? = null,
)
