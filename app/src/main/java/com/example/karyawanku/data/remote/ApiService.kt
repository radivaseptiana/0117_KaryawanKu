package com.example.karyawanku.data.remote

import com.example.karyawanku.data.model.*
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*
import com.example.karyawanku.data.model.RekapData
import com.example.karyawanku.data.model.RekapDetailData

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

    // ==========================
    // JABATAN
    // ==========================

    // Daftar dan pencarian jabatan
    @GET("jabatan")
    suspend fun getJabatan(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<JabatanData>>>

    // Detail jabatan
    @GET("jabatan/{id}")
    suspend fun getDetailJabatan(
        @Path("id") id: Int
    ): Response<ApiResponse<JabatanData>>

    // Tambah jabatan
    @POST("jabatan")
    suspend fun tambahJabatan(
        @Body request: JabatanRequest
    ): Response<ApiResponse<JabatanData>>

    // Ubah jabatan
    @PUT("jabatan/{id}")
    suspend fun updateJabatan(
        @Path("id") id: Int,
        @Body request: JabatanRequest
    ): Response<ApiResponse<JabatanData>>

    // Hapus jabatan
    @DELETE("jabatan/{id}")
    suspend fun deleteJabatan(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>


    // ==========================
    // KARYAWAN
    // ==========================

    // Daftar dan pencarian karyawan
    @GET("karyawan")
    suspend fun getKaryawan(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<KaryawanData>>>

    // Detail karyawan
    @GET("karyawan/{id}")
    suspend fun getDetailKaryawan(
        @Path("id") id: Int
    ): Response<ApiResponse<KaryawanData>>

    // Tambah karyawan
    @POST("karyawan")
    suspend fun tambahKaryawan(
        @Body request: KaryawanRequest
    ): Response<ApiResponse<KaryawanData>>

    // Ubah data karyawan
    @PUT("karyawan/{id}")
    suspend fun updateKaryawan(
        @Path("id") id: Int,
        @Body request: KaryawanRequest
    ): Response<ApiResponse<KaryawanData>>

    // Hapus karyawan
    @DELETE("karyawan/{id}")
    suspend fun deleteKaryawan(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>

    // =========================
    // API REKAP ABSENSI ADMIN
    // =========================

    // Rekap absensi seluruh karyawan
    @GET("/api/rekap")
    suspend fun getRekapAbsensi(
        @Query("bulan") bulan: Int,
        @Query("tahun") tahun: Int,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<RekapData>>>

    // Detail rekap absensi seorang karyawan
    @GET("/api/rekap/{karyawanId}")
    suspend fun getDetailRekapAbsensi(
        @Path("karyawanId") karyawanId: Int,
        @Query("bulan") bulan: Int,
        @Query("tahun") tahun: Int
    ): Response<ApiResponse<RekapDetailData>>
}