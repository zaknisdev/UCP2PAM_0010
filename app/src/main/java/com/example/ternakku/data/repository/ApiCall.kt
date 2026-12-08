package com.example.ternakku.data.repository

import com.example.ternakku.data.model.ErrorResponse
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

private val errorJson = Json { ignoreUnknownKeys = true }

// Error dari server, membawa kode HTTP (mis. 404) supaya ViewModel bisa membedakannya.
class ApiException(message: String, val code: Int) : Exception(message)

// Menjalankan pemanggilan API dan membungkus hasilnya ke Result.
// Sukses -> Result.success(data), gagal -> Result.failure(Exception(pesan)).
// Jika server membalas error, exception-nya ApiException (berisi kode HTTP).
suspend fun <T> apiCall(block: suspend () -> T): Result<T> {
    return try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e // coroutine dibatalkan, jangan dianggap error
    } catch (e: HttpException) {
        Result.failure(ApiException(parseError(e), e.code()))
    } catch (e: IOException) {
        Result.failure(Exception("Tidak dapat terhubung ke server"))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
    }
}

// Ambil pesan dari body error backend: "message" atau "errors[].msg".
private fun parseError(e: HttpException): String {
    val body = e.response()?.errorBody()?.string()
    val error = try {
        body?.let { errorJson.decodeFromString<ErrorResponse>(it) }
    } catch (_: Exception) {
        null
    }
    return error?.message
        ?: error?.errors?.joinToString("\n") { it.msg }
        ?: "Terjadi kesalahan (${e.code()})"
}
