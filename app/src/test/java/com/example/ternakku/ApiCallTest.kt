package com.example.ternakku

import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.repository.ApiException
import com.example.ternakku.data.repository.apiCall
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

// apiCall: pesan error diambil dari body backend, server mati jadi pesan yang jelas.
class ApiCallTest {

    private fun httpError(code: Int, body: String) = HttpException(
        Response.error<Any>(code, body.toResponseBody("application/json".toMediaType())),
    )

    private fun <T> gagal(result: Result<T>): Throwable = result.exceptionOrNull()!!

    @Test
    fun passwordSalah_401_pesanDariMessage() = runBlocking {
        val e = gagal(apiCall { throw httpError(401, """{"message":"Password salah"}""") })
        assertEquals("Password salah", e.message)
        assertEquals(401, (e as ApiException).code)
    }

    @Test
    fun tokenTidakValid_403_pesanDariMessage() = runBlocking {
        val e = gagal(apiCall { throw httpError(403, """{"message":"Token tidak valid atau kadaluarsa"}""") })
        assertEquals("Token tidak valid atau kadaluarsa", e.message)
    }

    @Test
    fun validasi_400_pesanDariErrorsMsg() = runBlocking {
        val body = """{"success":false,"errors":[
            {"type":"field","msg":"Harga harus bilangan bulat antara 1 dan 2147483647","path":"harga"},
            {"type":"field","msg":"Nama hewan wajib diisi","path":"nama"}]}"""
        val e = gagal(apiCall { throw httpError(400, body) })
        assertEquals("Harga harus bilangan bulat antara 1 dan 2147483647\nNama hewan wajib diisi", e.message)
    }

    @Test
    fun bodyBukanJson_pesanCadangan() = runBlocking {
        val e = gagal(apiCall { throw httpError(502, "<html>Bad Gateway</html>") })
        assertEquals("Terjadi kesalahan (502)", e.message)
    }

    @Test
    fun serverMati_pesanTidakDapatTerhubung() = runBlocking {
        // Retrofit sungguhan ke port yang tidak ada servernya (koneksi ditolak).
        val api = Retrofit.Builder()
            .baseUrl("http://127.0.0.1:1/api/v1/")
            .client(OkHttpClient.Builder().connectTimeout(2, TimeUnit.SECONDS).build())
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ApiService::class.java)

        val e = gagal(apiCall { api.getHewanList() })
        assertEquals("Tidak dapat terhubung ke server", e.message)
        assertTrue(e !is ApiException)
    }
}
