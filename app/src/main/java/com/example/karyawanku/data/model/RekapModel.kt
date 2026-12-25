package com.example.karyawanku.data.model

import com.google.gson.annotations.SerializedName

// Rekap absensi seluruh karyawan
data class RekapData(

    @SerializedName("karyawan_id")
    val karyawanId: Int,

    val nik: String,
    val nama: String,
    val hadir: Int,
    val terlambat: Int,
    val izin: Int,
    val sakit: Int,

    @SerializedName("total_absensi")
    val totalAbsensi: Int
)

// Detail rekap absensi seorang karyawan
data class RekapDetailData(
    val karyawan: RekapKaryawanData,
    val ringkasan: RekapRingkasan,
    val riwayat: List<RekapRiwayatData>
)

// Identitas karyawan
data class RekapKaryawanData(
    val id: Int,
    val nik: String,
    val nama: String
)

// Ringkasan jumlah absensi
data class RekapRingkasan(
    val hadir: Int,
    val terlambat: Int,
    val izin: Int,
    val sakit: Int,

    @SerializedName("total_absensi")
    val totalAbsensi: Int
)

// Riwayat absensi karyawan
data class RekapRiwayatData(
    val id: Int,
    val tanggal: String,

    @SerializedName("jam_masuk")
    val jamMasuk: String?,

    @SerializedName("jam_pulang")
    val jamPulang: String?,

    val status: String,
    val keterangan: String?
)