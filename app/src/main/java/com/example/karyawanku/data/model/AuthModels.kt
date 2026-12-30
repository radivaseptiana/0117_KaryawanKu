package com.example.karyawanku.data.model

import com.google.gson.annotations.SerializedName

// Format response API
data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null,
    val errors: List<FieldError>? = null
)

// Pesan kesalahan validasi
data class FieldError(
    val field: String,
    val message: String
)

// Data login
data class LoginRequest(
    val email: String,
    val password: String
)

// Data registrasi Karyawan
data class RegisterRequest(
    val nik: String,
    val email: String,
    val password: String,
    val confirmPassword: String
)

// Data pengguna
data class UserData(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,

    @SerializedName("nama_jabatan")
    val namaJabatan: String? = null
)

// Response login
data class LoginData(
    val accessToken: String,
    val refreshToken: String,
    val user: UserData
)

// Request refresh token dan logout
data class RefreshTokenRequest(
    val refreshToken: String
)

// Response refresh token
data class TokenData(
    val accessToken: String,
    val refreshToken: String
)