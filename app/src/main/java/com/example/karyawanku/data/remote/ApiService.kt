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

    @GET("absensi/hari-ini")
    suspend fun getStatusHariIni():
            Response<ApiResponse<AbsensiData>>

    @POST("absensi/masuk")
    suspend fun absenMasuk():
            Response<ApiResponse<AbsensiData>>

    @PATCH("absensi/pulang")
    suspend fun absenPulang():
            Response<ApiResponse<AbsensiData>>

    @POST("absensi/izin")
    suspend fun absenIzin(
        @Body request: IzinRequest
    ): Response<ApiResponse<AbsensiData>>

    @GET("absensi/riwayat")
    suspend fun getRiwayatAbsensi(
        @Query("bulan") bulan: Int? = null,
        @Query("tahun") tahun: Int? = null
    ): Response<ApiResponse<List<AbsensiData>>>


    // ==========================
    // ABSENSI ADMIN
    // ==========================

    @GET("absensi")
    suspend fun getAllAbsensi(
        @Query("tanggal") tanggal: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<AbsensiData>>>

    @PUT("absensi/{id}")
    suspend fun updateAbsensi(
        @Path("id") id: Int,
        @Body request: UpdateAbsensiRequest
    ): Response<ApiResponse<AbsensiData>>

    @DELETE("absensi/{id}")
    suspend fun deleteAbsensi(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>


    // ==========================
    // JENIS CUTI
    // ==========================

    @GET("jenis-cuti")
    suspend fun getJenisCuti(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<JenisCutiData>>>

    @GET("jenis-cuti/{id}")
    suspend fun getDetailJenisCuti(
        @Path("id") id: Int
    ): Response<ApiResponse<JenisCutiData>>

    @POST("jenis-cuti")
    suspend fun tambahJenisCuti(
        @Body request: JenisCutiRequest
    ): Response<ApiResponse<JenisCutiData>>

    @PUT("jenis-cuti/{id}")
    suspend fun updateJenisCuti(
        @Path("id") id: Int,
        @Body request: JenisCutiRequest
    ): Response<ApiResponse<JenisCutiData>>

    @DELETE("jenis-cuti/{id}")
    suspend fun deleteJenisCuti(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>


    // ==========================
    // CUTI KARYAWAN
    // ==========================

    // Daftar pengajuan cuti sendiri
    @GET("cuti")
    suspend fun getDaftarCuti(
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<CutiData>>>

    // Detail pengajuan cuti
    @GET("cuti/{id}")
    suspend fun getDetailCuti(
        @Path("id") id: Int
    ): Response<ApiResponse<CutiData>>

    // Mengajukan cuti
    @POST("cuti")
    suspend fun ajukanCuti(
        @Body request: CutiRequest
    ): Response<ApiResponse<CutiData>>

    // Mengubah pengajuan cuti
    @PUT("cuti/{id}")
    suspend fun updateCuti(
        @Path("id") id: Int,
        @Body request: CutiRequest
    ): Response<ApiResponse<CutiData>>

    // Membatalkan pengajuan cuti
    @DELETE("cuti/{id}")
    suspend fun deleteCuti(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>


    // ==========================
    // CUTI ADMIN
    // ==========================

    // Daftar cuti seluruh Karyawan
    @GET("cuti/admin")
    suspend fun getAllCuti(
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<CutiData>>>

    // Detail cuti Karyawan
    @GET("cuti/admin/{id}")
    suspend fun getDetailCutiAdmin(
        @Path("id") id: Int
    ): Response<ApiResponse<CutiData>>

    // Menyetujui atau menolak cuti
    @PATCH("cuti/{id}/status")
    suspend fun updateStatusCuti(
        @Path("id") id: Int,
        @Body request: StatusCutiRequest
    ): Response<ApiResponse<CutiData>>
}