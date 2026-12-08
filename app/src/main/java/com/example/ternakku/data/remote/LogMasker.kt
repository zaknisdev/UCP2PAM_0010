package com.example.ternakku.data.remote

// Cari field JSON "password" atau "token" beserta nilainya
// (raw string """ ... """ supaya tidak perlu escape backslash).
private val SECRET_FIELD = Regex(""""(password|token)"\s*:\s*"(?:[^"\\]|\\.)*"""")

// Ganti nilai rahasia dengan *** sebelum dicetak ke Logcat.
// Contoh: {"email":"a@b.com","password":"rahasia123"} -> {"email":"a@b.com","password":"***"}
fun maskSecrets(message: String): String =
    message.replace(SECRET_FIELD) { "\"${it.groupValues[1]}\":\"***\"" }
