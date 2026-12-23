package com.example.karyawanku.data.remote

import com.example.karyawanku.data.model.*
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ==========================
    // HEALTH CHECK
    // ==========================

    @GET("health")
    suspend fun health(): Response<ResponseBody>


    // ==========================
    // AUTENTIKASI
    // ==========================

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<LoginData>>

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<UserData>>

    @POST("auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<ApiResponse<TokenData>>

    @POST("auth/logout")
    suspend fun logout(
        @Body request: RefreshTokenRequest
    ): Response<ApiResponse<Any>>

    @GET("auth/me")
    suspend fun getMe():
            Response<ApiResponse<UserData>>


    // ==========================
    // ABSENSI KARYAWAN
    // ==========================

    // Status absensi hari ini
    @GET("absensi/hari-ini")
    suspend fun getStatusHariIni():
            Response<ApiResponse<AbsensiData>>

    // Absen masuk
    @POST("absensi/masuk")
    suspend fun absenMasuk():
            Response<ApiResponse<AbsensiData>>

    // Absen pulang
    @PATCH("absensi/pulang")
    suspend fun absenPulang():
            Response<ApiResponse<AbsensiData>>

    // Izin atau sakit
    @POST("absensi/izin")
    suspend fun absenIzin(
        @Body request: IzinRequest
    ): Response<ApiResponse<AbsensiData>>

    // Riwayat absensi Karyawan
    @GET("absensi/riwayat")
    suspend fun getRiwayatAbsensi(
        @Query("bulan") bulan: Int? = null,
        @Query("tahun") tahun: Int? = null
    ): Response<ApiResponse<List<AbsensiData>>>


    // ==========================
    // ABSENSI ADMIN
    // ==========================

    // Daftar absensi seluruh Karyawan
    @GET("absensi")
    suspend fun getAllAbsensi(
        @Query("tanggal") tanggal: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<AbsensiData>>>

    // Koreksi absensi
    @PUT("absensi/{id}")
    suspend fun updateAbsensi(
        @Path("id") id: Int,
        @Body request: UpdateAbsensiRequest
    ): Response<ApiResponse<AbsensiData>>

    // Hapus absensi
    @DELETE("absensi/{id}")
    suspend fun deleteAbsensi(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>
}