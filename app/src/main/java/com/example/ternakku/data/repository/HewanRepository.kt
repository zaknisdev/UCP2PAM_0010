package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService

class HewanRepository(private val api: ApiService) {

    suspend fun getAll(): Result<List<Hewan>> = apiCall {
        api.getHewanList().data.orEmpty()
    }

    suspend fun getById(id: Int): Result<Hewan> = apiCall {
        api.getHewan(id).data ?: error("Hewan tidak ditemukan")
    }

    suspend fun create(request: HewanRequest): Result<Hewan> = apiCall {
        api.createHewan(request).data ?: error("Gagal menambahkan hewan")
    }

    suspend fun update(id: Int, request: HewanRequest): Result<Hewan> = apiCall {
        api.updateHewan(id, request).data ?: error("Gagal mengubah hewan")
    }

    // Mengembalikan pesan sukses dari backend.
    suspend fun delete(id: Int): Result<String> = apiCall {
        api.deleteHewan(id).message ?: "Data hewan berhasil dihapus"
    }
}
