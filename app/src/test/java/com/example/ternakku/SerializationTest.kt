package com.example.ternakku

import com.example.ternakku.data.model.ApiResponse
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.LoginResponse
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Memastikan JSON yang dikirim/diterima sama dengan kontrak backend.
class SerializationTest {

    // Konfigurasi sama dengan AppContainer.
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun hewanRequest_tanggalLahirNull_tetapDikirim() {
        val body = json.encodeToString(HewanRequest("Domba", "domba", 4000000, null, "tersedia"))
        // Wajib ada supaya saat edit tanggal di database ikut terhapus.
        assertTrue(body, body.contains("\"tanggal_lahir\":null"))
        // Status default tetap dikirim supaya bisa diubah dari terjual ke tersedia.
        assertTrue(body, body.contains("\"status\":\"tersedia\""))
    }

    @Test
    fun hewan_dariBackend_tanggalNullDanFieldTambahan() {
        val respons = """
            {"success":true,"message":"Data berhasil diambil!","data":[
              {"id":3,"nama":"Domba Garut","jenis":"domba","tanggal_lahir":null,"harga":4000000,
               "status":"tersedia","createdAt":"2026-12-08T10:00:00.000Z","updatedAt":"2026-12-08T10:00:00.000Z"}
            ]}
        """.trimIndent()
        val hewan = json.decodeFromString<ApiResponse<List<Hewan>>>(respons).data!!.first()
        assertEquals(3, hewan.id)
        assertNull(hewan.tanggalLahir)
        assertEquals(4000000, hewan.harga)
    }

    @Test
    fun loginResponse_dariBackend() {
        val respons = """{"message":"Login Berhasil","token":"abc.def.ghi","user":{"id":"uuid-1","username":"zaki"}}"""
        val login = json.decodeFromString<LoginResponse>(respons)
        assertEquals("abc.def.ghi", login.token)
        assertEquals("zaki", login.user.username)
    }

    @Test
    fun deleteResponse_tanpaData() {
        val respons = """{"success":true,"message":"Data hewan berhasil dihapus"}"""
        assertEquals("Data hewan berhasil dihapus", json.decodeFromString<ApiResponse<Unit>>(respons).message)
    }
}
