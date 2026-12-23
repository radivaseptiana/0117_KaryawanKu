package com.example.karyawanku.data.remote

import com.example.karyawanku.data.model.ApiResponse
import com.example.karyawanku.data.model.LoginRequest
import com.example.karyawanku.data.model.LoginData
import com.example.karyawanku.data.model.RegisterRequest
import com.example.karyawanku.data.model.UserData
import com.example.karyawanku.data.model.RefreshTokenRequest
import com.example.karyawanku.data.model.TokenData
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    // Cek koneksi backend
    @GET("health")
    suspend fun health(): Response<ResponseBody>

    // Login Admin dan Karyawan
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<LoginData>>

    // Registrasi Karyawan
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<UserData>>

    // Memperbarui token
    @POST("auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<ApiResponse<TokenData>>

    // Logout
    @POST("auth/logout")
    suspend fun logout(
        @Body request: RefreshTokenRequest
    ): Response<ApiResponse<Any>>

    // Mengambil identitas pengguna
    @GET("auth/me")
    suspend fun getMe(): Response<ApiResponse<UserData>>
}