package com.example.ternakku.data.remote

import com.example.ternakku.data.model.ApiResponse
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Daftar endpoint backend. Path relatif terhadap BASE_URL (.../api/v1/).
interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("hewan")
    suspend fun getHewanList(): ApiResponse<List<Hewan>>

    @GET("hewan/{id}")
    suspend fun getHewan(@Path("id") id: Int): ApiResponse<Hewan>

    @POST("hewan")
    suspend fun createHewan(@Body body: HewanRequest): ApiResponse<Hewan>

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequest): ApiResponse<Hewan>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): ApiResponse<Unit>

    companion object {
        // 10.0.2.2 = alamat localhost komputer jika diakses dari emulator.
        const val BASE_URL = "http://10.0.2.2:3000/api/v1/"
    }
}
