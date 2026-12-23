package com.example.karyawanku.data.model

import com.google.gson.annotations.SerializedName

// Data absensi
data class AbsensiData(
    val id: Int?,
    @SerializedName("karyawan_id")
    val karyawanId: Int,

    val tanggal: String,

    @SerializedName("jam_masuk")
    val jamMasuk: String?,

    @SerializedName("jam_pulang")
    val jamPulang: String?,

    val status: String,
    val keterangan: String?,
    val nik: String? = null,
    val nama: String? = null
)

// Permintaan izin atau sakit
data class IzinRequest(
    val status: String,
    val keterangan: String
)

// Permintaan koreksi absensi oleh Admin
data class UpdateAbsensiRequest(
    val status: String,
    val keterangan: String?
)