package com.example.karyawanku.data.model

import com.google.gson.annotations.SerializedName

// Data jenis cuti
data class JenisCutiData(
    val id: Int,

    @SerializedName("nama_jenis")
    val namaJenis: String,

    @SerializedName("maks_hari")
    val maksHari: Int
)

// Permintaan tambah dan ubah jenis cuti
data class JenisCutiRequest(
    @SerializedName("nama_jenis")
    val namaJenis: String,

    @SerializedName("maks_hari")
    val maksHari: Int
)

// Data pengajuan cuti
data class CutiData(
    val id: Int,

    @SerializedName("karyawan_id")
    val karyawanId: Int,

    @SerializedName("jenis_cuti_id")
    val jenisCutiId: Int,

    @SerializedName("tanggal_mulai")
    val tanggalMulai: String,

    @SerializedName("tanggal_selesai")
    val tanggalSelesai: String,

    @SerializedName("jumlah_hari")
    val jumlahHari: Int,

    val alasan: String,

    val status: String,

    @SerializedName("catatan_admin")
    val catatanAdmin: String? = null,

    @SerializedName("nama_jenis")
    val namaJenis: String? = null,

    val nik: String? = null,

    val nama: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null
)

// Permintaan tambah dan ubah pengajuan cuti
data class CutiRequest(
    @SerializedName("jenis_cuti_id")
    val jenisCutiId: Int,

    @SerializedName("tanggal_mulai")
    val tanggalMulai: String,

    @SerializedName("tanggal_selesai")
    val tanggalSelesai: String,

    val alasan: String
)

// Persetujuan atau penolakan cuti oleh Admin
data class StatusCutiRequest(
    val status: String,

    @SerializedName("catatan_admin")
    val catatanAdmin: String? = null
)